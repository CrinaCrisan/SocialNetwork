import javafx.application.Application;

/**
 * Launcher of the application. It is separate from {@link StartApplication}
 * so the program can run from the IDE without extra JavaFX setup.
 */
public class Main {
    /**
     * Starts the JavaFX application.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Application.launch(StartApplication.class, args);
    }
}