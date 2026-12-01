package banking.dao;

import banking.security.PasswordService;
import java.sql.*;

public class UserDAO {
    public void saveUser(String userId, String role, String username, String password) throws Exception {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        String salt = PasswordService.newSalt();
        String hash = PasswordService.hash(password, salt);
        String sql = "INSERT INTO users (user_id, role, username, password_hash, password_salt) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, role);
            ps.setString(3, username);
            ps.setString(4, hash);
            ps.setString(5, salt);
            ps.executeUpdate();
        }
    }

    public String findUserId(String username, String role) throws Exception {
        String sql = "SELECT user_id FROM users WHERE LOWER(username) = LOWER(?) AND role = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("user_id") : null;
            }
        }
    }

    public boolean authenticate(String username, String password, String role) throws Exception {
        String sql = "SELECT password_hash, password_salt FROM users WHERE LOWER(username) = LOWER(?) AND role = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && PasswordService.matches(
                        password,
                        rs.getString("password_salt"),
                        rs.getString("password_hash"));
            }
        }
    }

    public boolean resetPassword(String username, String newPassword) throws Exception {
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        String salt = PasswordService.newSalt();
        String hash = PasswordService.hash(newPassword, salt);
        String sql = "UPDATE users SET password_hash = ?, password_salt = ? WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setString(3, username);
            return ps.executeUpdate() == 1;
        }
    }
}
