package banking.controller;

import banking.BankStaff;
import banking.Customer;
import banking.dao.CustomerDAO;
import banking.dao.UserDAO;
import banking.dao.AuditDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {
    @FXML private ComboBox<String> roleComboBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("Customer", "Bank Staff");
        roleComboBox.setValue("Customer");
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String role = roleComboBox.getValue();
        String userInput = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (userInput.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both User ID and Password.");
            return;
        }

        try {
            if ("Bank Staff".equals(role)) {
                String staffId = userDAO.findUserId(userInput, "STAFF");
                BankStaff matchedStaff = staffId == null
                        ? null : customerDAO.findStaffByIdOrFirstName(staffId);
                if (matchedStaff != null && userDAO.authenticate(userInput, password, "STAFF")) {
                    BankDataStore.setLoggedInStaff(matchedStaff);
                    auditDAO.log(matchedStaff.getStaffId(), "LOGIN", "Bank staff logged in");
                    switchScene(event, "/banking/view/StaffView.fxml", "Bank Staff Portal");
                } else {
                    messageLabel.setText("Invalid staff username or password.");
                }
            } else {
                String customerId = userDAO.findUserId(userInput, "CUSTOMER");
                Customer matchedCustomer = customerId == null
                        ? null : customerDAO.findByIdOrFirstName(customerId);
                if (matchedCustomer != null && userDAO.authenticate(userInput, password, "CUSTOMER")) {
                    BankDataStore.setLoggedInCustomer(matchedCustomer);
                    auditDAO.log(matchedCustomer.getCustomerId(), "LOGIN", "Customer logged in");
                    switchScene(event, "/banking/view/AccountView.fxml", "Customer Dashboard");
                } else {
                    messageLabel.setText("Invalid customer username or password.");
                }
            }
        } catch (Exception e) {
            messageLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleResetPassword() {
        String username = usernameField.getText().trim();
        String newPassword = passwordField.getText();
        if (username.isEmpty() || newPassword.isEmpty()) {
            messageLabel.setText("Enter your username and a new password.");
            return;
        }
        try {
            if (userDAO.resetPassword(username, newPassword)) {
                auditDAO.log(username, "PASSWORD_RESET", "Password reset successfully");
                messageLabel.setText("Password reset successfully.");
                passwordField.clear();
            } else {
                messageLabel.setText("User was not found.");
            }
        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    private void switchScene(ActionEvent event, String fxmlPath, String title) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }
}
