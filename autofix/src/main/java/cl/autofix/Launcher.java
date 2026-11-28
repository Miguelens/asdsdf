package cl.autofix;

import cl.autofix.view.App;
import javafx.application.Application;

/**
 * Clase main "normal" (no extiende Application) para poder ejecutar
 * desde IntelliJ sin module-info y con el driver JDBC en el classpath.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
