package banking.dao;

import banking.security.PasswordService;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class UserDAOTest extends TemporaryDatabaseTestSupport {
    private final UserDAO userDAO = new UserDAO();

    @Test
    void savesUserWithHashedPassword() throws Exception {
        userDAO.saveUser("USER-SAVE", "CUSTOMER", "user.save", "safe-pass-1");

        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT password_hash, password_salt FROM users WHERE username = ?")) {
            statement.setString(1, "user.save");
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                String storedHash = result.getString("password_hash");
                String storedSalt = result.getString("password_salt");
                assertNotEquals("safe-pass-1", storedHash);
                assertNotEquals("safe-pass-1", storedSalt);
                assertTrue(PasswordService.matches("safe-pass-1", storedSalt, storedHash));
            }
        }
    }

    @Test
    void retrievesUserIdByUsernameAndRole() throws Exception {
        userDAO.saveUser("USER-LOOKUP", "CUSTOMER", "user.lookup", "lookup-pass");

        assertEquals("USER-LOOKUP", userDAO.findUserId("USER.LOOKUP", "CUSTOMER"));
    }

    @Test
    void rejectsUnknownUsername() throws Exception {
        assertNull(userDAO.findUserId("missing.user", "CUSTOMER"));
        assertFalse(userDAO.authenticate("missing.user", "some-pass", "CUSTOMER"));
    }

    @Test
    void authenticatesWithPasswordServiceAndRejectsWrongPassword() throws Exception {
        userDAO.saveUser("USER-AUTH", "STAFF", "user.auth", "correct-pass");

        assertTrue(userDAO.authenticate("user.auth", "correct-pass", "STAFF"));
        assertFalse(userDAO.authenticate("user.auth", "incorrect-pass", "STAFF"));
    }

    @Test
    void rejectsTooShortPasswordWhenSavingUser() {
        assertThrows(IllegalArgumentException.class,
                () -> userDAO.saveUser("USER-SHORT", "CUSTOMER", "user.short", "abc"));
    }
}
