import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * JavaFX application entry point.
 * Acts as the composition root for GUI mode: it constructs the
 * {@link Restaurant} model, {@link GuiView}, and {@link Controller}, then
 * launches JavaFX and wires the controller into the FXML loader.
 */
public class GuiMain extends Application {
    private static final String GUI_BLUEPRINT_PATH = "assets/ui-blueprint/ui-blueprint.fxml";

    private GuiView view;
    private Restaurant model;
    private GuiController controller;

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments (forwarded to JavaFX)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Creates the model, view, and controller used by the JavaFX application.
     * Runs before {@link #start(Stage)}.
     */
    @Override
    public void init() {
        model = new Restaurant("Test Restaurant", 10);
        view = new GuiView();
        controller = new GuiController(model, view);
    }

    /**
     * Loads the FXML layout, attaches the existing {@link Controller}, and
     * asks the {@link GuiView} to show it on the primary stage.
     * On load failure, prints the stack trace and exits the JavaFX runtime.
     *
     * @param primaryStage the main application window provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        System.out.println("hello world");
        try {
            FXMLLoader guiLoader = new FXMLLoader(getGuiBlueprintUrl());
            guiLoader.setController(controller); // Required for @FXML to work in the controller.
            Parent root = guiLoader.load();
            view.initialize(primaryStage, root);
        } catch (IOException e) {
            e.printStackTrace();
            Platform.exit();
            return;
        }
    }

    /**
     * Called when the JavaFX application is shutting down.
     *
     * @throws Exception if shutdown work fails
     */
    @Override
    public void stop() throws Exception {
        System.out.println("goodbye world");
    }

    /**
     * Resolves {@link #GUI_BLUEPRINT_PATH} relative to the process working
     * directory and returns it as a URL for {@link FXMLLoader}.
     *
     * @return a {@link URL} pointing to the FXML file
     * @throws FileNotFoundException if the file is missing or cannot be
     *                               converted to a URL
     */
    private URL getGuiBlueprintUrl() throws FileNotFoundException {
        File file = new File(GUI_BLUEPRINT_PATH);
        if (!file.isFile()) {
            throw new FileNotFoundException("Failed to fetch ui blueprint file.");
        }

        try {
            // Convert the File object to a URL pointing to a file.
            // A URL must be passed to the fxml loader (the ui loader) for
            // the UI to be loaded from the fxml.
            return file.toURI().toURL();
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("Failed to fetch ui blueprint file.");
        }
    }
}
