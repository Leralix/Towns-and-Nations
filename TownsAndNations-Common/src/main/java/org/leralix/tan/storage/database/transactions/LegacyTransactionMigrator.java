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

    private static final String INDEX_TABLE = "transaction_index";

    private final Logger logger;
    private final Map<String, RowMapper> legacyTables = new LinkedHashMap<>();

    LegacyTransactionMigrator(Logger logger) {
        this.logger = logger;

        legacyTables.put("transaction_payment", rs -> transfer(rs, TransactionType.PAYMENT,
                rs.getString("sender_id"), rs.getString("receiver_id"), true, Map.of()));
        legacyTables.put("transaction_donation", rs -> transfer(rs, TransactionType.DONATION,
                rs.getString("player_id"), rs.getString("territory_id"), true, Map.of()));
        legacyTables.put("transaction_retrieve", rs -> transfer(rs, TransactionType.RETRIEVE,
                rs.getString("territory_id"), rs.getString("player_id"), true, Map.of()));
        legacyTables.put("transaction_taxes", rs -> transfer(rs, TransactionType.TAXES,
                rs.getString("player_id"), rs.getString("territory_id"), rs.getInt("enough_money") != 0, Map.of()));
        legacyTables.put("transaction_salary", rs -> transfer(rs, TransactionType.SALARY,
                rs.getString("territory_id"), rs.getString("player_id"), true, Map.of()));
        legacyTables.put("transaction_territory_taxes", rs -> transfer(rs, TransactionType.TERRITORY_TAX,
                rs.getString("sender_id"), rs.getString("receiver_id"), rs.getInt("enough_money") != 0, Map.of()));
        legacyTables.put("transaction_create_property", rs -> transfer(rs, TransactionType.CREATE_PROPERTY,
                rs.getString("creator_id"), rs.getString("territory_id"), true, details(
                        TransactionDetails.PROPERTY_ID.name(), rs.getString("property_id"),
                        TransactionDetails.TAX.name(), Double.toString(rs.getDouble("tax_per_block")))));
        legacyTables.put("transaction_selling_property", rs -> propertyTransfer(rs, TransactionType.SELLING_PROPERTY));
        legacyTables.put("transaction_renting_property", rs -> propertyTransfer(rs, TransactionType.RENTING_PROPERTY));
        legacyTables.put("transaction_upgrades", rs -> transfer(rs, TransactionType.UPGRADE,
                rs.getString("territory_id"), null, true, details(
                        TransactionDetails.UPGRADE_ID.name(), rs.getString("upgrade_id"),
                        TransactionDetails.NEW_LEVEL.name(), Integer.toString(rs.getInt("upgrade_new_level")))));
        legacyTables.put("transaction_territory_chunk_upkeep", rs -> {
            double costPerChunk = rs.getDouble("cost_per_chunk");
            int numberOfChunks = rs.getInt("number_of_chunks");
            return new TransactionRecord(0, rs.getLong("timestamp"), TransactionType.TERRITORY_CHUNK_UPKEEP,
                    costPerChunk * numberOfChunks, 0, rs.getString("territory_id"), null, null,
                    rs.getInt("enough_money") != 0, details(
                    TransactionDetails.COST_PER_CHUNK.name(), Double.toString(costPerChunk),
                    TransactionDetails.NUMBER_OF_CHUNKS.name(), Integer.toString(numberOfChunks)));
        });
        // Never written by any transaction: only dropped.
        legacyTables.put("transaction_change_territory_name", null);
    }

    void migrate(Connection conn, Inserter inserter) {
        List<String> existingTables = new ArrayList<>();
        try {
            for (String table : legacyTables.keySet()) {
                if (tableExists(conn, table)) {
                    existingTables.add(table);
                }
            }
            if (tableExists(conn, INDEX_TABLE)) {
                existingTables.add(INDEX_TABLE);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Could not look for old transaction tables", e);
            return;
        }
        if (existingTables.isEmpty()) {
            return;
        }

        logger.info("[TaN] Migrating transactions to the new " + TransactionManager.TABLE + " table...");
        List<TransactionRecord> migrated = new ArrayList<>();
        for (String table : existingTables) {
            RowMapper mapper = legacyTables.get(table);
            if (mapper == null) {
                continue;
            }
            try {
                migrated.addAll(readTable(conn, table, mapper));
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "[TaN] Transaction migration aborted while reading " + table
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
            for (String table : existingTables) {
                statement.executeUpdate("DROP TABLE " + table);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Transactions were migrated but old tables could not be dropped."
                    + " Drop them manually to avoid a second migration: " + existingTables, e);
            return;
        }
        logger.info("[TaN] " + migrated.size() + " transactions migrated.");
    }

    private List<TransactionRecord> readTable(Connection conn, String table, RowMapper mapper) throws SQLException {
        List<TransactionRecord> result = new ArrayList<>();
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT * FROM " + table)) {
            while (rs.next()) {
                result.add(mapper.map(rs));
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
