package proxivity;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import proxivity.utils.Database;

public class MainApp extends Application {

    private static Scene scene;

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Initialize database
        Database.initialize();

        scene = new Scene(loadFXML("LoginView"), 900, 600);
        primaryStage.setTitle("Proxivity");
        primaryStage.setScene(scene);
        // Start application maximized by default
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void setRoot(String fxml) {
        try {
            scene.setRoot(loadFXML(fxml));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Parent loadFXML(String name) throws Exception {
        return new FXMLLoader(MainApp.class.getResource("/fxml/" + name + ".fxml")).load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
