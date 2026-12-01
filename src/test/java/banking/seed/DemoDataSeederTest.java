package banking.seed;

import banking.dao.DatabaseConnection;
import banking.security.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DemoDataSeederTest {
    @TempDir
    Path temporaryDirectory;

    private Path databasePath;

    @BeforeEach
    void createTemporaryDatabase() throws Exception {
        databasePath = temporaryDirectory.resolve("seeder-test.db");
        try (Connection connection = openDatabase()) {
            DatabaseConnection.initializeSchema(connection);
        }
    }

    @Test
    void seedsTenUniqueUsersAndLinkedPresentationDataOnlyOnce() throws Exception {
        Path handout = temporaryDirectory.resolve("presentation-demo-credentials.txt");
        try (Connection connection = openDatabase()) {
            DemoDataSeeder.SeedResult result = DemoDataSeeder.seed(connection, handout);
            assertEquals(DemoDataSeeder.SeedState.INSERTED, result.state());
            assertEquals(8, count(connection, "customers"));
            assertEquals(2, count(connection, "bank_staff"));
            assertEquals(10, count(connection, "users"));
            assertEquals(8, countWhere(connection, "users", "role = 'CUSTOMER'"));
            assertEquals(2, countWhere(connection, "users", "role = 'STAFF'"));
            assertEquals(10, count(connection, "accounts"));
            assertEquals(21, count(connection, "transactions"));
            assertEquals(7, countWhere(connection, "customers", "category = 'RegularCustomer'"));
            assertEquals(1, countWhere(connection, "customers", "category = 'CompanyCustomer'"));
            assertTrue(countWhere(connection, "accounts", "account_type = 'SavingsAccount'") > 0);
            assertTrue(countWhere(connection, "accounts", "account_type = 'InvestmentAccount'") > 0);
            assertTrue(countWhere(connection, "accounts", "account_type = 'ChequeAccount'") > 0);
            assertEquals(0, countWhere(connection,
                    "accounts", "customer_id NOT IN (SELECT customer_id FROM customers)"));
            assertEquals(0, countWhere(connection,
                    "transactions", "account_number NOT IN (SELECT account_number FROM accounts)"));
            assertSampleTransactionBalances(connection);

            Map<String, String> handoutPasswords = readHandout(handout);
            assertEquals(10, handoutPasswords.size());
            assertEquals(Set.of("thato", "neo", "kago", "naledi", "bokamoso",
                    "gomolemo", "otsile", "metsi", "masego", "otsile.staff"),
                    handoutPasswords.keySet());
            assertEquals(10, new HashSet<>(handoutPasswords.values()).size());
            assertTrue(handoutPasswords.values().stream().allMatch(password ->
                    password.matches("\\d{4}")));
            assertCredentialsMatch(connection, handoutPasswords);

            DemoDataSeeder.SeedResult refreshed =
                    DemoDataSeeder.refreshCredentials(connection, handout);
            assertEquals(DemoDataSeeder.SeedState.COMPLETE, refreshed.state());
            Map<String, String> refreshedPasswords = readHandout(handout);
            assertEquals(handoutPasswords.keySet(), refreshedPasswords.keySet());
            assertEquals(10, new HashSet<>(refreshedPasswords.values()).size());
            assertTrue(refreshedPasswords.values().stream().allMatch(password ->
                    password.matches("\\d{4}") && !handoutPasswords.containsValue(password)));
            assertCredentialsMatch(connection, refreshedPasswords);
            assertEquals(10, count(connection, "users"));
            assertEquals(21, count(connection, "transactions"));

            byte[] originalHandout = Files.readAllBytes(handout);
            DemoDataSeeder.SeedResult repeated = DemoDataSeeder.seed(connection, handout);
            assertEquals(DemoDataSeeder.SeedState.COMPLETE, repeated.state());
            assertArrayEquals(originalHandout, Files.readAllBytes(handout));
            assertEquals(10, count(connection, "users"));
            assertEquals(21, count(connection, "transactions"));
        }
    }

    @Test
    void dryRunDoesNotWriteToDatabaseOrCreateHandout() throws Exception {
        Path handout = temporaryDirectory.resolve("presentation-demo-credentials.txt");
        try (Connection connection = openDatabase()) {
            assertEquals(DemoDataSeeder.SeedState.READY, DemoDataSeeder.inspect(connection).state());
            assertEquals(0, count(connection, "customers"));
            assertEquals(0, count(connection, "bank_staff"));
            assertFalse(Files.exists(handout));
        }
    }

    @Test
    void partialIdentifierConflictRollsBackWithoutChangingExistingRows() throws Exception {
        Path handout = temporaryDirectory.resolve("presentation-demo-credentials.txt");
        try (Connection connection = openDatabase()) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO customers "
                        + "(customer_id, category, first_name, surname) "
                        + "VALUES ('DEMO-CUST-001', 'RegularCustomer', 'Existing', 'Record')");
            }

            assertThrows(IllegalStateException.class, () -> DemoDataSeeder.seed(connection, handout));
            assertEquals(1, count(connection, "customers"));
            assertEquals(0, count(connection, "bank_staff"));
            assertEquals(0, count(connection, "users"));
            assertFalse(Files.exists(handout));
        }
    }

    @Test
    void databaseFailureRollsBackAllRowsAndRemovesHandout() throws Exception {
        Path handout = temporaryDirectory.resolve("presentation-demo-credentials.txt");
        try (Connection connection = openDatabase()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TRIGGER reject_demo_users BEFORE INSERT ON users "
                        + "BEGIN SELECT RAISE(ABORT, 'test failure'); END");
            }

            assertThrows(Exception.class, () -> DemoDataSeeder.seed(connection, handout));
            assertEquals(0, count(connection, "customers"));
            assertEquals(0, count(connection, "bank_staff"));
            assertEquals(0, count(connection, "users"));
            assertEquals(0, count(connection, "accounts"));
            assertEquals(0, count(connection, "transactions"));
            assertFalse(Files.exists(handout));
        }
    }

    @Test
    void credentialRefreshFailureRestoresDatabaseAndHandout() throws Exception {
        Path handout = temporaryDirectory.resolve("presentation-demo-credentials.txt");
        try (Connection connection = openDatabase()) {
            DemoDataSeeder.seed(connection, handout);
            byte[] originalHandout = Files.readAllBytes(handout);
            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TRIGGER reject_demo_user_updates BEFORE UPDATE ON users "
                        + "BEGIN SELECT RAISE(ABORT, 'test failure'); END");
            }

            assertThrows(Exception.class, () -> DemoDataSeeder.refreshCredentials(connection, handout));
            assertArrayEquals(originalHandout, Files.readAllBytes(handout));
            assertEquals(10, count(connection, "users"));
            assertEquals(8, count(connection, "customers"));
            assertEquals(10, count(connection, "accounts"));
        }
    }

    private static Map<String, String> readHandout(Path handout) throws Exception {
        Map<String, String> credentials = new java.util.LinkedHashMap<>();
        String username = null;
        for (String line : Files.readAllLines(handout)) {
            if (line.startsWith("Username: ")) {
                username = line.substring("Username: ".length());
            } else if (username != null && line.startsWith("Initial password: ")) {
                credentials.put(username, line.substring("Initial password: ".length()));
                username = null;
            }
        }
        return credentials;
    }

    private static void assertCredentialsMatch(Connection connection, Map<String, String> credentials)
            throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT password_hash, password_salt FROM users WHERE username = ?")) {
            for (Map.Entry<String, String> credential : credentials.entrySet()) {
                statement.setString(1, credential.getKey());
                try (ResultSet rs = statement.executeQuery()) {
                    assertTrue(rs.next());
                    assertNotEquals(credential.getValue(), rs.getString("password_hash"));
                    assertTrue(PasswordService.matches(
                            credential.getValue(), rs.getString("password_salt"), rs.getString("password_hash")));
                }
            }
        }
    }

    private Connection openDatabase() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static int count(Connection connection, String table) throws Exception {
        return countWhere(connection, table, "1 = 1");
    }

    private static int countWhere(Connection connection, String table, String condition) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table + " WHERE " + condition)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }

    private static void assertSampleTransactionBalances(Connection connection) throws Exception {
        try (Statement accounts = connection.createStatement();
             ResultSet accountRows = accounts.executeQuery(
                     "SELECT account_number, balance FROM accounts WHERE account_number LIKE 'DEMO-%'")) {
            while (accountRows.next()) {
                BigDecimal balance = BigDecimal.ZERO;
                try (PreparedStatement transactions = connection.prepareStatement(
                        "SELECT transaction_type, amount, balance_after FROM transactions "
                                + "WHERE account_number = ? ORDER BY transaction_date, transaction_id")) {
                    transactions.setString(1, accountRows.getString("account_number"));
                    try (ResultSet rows = transactions.executeQuery()) {
                        while (rows.next()) {
                            BigDecimal amount = new BigDecimal(rows.getString("amount"));
                            String type = rows.getString("transaction_type");
                            balance = type.contains("WITHDRAWAL") || type.endsWith("TRANSFER_OUT")
                                    ? balance.subtract(amount) : balance.add(amount);
                            assertEquals(0, balance.compareTo(new BigDecimal(rows.getString("balance_after"))));
                        }
                    }
                }
                assertEquals(0, balance.compareTo(new BigDecimal(accountRows.getString("balance"))));
            }
        }
    }
}
