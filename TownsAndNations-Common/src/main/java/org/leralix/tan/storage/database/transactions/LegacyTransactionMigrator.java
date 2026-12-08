package org.leralix.tan.storage.database.transactions;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Moves transactions from the old "one table per type + transaction_index" layout
 * to the {@code tan_transaction} ledger, then drops the old tables.
 * Does nothing once the old tables are gone.
 */
class LegacyTransactionMigrator {

    @FunctionalInterface
    interface Inserter {
        void insert(Connection conn, List<TransactionRecord> transactions) throws SQLException;
    }

    @FunctionalInterface
    private interface RowMapper {
        TransactionRecord map(ResultSet rs) throws SQLException;
    }

    /**
     * An old table. SQL queries are constants: table names are never built dynamically.
     *
     * @param mapper Converts a row to the new format, null if the table is only dropped
     */
    private record LegacyTable(String name, String selectSql, String dropSql, RowMapper mapper) {
    }

    private final Logger logger;
    private final List<LegacyTable> legacyTables = new ArrayList<>();

    LegacyTransactionMigrator(Logger logger) {
        this.logger = logger;

        legacyTables.add(new LegacyTable("transaction_payment",
                "SELECT * FROM transaction_payment", "DROP TABLE transaction_payment",
                rs -> transfer(rs, TransactionType.PAYMENT,
                        rs.getString("sender_id"), rs.getString("receiver_id"), true, Map.of())));
        legacyTables.add(new LegacyTable("transaction_donation",
                "SELECT * FROM transaction_donation", "DROP TABLE transaction_donation",
                rs -> transfer(rs, TransactionType.DONATION,
                        rs.getString("player_id"), rs.getString("territory_id"), true, Map.of())));
        legacyTables.add(new LegacyTable("transaction_retrieve",
                "SELECT * FROM transaction_retrieve", "DROP TABLE transaction_retrieve",
                rs -> transfer(rs, TransactionType.RETRIEVE,
                        rs.getString("territory_id"), rs.getString("player_id"), true, Map.of())));
        legacyTables.add(new LegacyTable("transaction_taxes",
                "SELECT * FROM transaction_taxes", "DROP TABLE transaction_taxes",
                rs -> transfer(rs, TransactionType.TAXES,
                        rs.getString("player_id"), rs.getString("territory_id"), rs.getInt("enough_money") != 0, Map.of())));
        legacyTables.add(new LegacyTable("transaction_salary",
                "SELECT * FROM transaction_salary", "DROP TABLE transaction_salary",
                rs -> transfer(rs, TransactionType.SALARY,
                        rs.getString("territory_id"), rs.getString("player_id"), true, Map.of())));
        legacyTables.add(new LegacyTable("transaction_territory_taxes",
                "SELECT * FROM transaction_territory_taxes", "DROP TABLE transaction_territory_taxes",
                rs -> transfer(rs, TransactionType.TERRITORY_TAX,
                        rs.getString("sender_id"), rs.getString("receiver_id"), rs.getInt("enough_money") != 0, Map.of())));
        legacyTables.add(new LegacyTable("transaction_create_property",
                "SELECT * FROM transaction_create_property", "DROP TABLE transaction_create_property",
                rs -> transfer(rs, TransactionType.CREATE_PROPERTY,
                        rs.getString("creator_id"), rs.getString("territory_id"), true, details(
                                TransactionDetails.PROPERTY_ID.name(), rs.getString("property_id"),
                                TransactionDetails.TAX.name(), Double.toString(rs.getDouble("tax_per_block"))))));
        legacyTables.add(new LegacyTable("transaction_selling_property",
                "SELECT * FROM transaction_selling_property", "DROP TABLE transaction_selling_property",
                rs -> propertyTransfer(rs, TransactionType.SELLING_PROPERTY)));
        legacyTables.add(new LegacyTable("transaction_renting_property",
                "SELECT * FROM transaction_renting_property", "DROP TABLE transaction_renting_property",
                rs -> propertyTransfer(rs, TransactionType.RENTING_PROPERTY)));
        legacyTables.add(new LegacyTable("transaction_upgrades",
                "SELECT * FROM transaction_upgrades", "DROP TABLE transaction_upgrades",
                rs -> transfer(rs, TransactionType.UPGRADE,
                        rs.getString("territory_id"), null, true, details(
                                TransactionDetails.UPGRADE_ID.name(), rs.getString("upgrade_id"),
                                TransactionDetails.NEW_LEVEL.name(), Integer.toString(rs.getInt("upgrade_new_level"))))));
        legacyTables.add(new LegacyTable("transaction_territory_chunk_upkeep",
                "SELECT * FROM transaction_territory_chunk_upkeep", "DROP TABLE transaction_territory_chunk_upkeep",
                rs -> {
                    double costPerChunk = rs.getDouble("cost_per_chunk");
                    int numberOfChunks = rs.getInt("number_of_chunks");
                    return new TransactionRecord(0, rs.getLong("timestamp"), TransactionType.TERRITORY_CHUNK_UPKEEP,
                            costPerChunk * numberOfChunks, 0, rs.getString("territory_id"), null, null,
                            rs.getInt("enough_money") != 0, details(
                            TransactionDetails.COST_PER_CHUNK.name(), Double.toString(costPerChunk),
                            TransactionDetails.NUMBER_OF_CHUNKS.name(), Integer.toString(numberOfChunks)));
                }));
        // Never written by any transaction: only dropped.
        legacyTables.add(new LegacyTable("transaction_change_territory_name",
                null, "DROP TABLE transaction_change_territory_name", null));
        legacyTables.add(new LegacyTable("transaction_index",
                null, "DROP TABLE transaction_index", null));
    }


    void migrate(Connection conn, Inserter inserter) {
        List<LegacyTable> existingTables = new ArrayList<>();
        try {
            for (LegacyTable table : legacyTables) {
                if (tableExists(conn, table.name())) {
                    existingTables.add(table);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Could not look for old transaction tables", e);
            return;
        }
        if (existingTables.isEmpty()) {
            return;
        }

        logger.info("[TaN] Migrating transactions to the new tan_transaction table...");
        List<TransactionRecord> migrated = new ArrayList<>();
        for (LegacyTable table : existingTables) {
            if (table.mapper() == null) {
                continue;
            }
            try {
                migrated.addAll(readTable(conn, table));
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "[TaN] Transaction migration aborted while reading " + table.name()
                        + ". Old tables are kept, migration will be retried on next start.", e);
                return;
            }
        }

        try {
            inserter.insert(conn, migrated);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Transaction migration aborted while writing."
                    + " Old tables are kept, migration will be retried on next start.", e);
            return;
        }

        try (Statement statement = conn.createStatement()) {
            for (LegacyTable table : existingTables) {
                statement.executeUpdate(table.dropSql());
            }
        } catch (SQLException e) {
            List<String> names = existingTables.stream().map(LegacyTable::name).toList();
            logger.log(Level.SEVERE, "[TaN] Transactions were migrated but old tables could not be dropped."
                    + " Drop them manually to avoid a second migration: " + names, e);
            return;
        }
        logger.info("[TaN] " + migrated.size() + " transactions migrated.");
    }

    private List<TransactionRecord> readTable(Connection conn, LegacyTable table) throws SQLException {
        List<TransactionRecord> result = new ArrayList<>();
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(table.selectSql())) {
            while (rs.next()) {
                result.add(table.mapper().map(rs));
            }
        }
        return result;
    }


    private static boolean tableExists(Connection conn, String table) throws SQLException {
        DatabaseMetaData metaData = conn.getMetaData();
        for (String name : List.of(table, table.toUpperCase(Locale.ROOT))) {
            try (ResultSet rs = metaData.getTables(conn.getCatalog(), null, name, new String[]{"TABLE"})) {
                if (rs.next()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static TransactionRecord transfer(ResultSet rs, TransactionType type, String from, String to,
                                              boolean success, Map<TransactionDetails, String> details) throws SQLException {
        return new TransactionRecord(0, rs.getLong("timestamp"), type, rs.getDouble("amount"), 0,
                from, to, null, success, details);
    }

    private static TransactionRecord propertyTransfer(ResultSet rs, TransactionType type) throws SQLException {
        double taxPercentage = rs.getDouble("tax_percentage");
        return new TransactionRecord(0, rs.getLong("timestamp"), type, rs.getDouble("amount"), 0,
                rs.getString("buyer_id"), rs.getString("seller_id"), rs.getString("territory_id"), true,
                details(
                        TransactionDetails.PROPERTY_ID.name(), rs.getString("property_id"),
                        TransactionDetails.TAX.name(), Double.toString(taxPercentage)));
    }

    private static Map<TransactionDetails, String> details(String... keyValues) {
        Map<TransactionDetails, String> result = new HashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            if (keyValues[i + 1] != null) {
                result.put(TransactionDetails.valueOf(keyValues[i]), keyValues[i + 1]);
            }
        }
        return result;
    }
}
