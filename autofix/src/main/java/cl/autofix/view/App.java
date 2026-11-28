package cl.autofix.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Punto de entrada JavaFX: carga main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1080, 620);
        scene.getStylesheets().add(
                Objects.requireNonNull(App.class.getResource("styles.css")).toExternalForm());
        stage.setTitle("Taller Mecánico AutoFix");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.show();
    }
}
