package banking.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:banking.db";
    private static final String URL_PROPERTY = "banking.database.url";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(System.getProperty(URL_PROPERTY, URL));
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            initializeSchema(conn);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to initialize the banking database.", e);
        }
    }

    public static void initializeSchema(Connection conn) throws Exception {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("Database schema resource /schema.sql was not found.");
            }
            String sql = new BufferedReader(new InputStreamReader(in))
                    .lines().collect(Collectors.joining("\n"));
            try (Statement stmt = conn.createStatement()) {
                for (String statement : sql.split(";")) {
                    if (!statement.trim().isEmpty()) {
                        stmt.execute(statement.trim());
                    }
                }
            }
        }
    }
}
