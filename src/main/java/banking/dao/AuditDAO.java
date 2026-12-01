package banking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.UUID;

public class AuditDAO {
    public void log(String userId, String action, String details) throws Exception {
        String sql = "INSERT INTO audit_logs (audit_id, user_id, action, details, audit_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "AUD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            ps.setString(2, userId);
            ps.setString(3, action);
            ps.setString(4, details);
            ps.setString(5, java.time.LocalDateTime.now().toString());
            ps.executeUpdate();
        }
    }
}
