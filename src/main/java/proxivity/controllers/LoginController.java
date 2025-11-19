package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import proxivity.MainApp;
import proxivity.dao.UserDAO;
import proxivity.models.User;
import proxivity.utils.SessionManager;  // IMPORT INI!

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Label passwordToggle;
    @FXML private Label errorLabel;

    public void initialize() {
        System.out.println("DEBUG: LoginController.initialize() called");
        if (errorLabel != null) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
        }
        // Ensure visible password field is hidden on start
        if (passwordVisibleField != null) {
            passwordVisibleField.setText("");
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
        }
        // Keep fields in sync when typing
        if (passwordField != null && passwordVisibleField != null) {
            passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.equals(passwordVisibleField.getText())) {
                    passwordVisibleField.setText(newVal);
                }
            });
            passwordVisibleField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.equals(passwordField.getText())) {
                    passwordField.setText(newVal);
                }
            });
        }
    }

    @FXML
    private void handleLogin(){
        System.out.println("=== LOGIN PROCESS START ===");
        
        String username = usernameField.getText();
        String password = (passwordVisibleField != null && passwordVisibleField.isVisible()) ? passwordVisibleField.getText() : passwordField.getText();
        
        System.out.println("DEBUG: Attempting login for username: " + username);
        
        User user = UserDAO.login(username, password);
        
        if (user != null){
            System.out.println("DEBUG: Login successful for user ID: " + user.getID());
            
            // PENTING: SET SESSION DULU SEBELUM REDIRECT!
            SessionManager.login(user);
            System.out.println("DEBUG: SessionManager.login() called");
            
            // Verify session is set
            int currentUserId = SessionManager.getCurrentUserId();
            System.out.println("DEBUG: Verify - Current User ID from session: " + currentUserId);
            
            if (currentUserId == user.getID()) {
                System.out.println("DEBUG: Session verified successfully!");
                System.out.println("DEBUG: Redirecting to Dashboard...");
                MainApp.setRoot("Dashboard");
            } else {
                System.out.println("ERROR: Session verification failed!");
                if (errorLabel != null) {
                    errorLabel.setText("Session error. Please try again.");
                    errorLabel.setVisible(true);
                }
            }
        } else {
            System.out.println("DEBUG: Login failed - Invalid credentials");
            if (errorLabel != null) {
                errorLabel.setText("Invalid username or password");
                errorLabel.setVisible(true);
            }
        }
        
        System.out.println("=== LOGIN PROCESS END ===");
    }

    @FXML
    private void togglePasswordVisibility() {
        if (passwordField == null || passwordVisibleField == null || passwordToggle == null) return;
        boolean visible = passwordVisibleField.isVisible();
        if (!visible) {
            // show password
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordToggle.setText("🙈");
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(passwordVisibleField.getText() == null ? 0 : passwordVisibleField.getText().length());
        } else {
            // hide password
            passwordField.setText(passwordVisibleField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            passwordToggle.setText("👁");
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText() == null ? 0 : passwordField.getText().length());
        }
    }

    @FXML
    private void goToRegister(){
        System.out.println("DEBUG: goToRegister() called");
        MainApp.setRoot("RegisterView");
    }
}
