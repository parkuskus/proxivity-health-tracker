package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField ;
import javafx.scene.control.TextField ;
import proxivity.MainApp;
import proxivity.dao.UserDAO;
import proxivity.models.User;

public class LoginController {
    @FXML private TextField usernameField ;
    @FXML private PasswordField passwordField ;
    @FXML private Label errorLabel ;

    @FXML
    private void handleLogin(){
        String username = usernameField.getText() ;
        String password = passwordField.getText() ;

        User user = UserDAO.login(username, password) ;

        if (user != null){
            MainApp.setRoot("MainView") ;
        } else {
            errorLabel.setText("Invalid username or password") ;
        }
    }

    @FXML
    private void goToRegister(){
        MainApp.setRoot("RegisterView");
    }
}
