package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import proxivity.MainApp;
import proxivity.dao.UserDAO;
import proxivity.models.User;
import proxivity.utils.SessionManager;  // IMPORT INI!

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    public void initialize() {
        System.out.println("DEBUG: LoginController.initialize() called");
    }

    @FXML
    private void handleLogin(){
        System.out.println("=== LOGIN PROCESS START ===");
        
        String username = usernameField.getText();
        String password = passwordField.getText();
        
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
                errorLabel.setText("Session error. Please try again.");
            }
        } else {
            System.out.println("DEBUG: Login failed - Invalid credentials");
            errorLabel.setText("Invalid username or password");
        }
        
        System.out.println("=== LOGIN PROCESS END ===");
    }

    @FXML
    private void goToRegister(){
        System.out.println("DEBUG: goToRegister() called");
        MainApp.setRoot("RegisterView");
    }
}
