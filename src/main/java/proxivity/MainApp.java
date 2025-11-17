package proxivity;

import java.sql.Connection;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import proxivity.utils.Database;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));
        Scene scene = new Scene(loader.load());

        primaryStage.setTitle("Proxivity Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        try (Connection conn = Database.getConnection()) {
            System.out.println("DB OK: " + conn);
        } catch (Exception e) { e.printStackTrace(); }
        launch(args);
    }
}
