package org.leralix.tan.storage.database.transactions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteDataSource;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class TransactionManagerTest {

    private static final String PLAYER = "4f6d2a2e-0a57-4d4f-9a35-6b1a1b9c2d11";
    private static final String OTHER_PLAYER = "9b0e5f3c-2c1d-4e8b-8f6a-3d2c1b0a9e88";

    @TempDir
    Path tempDir;

    private SQLiteDataSource dataSource;
    private TransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + tempDir.resolve("test.db"));
    }

    @AfterEach
    void tearDown() {
        if (transactionManager != null) {
            transactionManager.close();
        }
    }

    private TransactionManager newManager() {
        transactionManager = new TransactionManager(dataSource, Logger.getLogger("test"));
        return transactionManager;
    }

    private static TransactionRecord transaction(TransactionType type, long timestamp, String from, String to, String feeTo) {
        return new TransactionRecord(0, timestamp, type, 100, feeTo == null ? 0 : 10, from, to, feeTo, true, Map.of(TransactionDetails.PROPERTY_ID, "P1"));
    }

    @Test
    void registeredTransactionsAreFoundForEveryParticipant() {
        TransactionManager manager = newManager();
        manager.register(transaction(TransactionType.SELLING_PROPERTY, 1000, PLAYER, OTHER_PLAYER, "T1"));

        for (String participant : List.of(PLAYER, OTHER_PLAYER, "T1")) {
            List<TransactionRecord> found = manager.getTransactionsOf(participant, TransactionType.ALL, 10);
            assertEquals(1, found.size(), "Transaction not found for " + participant);
        }
        assertTrue(manager.getTransactionsOf("T2", TransactionType.ALL, 10).isEmpty());

        TransactionRecord stored = manager.getTransactionsOf("T1", TransactionType.ALL, 10).getFirst();
        assertEquals(TransactionType.SELLING_PROPERTY, stored.type());
        assertEquals(100, stored.amount());
        assertEquals(10, stored.fee());
        assertEquals("P1", stored.detail(TransactionDetails.PROPERTY_ID));
        assertTrue(stored.success());
    }

    @Test
    void transactionsAreFilteredByTypeAndSortedByDate() {
        TransactionManager manager = newManager();
        manager.register(transaction(TransactionType.DONATION, 1000, PLAYER, "T1", null));
        manager.register(transaction(TransactionType.RETRIEVE, 3000, "T1", PLAYER, null));
        manager.register(transaction(TransactionType.DONATION, 2000, PLAYER, "T1", null));

        List<TransactionRecord> all = manager.getTransactionsOf("T1", TransactionType.ALL, 10);
        assertEquals(List.of(3000L, 2000L, 1000L), all.stream().map(TransactionRecord::timestamp).toList());

        List<TransactionRecord> donations = manager.getTransactionsOf("T1", TransactionType.DONATION, 10);
        assertEquals(2, donations.size());
        assertTrue(donations.stream().allMatch(t -> t.type() == TransactionType.DONATION));

        assertEquals(1, manager.getTransactionsOf("T1", TransactionType.ALL, 1).size());
    }

    @Test
    void oldTransactionsAreDeleted() {
        TransactionManager manager = newManager();
        long now = System.currentTimeMillis();
        manager.register(transaction(TransactionType.DONATION, now - 10L * 24 * 3600 * 1000, PLAYER, "T1", null));
        manager.register(transaction(TransactionType.DONATION, now, PLAYER, "T1", null));
        manager.flushPending();

        manager.deleteOldTransactions(5);
        manager.close();
        transactionManager = null;

        assertEquals(1, newManager().getTransactionsOf("T1", TransactionType.ALL, 10).size());
    }

    @Test
    void legacyTablesAreMigratedThenDropped() throws SQLException {
        try (Connection conn = dataSource.getConnection(); Statement statement = conn.createStatement()) {
            statement.executeUpdate("CREATE TABLE transaction_index (id INTEGER PRIMARY KEY AUTOINCREMENT, id_transaction BIGINT, concerned VARCHAR(32), type VARCHAR(32))");
            statement.executeUpdate("CREATE TABLE transaction_payment (id INTEGER PRIMARY KEY AUTOINCREMENT, timestamp TIMESTAMP, sender_id BIGINT, receiver_id BIGINT, amount DOUBLE PRECISION)");
            statement.executeUpdate("CREATE TABLE transaction_renting_property (id INTEGER PRIMARY KEY AUTOINCREMENT, timestamp TIMESTAMP, territory_id BIGINT, property_id VARCHAR(32), seller_id VARCHAR(32), buyer_id VARCHAR(32), amount DOUBLE PRECISION, tax_percentage DOUBLE PRECISION)");
            statement.executeUpdate("CREATE TABLE transaction_territory_chunk_upkeep (id INTEGER PRIMARY KEY AUTOINCREMENT, timestamp TIMESTAMP, territory_id BIGINT, cost_per_chunk DOUBLE PRECISION, number_of_chunks INT, enough_money SMALLINT)");
            statement.executeUpdate("INSERT INTO transaction_payment (timestamp, sender_id, receiver_id, amount) VALUES (1000, '" + PLAYER + "', '" + OTHER_PLAYER + "', 50)");
            statement.executeUpdate("INSERT INTO transaction_renting_property (timestamp, territory_id, property_id, seller_id, buyer_id, amount, tax_percentage) VALUES (2000, 'T1', 'P1', '" + OTHER_PLAYER + "', '" + PLAYER + "', 20, 0.1)");
            statement.executeUpdate("INSERT INTO transaction_territory_chunk_upkeep (timestamp, territory_id, cost_per_chunk, number_of_chunks, enough_money) VALUES (3000, 'T1', 2, 5, 0)");
        }

        TransactionManager manager = newManager();

        assertEquals(2, manager.getTransactionsOf(PLAYER, TransactionType.ALL, 10).size());

        List<TransactionRecord> townTransactions = manager.getTransactionsOf("T1", TransactionType.ALL, 10);
        assertEquals(2, townTransactions.size());

        TransactionRecord upkeep = townTransactions.getFirst();
        assertEquals(TransactionType.TERRITORY_CHUNK_UPKEEP, upkeep.type());
        assertEquals(10, upkeep.amount());
        assertFalse(upkeep.success());
        assertEquals(5, upkeep.detailAsInt(TransactionDetails.NUMBER_OF_CHUNKS));

        TransactionRecord rent = townTransactions.get(1);
        assertEquals(TransactionType.RENTING_PROPERTY, rent.type());
        assertEquals(PLAYER, rent.fromId());
        assertEquals(OTHER_PLAYER, rent.toId());
        assertEquals("T1", rent.feeToId());

        try (Connection conn = dataSource.getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, null, "transaction_%", null)) {
            assertFalse(rs.next(), "Legacy tables should have been dropped");
        }

        // A second start must not migrate twice
        manager.close();
        transactionManager = null;
        assertEquals(2, newManager().getTransactionsOf(PLAYER, TransactionType.ALL, 10).size());
    }
}
