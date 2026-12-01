package banking.dao;

import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class AuditDAOTest extends TemporaryDatabaseTestSupport {
    private final AuditDAO auditDAO = new AuditDAO();

    @Test
    void savesAndRetrievesAnAuditEvent() throws Exception {
        auditDAO.log("USER-AUDIT-SAVE", "LOGIN", "Login succeeded");

        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT user_id, action, details, audit_date FROM audit_logs")) {
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals("USER-AUDIT-SAVE", result.getString("user_id"));
                assertEquals("LOGIN", result.getString("action"));
                assertEquals("Login succeeded", result.getString("details"));
                assertDoesNotThrow(() -> LocalDateTime.parse(result.getString("audit_date")));
                assertFalse(result.next());
            }
        }
    }

    @Test
    void recordsExpectedUserActionAndCurrentDateTime() throws Exception {
        LocalDateTime beforeLogging = LocalDateTime.now();

        auditDAO.log("USER-AUDIT-DATE", "TRANSFER", "Transfer submitted");

        LocalDateTime afterLogging = LocalDateTime.now();
        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT user_id, action, audit_date FROM audit_logs WHERE action = ?")) {
            statement.setString(1, "TRANSFER");
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals("USER-AUDIT-DATE", result.getString("user_id"));
                LocalDateTime recordedAt = LocalDateTime.parse(result.getString("audit_date"));
                assertFalse(recordedAt.isBefore(beforeLogging));
                assertFalse(recordedAt.isAfter(afterLogging));
                assertFalse(result.next());
            }
        }
    }
}
