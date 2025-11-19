package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import proxivity.MainApp;
import proxivity.dao.UserDAO;

public class RegisterController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleRegister() {
        System.out.println("=== REGISTER PROCESS START ===");
        
        String username = usernameField.getText();
        String pass = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        // Validation
        if (username.trim().isEmpty()) {
            errorLabel.setText("Username cannot be empty");
            return;
        }
        
        if (pass.isEmpty()) {
            errorLabel.setText("Password cannot be empty");
            return;
        }

        if (!pass.equals(confirm)) {
            System.out.println("DEBUG: Password mismatch!");
            errorLabel.setText("Passwords do not match");
            return;
        }

        boolean ok = UserDAO.register(username, pass);
        
        if (ok) {
            System.out.println("DEBUG: Registration successful for: " + username);
            System.out.println("DEBUG: Redirecting to LoginView...");
            MainApp.setRoot("LoginView");
        } else {
            System.out.println("DEBUG: Registration failed");
            errorLabel.setText("Registration failed. Username may already exist.");
        }
        
        System.out.println("=== REGISTER PROCESS END ===");
    }

    @FXML
    private void goToLogin() {
        System.out.println("DEBUG: goToLogin() called");
        MainApp.setRoot("LoginView");
    }
}
