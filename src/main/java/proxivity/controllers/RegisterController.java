package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import proxivity.MainApp;
import proxivity.dao.UserDAO;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    private void handleRegister() {
        String username = usernameField.getText();
        String pass = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!pass.equals(confirm)) {
            System.out.println("Password mismatch!");
            return;
        }

        boolean ok = UserDAO.register(username, pass);

        if (ok) {
            System.out.println("Registration ok");
            MainApp.setRoot("LoginView");
        } else {
            System.out.println("Registration failed");
        }
    }

    @FXML
    private void goToLogin() {
        MainApp.setRoot("LoginView");
    }
}
