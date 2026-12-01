package banking.seed;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import banking.security.PasswordService;

public final class DemoDataSeeder {
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final List<CustomerSeed> CUSTOMERS = List.of(
            new CustomerSeed("DEMO-CUST-001", "Individual", "Thato", "Molefe",
                    "BW-DEMO-ID-1001", null, "Plot 1842, Block 8, Gaborone",
                    "+267 7100 0101", "thato.molefe@example.test", "thato"),
            new CustomerSeed("DEMO-CUST-002", "Individual", "Neo", "Kgosidintsi",
                    "BW-DEMO-ID-1002", null, "Plot 327, Extension 12, Gaborone",
                    "+267 7100 0102", "neo.kgosidintsi@example.test", "neo"),
            new CustomerSeed("DEMO-CUST-003", "Individual", "Kago", "Tsholofelo",
                    "BW-DEMO-ID-1003", null, "Plot 91, Boseja, Maun",
                    "+267 7100 0103", "kago.tsholofelo@example.test", "kago"),
            new CustomerSeed("DEMO-CUST-004", "Individual", "Naledi", "Morupisi",
                    "BW-DEMO-ID-1004", null, "Plot 612, Phase 2, Gaborone",
                    "+267 7100 0104", "naledi.morupisi@example.test", "naledi"),
            new CustomerSeed("DEMO-CUST-005", "Individual", "Bokamoso", "Dube",
                    "BW-DEMO-ID-1005", null, "Plot 45, Mokgosi, Francistown",
                    "+267 7100 0105", "bokamoso.dube@example.test", "bokamoso"),
            new CustomerSeed("DEMO-CUST-006", "Individual", "Gomolemo", "Motsamai",
                    "BW-DEMO-ID-1006", null, "Plot 201, New Stance, Kanye",
                    "+267 7100 0106", "gomolemo.motsamai@example.test", "gomolemo"),
            new CustomerSeed("DEMO-CUST-007", "Individual", "Otsile", "Baitseng",
                    "BW-DEMO-ID-1007", null, "Plot 78, Boseja, Maun",
                    "+267 7100 0107", "otsile.baitseng@example.test", "otsile"),
            new CustomerSeed("DEMO-CUST-008", "Company", "Metsi Valley Foods", "(Company)",
                    "BW-DEMO-BR-2001", "BW-DEMO-TAX-2001",
                    "Unit 4, Commerce Park, Gaborone",
                    "+267 7100 0108", "accounts@metsivalley.example.test", "metsi")
    );

    private static final List<StaffSeed> STAFF = List.of(
            new StaffSeed("DEMO-STF-001", "Masego", "Kgosidintsi",
                    "Branch Manager", "Main Mall Branch", "masego"),
            new StaffSeed("DEMO-STF-002", "Otsile", "Motsumi",
                    "Customer Service Officer", "Francistown Branch", "otsile.staff")
    );

    private static final List<AccountSeed> ACCOUNTS = List.of(
            new AccountSeed("DEMO-SAV-8101", "DEMO-CUST-001", "SavingsAccount",
                    "2041.02", "Main Mall Branch", null, null),
            new AccountSeed("DEMO-CHQ-8102", "DEMO-CUST-001", "ChequeAccount",
                    "1750.00", "Main Mall Branch", "Molefe Design Studio", "Gaborone"),
            new AccountSeed("DEMO-INV-8201", "DEMO-CUST-002", "InvestmentAccount",
                    "7250.00", "Airport Junction Branch", null, null),
            new AccountSeed("DEMO-SAV-8301", "DEMO-CUST-003", "SavingsAccount",
                    "987.50", "Maun Branch", null, null),
            new AccountSeed("DEMO-CHQ-8401", "DEMO-CUST-004", "ChequeAccount",
                    "4380.00", "Main Mall Branch", "Morupisi Logistics", "Gaborone"),
            new AccountSeed("DEMO-INV-8501", "DEMO-CUST-005", "InvestmentAccount",
                    "12500.00", "Francistown Branch", null, null),
            new AccountSeed("DEMO-SAV-8601", "DEMO-CUST-006", "SavingsAccount",
                    "540.00", "Kanye Branch", null, null),
            new AccountSeed("DEMO-CHQ-8701", "DEMO-CUST-007", "ChequeAccount",
                    "3050.00", "Maun Branch", "Baitseng Agri Services", "Maun"),
            new AccountSeed("DEMO-CHQ-8801", "DEMO-CUST-008", "ChequeAccount",
                    "18900.00", "Main Mall Branch", "Metsi Valley Foods", "Gaborone"),
            new AccountSeed("DEMO-SAV-8802", "DEMO-CUST-008", "SavingsAccount",
                    "7800.00", "Main Mall Branch", null, null)
    );

    private static final List<TransactionSeed> TRANSACTIONS = List.of(
            new TransactionSeed("DEMO-TX-0001", "DEMO-SAV-8101", "OPENING_DEPOSIT", "1800.00", "1800.00", 30),
            new TransactionSeed("DEMO-TX-0002", "DEMO-SAV-8101", "DEPOSIT", "240.00", "2040.00", 18),
            new TransactionSeed("DEMO-TX-0003", "DEMO-SAV-8101", "MONTHLY_INTEREST", "1.02", "2041.02", 2),
            new TransactionSeed("DEMO-TX-0004", "DEMO-CHQ-8102", "OPENING_DEPOSIT", "2200.00", "2200.00", 26),
            new TransactionSeed("DEMO-TX-0005", "DEMO-CHQ-8102", "STAFF_WITHDRAWAL", "450.00", "1750.00", 7),
            new TransactionSeed("DEMO-TX-0006", "DEMO-INV-8201", "OPENING_DEPOSIT", "7000.00", "7000.00", 21),
            new TransactionSeed("DEMO-TX-0007", "DEMO-INV-8201", "DEPOSIT", "250.00", "7250.00", 4),
            new TransactionSeed("DEMO-TX-0008", "DEMO-SAV-8301", "OPENING_DEPOSIT", "900.00", "900.00", 20),
            new TransactionSeed("DEMO-TX-0009", "DEMO-SAV-8301", "DEPOSIT", "87.50", "987.50", 3),
            new TransactionSeed("DEMO-TX-0010", "DEMO-CHQ-8401", "OPENING_DEPOSIT", "5000.00", "5000.00", 19),
            new TransactionSeed("DEMO-TX-0011", "DEMO-CHQ-8401", "STAFF_WITHDRAWAL", "620.00", "4380.00", 5),
            new TransactionSeed("DEMO-TX-0012", "DEMO-INV-8501", "OPENING_DEPOSIT", "12000.00", "12000.00", 16),
            new TransactionSeed("DEMO-TX-0013", "DEMO-INV-8501", "DEPOSIT", "500.00", "12500.00", 2),
            new TransactionSeed("DEMO-TX-0014", "DEMO-SAV-8601", "OPENING_DEPOSIT", "500.00", "500.00", 12),
            new TransactionSeed("DEMO-TX-0015", "DEMO-SAV-8601", "DEPOSIT", "40.00", "540.00", 1),
            new TransactionSeed("DEMO-TX-0016", "DEMO-CHQ-8701", "OPENING_DEPOSIT", "3200.00", "3200.00", 11),
            new TransactionSeed("DEMO-TX-0017", "DEMO-CHQ-8701", "STAFF_WITHDRAWAL", "150.00", "3050.00", 1),
            new TransactionSeed("DEMO-TX-0018", "DEMO-CHQ-8801", "OPENING_DEPOSIT", "20000.00", "20000.00", 9),
            new TransactionSeed("DEMO-TX-0019", "DEMO-CHQ-8801", "STAFF_WITHDRAWAL", "1100.00", "18900.00", 1),
            new TransactionSeed("DEMO-TX-0020", "DEMO-SAV-8802", "OPENING_DEPOSIT", "7500.00", "7500.00", 8),
            new TransactionSeed("DEMO-TX-0021", "DEMO-SAV-8802", "DEPOSIT", "300.00", "7800.00", 1)
    );

    private DemoDataSeeder() {}

    public static void main(String[] args) throws Exception {
        Arguments options = Arguments.parse(args);
        Path database = options.database().toAbsolutePath().normalize();
        if (!Files.isRegularFile(database)) {
            throw new IllegalArgumentException("The selected database must already exist.");
        }

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database)) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                if (options.dryRun()) {
                    statement.execute("PRAGMA query_only = ON");
                }
            }

            SeedResult result = options.dryRun()
                    ? inspect(connection)
                    : options.refreshCredentials()
                            ? refreshCredentials(connection, options.credentials().toAbsolutePath().normalize())
                            : seed(connection, options.credentials().toAbsolutePath().normalize());
            System.out.println(result.message());
        }
    }

    static SeedResult inspect(Connection connection) throws SQLException {
        Preflight preflight = checkExistingData(connection);
        return switch (preflight.state()) {
            case READY -> new SeedResult(SeedState.READY,
                    "Dry run clean: would insert 8 customers, 2 staff, 10 users, "
                            + "10 accounts and 21 transactions.");
            case COMPLETE -> new SeedResult(SeedState.COMPLETE,
                    "Sample data is already complete; no records would be inserted.");
            case CONFLICT -> new SeedResult(SeedState.CONFLICT,
                    "Sample-data identifiers or usernames already exist partially; no changes were made.");
            case INSERTED -> throw new IllegalStateException("Unexpected seeder preflight state.");
        };
    }

    static SeedResult seed(Connection connection, Path credentialsPath) throws Exception {
        Path destination = credentialsPath.toAbsolutePath().normalize();
        boolean originalAutoCommit = connection.getAutoCommit();
        Path writtenCredentials = null;
        try {
            connection.setAutoCommit(false);
            Preflight preflight = checkExistingData(connection);
            if (preflight.state() == SeedState.COMPLETE) {
                connection.rollback();
                return new SeedResult(SeedState.COMPLETE,
                        "Sample data is already complete; no records were inserted.");
            }
            if (preflight.state() == SeedState.CONFLICT) {
                connection.rollback();
                throw new IllegalStateException(
                        "Sample-data identifiers or usernames already exist partially; no changes were made.");
            }
            if (Files.exists(destination)) {
                throw new IllegalArgumentException("Credentials handout already exists; refusing to overwrite it.");
            }

            List<Credential> credentials = createCredentials();
            writtenCredentials = writeCredentials(destination, credentials);
            insertCustomers(connection);
            insertStaff(connection);
            insertAccounts(connection);
            insertTransactions(connection);
            insertUsers(connection, credentials);
            connection.commit();
            return new SeedResult(SeedState.INSERTED,
                    "Inserted 8 customers, 2 staff, 10 users, 10 accounts and 21 transactions. "
                            + "Private credentials handout: " + destination);
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            if (writtenCredentials != null) {
                try {
                    Files.deleteIfExists(writtenCredentials);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }
            throw e;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    static SeedResult refreshCredentials(Connection connection, Path credentialsPath) throws Exception {
        Path destination = credentialsPath.toAbsolutePath().normalize();
        if (!Files.isRegularFile(destination)) {
            throw new IllegalArgumentException("Existing credentials handout was not found.");
        }

        byte[] previousHandout = Files.readAllBytes(destination);
        Set<String> previousPasswords = passwordsIn(previousHandout);
        if (previousPasswords.size() != 10) {
            throw new IllegalStateException("Existing handout must contain all 10 sample credentials.");
        }

        boolean originalAutoCommit = connection.getAutoCommit();
        Path newHandout = null;
        boolean handoutReplaced = false;
        try {
            connection.setAutoCommit(false);
            verifySampleRecords(connection);
            List<Credential> credentials = createCredentials(previousPasswords);
            newHandout = writeCredentialsTemp(destination, credentials);
            updateUsers(connection, credentials);
            Files.move(newHandout, destination,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            handoutReplaced = true;
            connection.commit();
            return new SeedResult(SeedState.COMPLETE,
                    "Updated usernames and password hashes for 10 sample users; handout refreshed.");
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            if (handoutReplaced) {
                try {
                    restoreHandout(destination, previousHandout);
                } catch (IOException restoreError) {
                    e.addSuppressed(restoreError);
                }
            } else if (newHandout != null) {
                try {
                    Files.deleteIfExists(newHandout);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }
            throw e;
        } finally {
            java.util.Arrays.fill(previousHandout, (byte) 0);
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    private static void verifySampleRecords(Connection connection) throws SQLException {
        if (countIds(connection, "customers", "customer_id",
                CUSTOMERS.stream().map(CustomerSeed::id).toList()) != CUSTOMERS.size()
                || countIds(connection, "bank_staff", "staff_id",
                STAFF.stream().map(StaffSeed::id).toList()) != STAFF.size()
                || countIds(connection, "accounts", "account_number",
                ACCOUNTS.stream().map(AccountSeed::number).toList()) != ACCOUNTS.size()
                || countIds(connection, "transactions", "transaction_id",
                TRANSACTIONS.stream().map(TransactionSeed::id).toList()) != TRANSACTIONS.size()) {
            throw new IllegalStateException("Cannot refresh credentials: sample business records are incomplete.");
        }

        for (CustomerSeed customer : CUSTOMERS) {
            requireUserRole(connection, customer.id(), "CUSTOMER");
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT COUNT(*) FROM customers WHERE customer_id = ?")) {
                statement.setString(1, customer.id());
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) != 1) {
                        throw new IllegalStateException("Sample customer record is missing.");
                    }
                }
            }
        }
        for (StaffSeed staff : STAFF) {
            requireUserRole(connection, staff.id(), "STAFF");
        }
        for (AccountSeed account : ACCOUNTS) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT COUNT(*) FROM accounts WHERE account_number = ? AND customer_id = ? AND account_type = ?")) {
                statement.setString(1, account.number());
                statement.setString(2, account.customerId());
                statement.setString(3, account.type());
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) != 1) {
                        throw new IllegalStateException("Sample account link is incorrect.");
                    }
                }
            }
        }
    }

    private static void requireUserRole(Connection connection, String userId, String expectedRole)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE user_id = ? AND role = ?")) {
            statement.setString(1, userId);
            statement.setString(2, expectedRole);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new IllegalStateException("Sample authentication identity is missing or has the wrong role.");
                }
            }
        }
    }

    private static void updateUsers(Connection connection, List<Credential> credentials) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?) AND user_id <> ?";
        String updateSql = "UPDATE users SET username = ?, password_hash = ?, password_salt = ? "
                + "WHERE user_id = ? AND role = ?";
        try (PreparedStatement check = connection.prepareStatement(checkSql);
             PreparedStatement update = connection.prepareStatement(updateSql)) {
            for (Credential credential : credentials) {
                String role = "Bank Staff".equals(credential.role()) ? "STAFF" : "CUSTOMER";
                check.setString(1, credential.username());
                check.setString(2, credential.userId());
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) != 0) {
                        throw new IllegalStateException("A requested username is already in use.");
                    }
                }

                String salt = PasswordService.newSalt();
                update.setString(1, credential.username());
                update.setString(2, PasswordService.hash(credential.password(), salt));
                update.setString(3, salt);
                update.setString(4, credential.userId());
                update.setString(5, role);
                if (update.executeUpdate() != 1) {
                    throw new IllegalStateException("Unable to update a sample authentication record.");
                }
            }
        }
    }

    private static Set<String> passwordsIn(byte[] handout) {
        Set<String> passwords = new HashSet<>();
        for (String line : new String(handout, StandardCharsets.UTF_8).split("\\R")) {
            if (line.startsWith("Initial password: ")) {
                passwords.add(line.substring("Initial password: ".length()));
            }
        }
        return passwords;
    }

    private static void restoreHandout(Path destination, byte[] contents) throws IOException {
        Path temporary = createPrivateTempFile(destination.getParent());
        try {
            Files.write(temporary, contents);
            Files.move(temporary, destination,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (Exception e) {
            Files.deleteIfExists(temporary);
            throw e;
        }
    }

    private static Preflight checkExistingData(Connection connection) throws SQLException {
        int customerCount = countIds(connection, "customers", "customer_id",
                CUSTOMERS.stream().map(CustomerSeed::id).toList());
        int staffCount = countIds(connection, "bank_staff", "staff_id",
                STAFF.stream().map(StaffSeed::id).toList());
        int accountCount = countIds(connection, "accounts", "account_number",
                ACCOUNTS.stream().map(AccountSeed::number).toList());
        int transactionCount = countIds(connection, "transactions", "transaction_id",
                TRANSACTIONS.stream().map(TransactionSeed::id).toList());
        List<String> allUserIds = new ArrayList<>();
        List<String> usernames = new ArrayList<>();
        CUSTOMERS.forEach(customer -> {
            allUserIds.add(customer.id());
            usernames.add(customer.username());
        });
        STAFF.forEach(staff -> {
            allUserIds.add(staff.id());
            usernames.add(staff.username());
        });
        int userIdCount = countIds(connection, "users", "user_id", allUserIds);
        int usernameCount = countIds(connection, "users", "username", usernames);

        int total = customerCount + staffCount + accountCount + transactionCount
                + userIdCount + usernameCount;
        if (total == 0) {
            return new Preflight(SeedState.READY);
        }
        if (customerCount == CUSTOMERS.size()
                && staffCount == STAFF.size()
                && accountCount == ACCOUNTS.size()
                && transactionCount == TRANSACTIONS.size()
                && userIdCount == 10
                && usernameCount == 10) {
            return new Preflight(SeedState.COMPLETE);
        }
        return new Preflight(SeedState.CONFLICT);
    }

    private static int countIds(Connection connection, String table, String column,
                                List<String> identifiers) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + column + " = ?";
        int count = 0;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String identifier : identifiers) {
                statement.setString(1, identifier);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        count += rs.getInt(1);
                    }
                }
            }
        }
        return count;
    }

    private static List<Credential> createCredentials() {
        return createCredentials(Set.of());
    }

    private static List<Credential> createCredentials(Set<String> excludedPasswords) {
        List<Credential> credentials = new ArrayList<>();
        Set<String> usedPasswords = new HashSet<>(excludedPasswords);
        for (CustomerSeed customer : CUSTOMERS) {
            credentials.add(new Credential(customer.id(), "Customer",
                    customer.displayName(), customer.username(), uniquePassword(usedPasswords)));
        }
        for (StaffSeed staff : STAFF) {
            credentials.add(new Credential(staff.id(), "Bank Staff",
                    staff.firstName() + " " + staff.surname(),
                    staff.username(), uniquePassword(usedPasswords)));
        }
        return credentials;
    }

    private static String uniquePassword(Set<String> usedPasswords) {
        String password;
        do {
            password = String.format(Locale.ROOT, "%04d", RANDOM.nextInt(10_000));
        } while (!usedPasswords.add(password));
        return password;
    }

    private static Path writeCredentials(Path destination, List<Credential> credentials) throws IOException {
        Path parent = destination.getParent();
        if (parent == null) {
            throw new IllegalArgumentException("Credentials handout must have a parent directory.");
        }
        Files.createDirectories(parent);
        if (Files.exists(destination)) {
            throw new IllegalArgumentException("Credentials handout already exists; refusing to overwrite it.");
        }

        Path temporary = writeCredentialsTemp(destination, credentials);
        try {
            Files.move(temporary, destination);
            return destination;
        } catch (Exception e) {
            Files.deleteIfExists(temporary);
            throw e;
        }
    }

    private static Path writeCredentialsTemp(Path destination, List<Credential> credentials) throws IOException {
        Path parent = destination.getParent();
        if (parent == null) {
            throw new IllegalArgumentException("Credentials handout must have a parent directory.");
        }
        Files.createDirectories(parent);
        StringBuilder contents = new StringBuilder("Banking System Presentation Credentials\n")
                .append("Keep this file private and distribute it only to the lecturer.\n\n");
        credentials.forEach(credential -> contents
                .append("Name: ").append(credential.name()).append('\n')
                .append("Role: ").append(credential.role()).append('\n')
                .append("Username: ").append(credential.username()).append('\n')
                .append("Initial password: ").append(credential.password()).append("\n\n"));

        Path temporary = createPrivateTempFile(parent);
        try {
            Files.writeString(temporary, contents.toString(), StandardCharsets.UTF_8);
            return temporary;
        } catch (Exception e) {
            Files.deleteIfExists(temporary);
            throw e;
        }
    }

    private static Path createPrivateTempFile(Path parent) throws IOException {
        PosixFileAttributeView posixView =
                Files.getFileAttributeView(parent, PosixFileAttributeView.class);
        if (posixView != null) {
            Set<PosixFilePermission> permissions = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            return Files.createTempFile(parent, ".demo-credentials-", ".tmp",
                    PosixFilePermissions.asFileAttribute(permissions));
        }

        Path file = Files.createTempFile(parent, ".demo-credentials-", ".tmp");
        AclFileAttributeView aclView = Files.getFileAttributeView(file, AclFileAttributeView.class);
        if (aclView != null) {
            AclEntry ownerOnly = AclEntry.newBuilder()
                    .setType(AclEntryType.ALLOW)
                    .setPrincipal(aclView.getOwner())
                    .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                    .build();
            aclView.setAcl(List.of(ownerOnly));
        }
        return file;
    }

    private static void insertCustomers(Connection connection) throws SQLException {
        String sql = "INSERT INTO customers (customer_id, category, first_name, surname, "
                + "id_or_reg_number, tax_id, address, phone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (CustomerSeed customer : CUSTOMERS) {
                statement.setString(1, customer.id());
                statement.setString(2, "Company".equals(customer.category())
                        ? "CompanyCustomer" : "RegularCustomer");
                statement.setString(3, customer.firstName());
                statement.setString(4, customer.surname());
                statement.setString(5, customer.registrationOrId());
                statement.setString(6, customer.taxId());
                statement.setString(7, customer.address());
                statement.setString(8, customer.phone());
                statement.setString(9, customer.email());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertStaff(Connection connection) throws SQLException {
        String sql = "INSERT INTO bank_staff (staff_id, first_name, surname, role, branch) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (StaffSeed staff : STAFF) {
                statement.setString(1, staff.id());
                statement.setString(2, staff.firstName());
                statement.setString(3, staff.surname());
                statement.setString(4, staff.role());
                statement.setString(5, staff.branch());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertAccounts(Connection connection) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, "
                + "branch, status, employer_name, employer_address) VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (AccountSeed account : ACCOUNTS) {
                statement.setString(1, account.number());
                statement.setString(2, account.customerId());
                statement.setString(3, account.type());
                statement.setString(4, account.balance());
                statement.setString(5, account.branch());
                statement.setString(6, account.employerName());
                statement.setString(7, account.employerAddress());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertTransactions(Connection connection) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, "
                + "amount, balance_after, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (TransactionSeed transaction : TRANSACTIONS) {
                statement.setString(1, transaction.id());
                statement.setString(2, transaction.accountNumber());
                statement.setString(3, transaction.type());
                statement.setString(4, transaction.amount());
                statement.setString(5, transaction.balanceAfter());
                statement.setString(6, LocalDateTime.now().minusDays(transaction.daysAgo()).toString());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertUsers(Connection connection, List<Credential> credentials) throws SQLException {
        String sql = "INSERT INTO users (user_id, role, username, password_hash, password_salt) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Credential credential : credentials) {
                String salt = PasswordService.newSalt();
                statement.setString(1, credential.userId());
                statement.setString(2, "Bank Staff".equals(credential.role()) ? "STAFF" : "CUSTOMER");
                statement.setString(3, credential.username());
                statement.setString(4, PasswordService.hash(credential.password(), salt));
                statement.setString(5, salt);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    enum SeedState { READY, COMPLETE, CONFLICT, INSERTED }

    record SeedResult(SeedState state, String message) {}
    private record Preflight(SeedState state) {}
    private record CustomerSeed(String id, String category, String firstName, String surname,
                                String registrationOrId, String taxId, String address,
                                String phone, String email, String username) {
        String displayName() {
            return "Company".equals(category) ? firstName : firstName + " " + surname;
        }
    }
    private record StaffSeed(String id, String firstName, String surname, String role,
                             String branch, String username) {}
    private record AccountSeed(String number, String customerId, String type, String balance,
                              String branch, String employerName, String employerAddress) {}
    private record TransactionSeed(String id, String accountNumber, String type, String amount,
                                   String balanceAfter, int daysAgo) {}
    private record Credential(String userId, String role, String name, String username, String password) {}

    private record Arguments(Path database, Path credentials, boolean dryRun, boolean refreshCredentials) {
        static Arguments parse(String[] args) {
            Path database = null;
            Path credentials = null;
            boolean dryRun = false;
            boolean refreshCredentials = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--db" -> {
                        if (++i >= args.length) throw new IllegalArgumentException("Missing value for --db.");
                        database = Path.of(args[i]);
                    }
                    case "--credentials" -> {
                        if (++i >= args.length) throw new IllegalArgumentException("Missing value for --credentials.");
                        credentials = Path.of(args[i]);
                    }
                    case "--dry-run" -> dryRun = true;
                    case "--refresh-credentials" -> refreshCredentials = true;
                    default -> throw new IllegalArgumentException("Unknown seeder option: " + args[i]);
                }
            }
            if (database == null) {
                throw new IllegalArgumentException("--db is required; the seeder has no default database.");
            }
            if (!dryRun && credentials == null) {
                throw new IllegalArgumentException("--credentials is required unless --dry-run is used.");
            }
            if (dryRun && credentials != null) {
                throw new IllegalArgumentException("--credentials must not be used with --dry-run.");
            }
            if (dryRun && refreshCredentials) {
                throw new IllegalArgumentException("--refresh-credentials cannot be used with --dry-run.");
            }
            return new Arguments(database, credentials, dryRun, refreshCredentials);
        }
    }
}
