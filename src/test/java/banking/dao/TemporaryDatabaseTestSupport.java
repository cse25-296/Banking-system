package banking.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

abstract class TemporaryDatabaseTestSupport {
    private static final String DATABASE_URL_PROPERTY = "banking.database.url";

    @TempDir
    Path temporaryDirectory;

    private String previousDatabaseUrl;

    @BeforeEach
    void initializeTemporaryDatabase() throws Exception {
        previousDatabaseUrl = System.getProperty(DATABASE_URL_PROPERTY);
        Path databasePath = temporaryDirectory.resolve("dao-test.db");
        System.setProperty(DATABASE_URL_PROPERTY, "jdbc:sqlite:" + databasePath);
        try (Connection connection = DriverManager.getConnection(System.getProperty(DATABASE_URL_PROPERTY))) {
            DatabaseConnection.initializeSchema(connection);
        }
    }

    @AfterEach
    void restoreDatabaseUrl() {
        if (previousDatabaseUrl == null) {
            System.clearProperty(DATABASE_URL_PROPERTY);
        } else {
            System.setProperty(DATABASE_URL_PROPERTY, previousDatabaseUrl);
        }
    }

    Connection openDatabase() throws Exception {
        return DatabaseConnection.getConnection();
    }
}
