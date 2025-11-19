package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import proxivity.MainApp;
import proxivity.dao.UserDAO;

public class RegisterController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField passwordVisibleField;
    @FXML private TextField confirmPasswordVisibleField;
    @FXML private Label passwordToggle;
    @FXML private Label confirmPasswordToggle;
    @FXML private Label errorLabel;

    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
        }
        // initialize visible fields hidden
        if (passwordVisibleField != null) {
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
        }
        if (confirmPasswordVisibleField != null) {
            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);
        }
        if (passwordToggle != null) passwordToggle.setText("👁");
        if (confirmPasswordToggle != null) confirmPasswordToggle.setText("👁");
    }

    @FXML
    private void handleRegister() {
        System.out.println("=== REGISTER PROCESS START ===");
        
        String username = usernameField.getText();
        String pass;
        String confirm;
        pass = (passwordVisibleField != null && passwordVisibleField.isVisible()) ? passwordVisibleField.getText() : passwordField.getText();
        confirm = (confirmPasswordVisibleField != null && confirmPasswordVisibleField.isVisible()) ? confirmPasswordVisibleField.getText() : confirmPasswordField.getText();

        // Clear previous error
        if (errorLabel != null) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
        }

        // Validation
        if (username.trim().isEmpty()) {
            if (errorLabel != null) {
                errorLabel.setText("Username cannot be empty");
                errorLabel.setVisible(true);
            }
            return;
        }
        
        if (pass.isEmpty()) {
            if (errorLabel != null) {
                errorLabel.setText("Password cannot be empty");
                errorLabel.setVisible(true);
            }
            return;
        }

        if (!pass.equals(confirm)) {
            System.out.println("DEBUG: Password mismatch!");
            if (errorLabel != null) {
                errorLabel.setText("Passwords do not match");
                errorLabel.setVisible(true);
            }
            return;
        }

        boolean ok = UserDAO.register(username, pass);
        
        if (ok) {
            System.out.println("DEBUG: Registration successful for: " + username);
            System.out.println("DEBUG: Redirecting to LoginView...");
            if (errorLabel != null) {
                errorLabel.setText("");
                errorLabel.setVisible(false);
            }
            MainApp.setRoot("LoginView");
        } else {
            System.out.println("DEBUG: Registration failed");
            if (errorLabel != null) {
                errorLabel.setText("Registration failed. Username may already exist.");
                errorLabel.setVisible(true);
            }
        }
        
        System.out.println("=== REGISTER PROCESS END ===");
    }

    @FXML
    private void goToLogin() {
        System.out.println("DEBUG: goToLogin() called");
        MainApp.setRoot("LoginView");
    }

    @FXML
    private void togglePasswordVisibility() {
        // toggle main password
        if (passwordField != null && passwordVisibleField != null && passwordToggle != null) {
            boolean visible = passwordVisibleField.isVisible();
            if (!visible) {
                passwordVisibleField.setText(passwordField.getText());
                passwordVisibleField.setVisible(true);
                passwordVisibleField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                passwordToggle.setText("🙈");
            } else {
                passwordField.setText(passwordVisibleField.getText());
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                passwordVisibleField.setVisible(false);
                passwordVisibleField.setManaged(false);
                passwordToggle.setText("👁");
            }
        }
        // toggle confirm password
        if (confirmPasswordField != null && confirmPasswordVisibleField != null && confirmPasswordToggle != null) {
            boolean visible = confirmPasswordVisibleField.isVisible();
            if (!visible) {
                confirmPasswordVisibleField.setText(confirmPasswordField.getText());
                confirmPasswordVisibleField.setVisible(true);
                confirmPasswordVisibleField.setManaged(true);
                confirmPasswordField.setVisible(false);
                confirmPasswordField.setManaged(false);
                confirmPasswordToggle.setText("🙈");
            } else {
                confirmPasswordField.setText(confirmPasswordVisibleField.getText());
                confirmPasswordField.setVisible(true);
                confirmPasswordField.setManaged(true);
                confirmPasswordVisibleField.setVisible(false);
                confirmPasswordVisibleField.setManaged(false);
                confirmPasswordToggle.setText("👁");
            }
        }
    }
}
