package org.leralix.tan.storage.database.transactions;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import org.jetbrains.annotations.Nullable;

import javax.sql.DataSource;
import java.lang.reflect.Type;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Stores every money movement in a single ledger table ({@code tan_transaction}).
 * <p>
 * Writes are queued and inserted in batches on a dedicated thread, so recording a transaction
 * never blocks the server thread. Reads flush the queue first, so a history always contains
 * the transactions registered before it was opened.
 */
public class TransactionManager {

    static final String TABLE = "tan_transaction";

    private static final Type DETAILS_TYPE = new TypeToken<Map<TransactionDetails, String>>() {}.getType();

    private final DataSource dataSource;
    private final Logger logger;
    private final ExecutorService writer;
    private final Gson gson = new Gson();

    private final Queue<TransactionRecord> pending = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean flushScheduled = new AtomicBoolean(false);

    public TransactionManager(DataSource dataSource, Logger logger) {
        this(dataSource, logger, Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "TaN-Transactions");
            thread.setDaemon(true);
            return thread;
        }));
    }

    public TransactionManager(DataSource dataSource, Logger logger, ExecutorService writer) {
        this.dataSource = dataSource;
        this.logger = logger;
        this.writer = writer;
        initialize();
    }

    private void initialize() {
        try (Connection conn = dataSource.getConnection()) {
            createSchema(conn);
            new LegacyTransactionMigrator(logger).migrate(conn, this::insert);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Error while preparing the transaction table", e);
        }
    }

    private void createSchema(Connection conn) throws SQLException {
        String dbName = conn.getMetaData().getDatabaseProductName().toLowerCase(Locale.ROOT);
        boolean isMySql = dbName.contains("mysql") || dbName.contains("mariadb");

        String idColumn;
        if (dbName.contains("sqlite")) {
            idColumn = "INTEGER PRIMARY KEY AUTOINCREMENT";
        } else if (isMySql) {
            idColumn = "BIGINT AUTO_INCREMENT PRIMARY KEY";
        } else {
            idColumn = "BIGSERIAL PRIMARY KEY";
        }

        String columns = """
                id %s,
                created_at BIGINT NOT NULL,
                type VARCHAR(32) NOT NULL,
                amount DOUBLE PRECISION NOT NULL,
                fee DOUBLE PRECISION NOT NULL DEFAULT 0,
                from_id VARCHAR(36) NULL,
                to_id VARCHAR(36) NULL,
                fee_to_id VARCHAR(36) NULL,
                success SMALLINT NOT NULL DEFAULT 1,
                details TEXT NULL""".formatted(idColumn);

        String[][] indexes = {
                {"idx_tan_transaction_from", "from_id, created_at"},
                {"idx_tan_transaction_to", "to_id, created_at"},
                {"idx_tan_transaction_fee_to", "fee_to_id, created_at"},
                {"idx_tan_transaction_date", "created_at"}
        };

        try (Statement statement = conn.createStatement()) {
            if (isMySql) {
                // MySQL has no "CREATE INDEX IF NOT EXISTS": declare indexes with the table.
                StringBuilder sql = new StringBuilder("CREATE TABLE IF NOT EXISTS " + TABLE + " (" + columns);
                for (String[] index : indexes) {
                    sql.append(",\n INDEX ").append(index[0]).append(" (").append(index[1]).append(")");
                }
                statement.executeUpdate(sql.append(")").toString());
            } else {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + TABLE + " (" + columns + ")");
                for (String[] index : indexes) {
                    statement.executeUpdate("CREATE INDEX IF NOT EXISTS " + index[0] + " ON " + TABLE + " (" + index[1] + ")");
                }
            }
        }
    }

    /**
     * Queue a transaction to be stored. Never blocks the calling thread.
     */
    public void register(TransactionRecord transaction) {
        pending.add(transaction);
        if (flushScheduled.compareAndSet(false, true)) {
            try {
                writer.execute(this::flushPending);
            } catch (RejectedExecutionException e) {
                // Writer already stopped (plugin disabling): store synchronously
                flushPending();
            }
        }
    }

    /**
     * Write every queued transaction to the database.
     */
    public synchronized void flushPending() {
        flushScheduled.set(false);
        List<TransactionRecord> batch = new ArrayList<>();
        TransactionRecord transaction;
        while ((transaction = pending.poll()) != null) {
            batch.add(transaction);
        }
        if (batch.isEmpty()) {
            return;
        }

        try (Connection conn = dataSource.getConnection()) {
            insert(conn, batch);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Error while storing " + batch.size() + " transaction(s)", e);
        }
    }

    void insert(Connection conn, List<TransactionRecord> transactions) throws SQLException {
        String sql = "INSERT INTO " + TABLE
                + " (created_at, type, amount, fee, from_id, to_id, fee_to_id, success, details)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (TransactionRecord transaction : transactions) {
                ps.setLong(1, transaction.timestamp());
                ps.setString(2, transaction.type().name());
                ps.setDouble(3, transaction.amount());
                ps.setDouble(4, transaction.fee());
                ps.setString(5, transaction.fromId());
                ps.setString(6, transaction.toId());
                ps.setString(7, transaction.feeToId());
                ps.setInt(8, transaction.success() ? 1 : 0);
                ps.setString(9, transaction.details().isEmpty() ? null : gson.toJson(transaction.details()));
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }

    /**
     * Get the most recent transactions involving an entity, as payer, receiver or fee receiver.
     *
     * @param entityID Player UUID or territory ID
     * @param type     Wanted type, {@link TransactionType#ALL} for every type
     * @param limit    Maximum number of transactions returned
     * @return The transactions, most recent first
     */
    public List<TransactionRecord> getTransactionsOf(String entityID, TransactionType type, int limit) {
        flushPending();

        boolean filterType = type != TransactionType.ALL;
        String sql = "SELECT id, created_at, type, amount, fee, from_id, to_id, fee_to_id, success, details"
                + " FROM " + TABLE
                + " WHERE (from_id = ? OR to_id = ? OR fee_to_id = ?)"
                + (filterType ? " AND type = ?" : "")
                + " ORDER BY created_at DESC, id DESC"
                + " LIMIT ?";

        List<TransactionRecord> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int index = 1;
            ps.setString(index++, entityID);
            ps.setString(index++, entityID);
            ps.setString(index++, entityID);
            if (filterType) {
                ps.setString(index++, type.name());
            }
            ps.setInt(index, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransactionRecord transaction = read(rs);
                    if (transaction != null) {
                        result.add(transaction);
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "[TaN] Error while reading transactions of " + entityID, e);
        }
        return result;
    }

    private @Nullable TransactionRecord read(ResultSet rs) throws SQLException {
        String typeName = rs.getString("type");
        TransactionType type;
        try {
            type = TransactionType.valueOf(typeName);
        } catch (IllegalArgumentException e) {
            logger.warning("[TaN] Unknown transaction type in database: " + typeName);
            return null;
        }

        return new TransactionRecord(
                rs.getLong("id"),
                rs.getLong("created_at"),
                type,
                rs.getDouble("amount"),
                rs.getDouble("fee"),
                rs.getString("from_id"),
                rs.getString("to_id"),
                rs.getString("fee_to_id"),
                rs.getInt("success") != 0,
                parseDetails(rs.getString("details"))
        );
    }

    private Map<TransactionDetails, String> parseDetails(@Nullable String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            Map<TransactionDetails, String> details = gson.fromJson(json, DETAILS_TYPE);
            return details == null ? Map.of() : details;
        } catch (JsonParseException e) {
            logger.warning("[TaN] Invalid transaction details: " + json);
            return Map.of();
        }
    }

    /**
     * Delete transactions older than the given number of days. Runs on the writer thread.
     */
    public void deleteOldTransactions(int days) {
        long threshold = System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L;
        Runnable task = () -> {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM " + TABLE + " WHERE created_at < ?")) {
                ps.setLong(1, threshold);
                int deleted = ps.executeUpdate();
                if (deleted > 0) {
                    logger.info(() -> "[TaN] Deleted " + deleted + " old transactions");
                }
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "[TaN] Error while deleting old transactions", e);
            }
        };
        try {
            writer.execute(task);
        } catch (RejectedExecutionException e) {
            task.run();
        }
    }

    /**
     * Stop the writer thread and store every queued transaction. Call when the plugin is disabled.
     */
    public void close() {
        writer.shutdown();
        try {
            if (!writer.awaitTermination(10, TimeUnit.SECONDS)) {
                logger.warning("[TaN] Transaction writer did not stop in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        flushPending();
    }
}
