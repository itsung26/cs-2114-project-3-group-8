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
 * JavaFX application entry point for GUI mode.
 * <p>
 * Acts as the composition root: {@link #start(Stage)} loads the FXML layout,
 * constructs a {@link GuiView} and {@link GuiController} with a {@code null}
 * initial {@link Restaurant}, and leaves restaurant creation or opening to
 * the controller. {@link #stop()} saves the model through
 * {@link RestaurantParser#writeModel(Restaurant)} before shutdown.
 */
public class GuiMain extends Application {
    /** Relative path to the FXML layout resolved from the process working directory. */
    private static final String GUI_BLUEPRINT_PATH = "assets/ui-blueprint/ui-blueprint.fxml";

    /**
     * Controller created in {@link #start(Stage)}; retained so {@link #stop()}
     * can persist its {@link Restaurant} model.
     */
    GuiController controller;

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments forwarded to {@link Application#launch(String...)}
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Loads the FXML layout, shows it via {@link GuiView}, and constructs a
     * {@link GuiController} with no restaurant loaded ({@code null} model).
     * On load failure, prints the stack trace and exits the JavaFX runtime.
     *
     * @param primaryStage the main application window provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        Restaurant initialModel = null;

        Parent loadedRootNode;
        try {
            loadedRootNode = loadGui();
        } catch (IOException e) {
            e.printStackTrace();
            Platform.exit();
            return;
        }

        GuiView view = new GuiView(primaryStage, loadedRootNode);
        controller = new GuiController(initialModel, view, primaryStage);
    }

    /**
     * Persists the controller's current {@link Restaurant} to the default
     * save location when the JavaFX application is shutting down.
     * A {@code null} model is ignored by {@link RestaurantParser#writeModel(Restaurant)}.
     *
     * @throws Exception if shutdown persistence fails
     */
    @Override
    public void stop() throws Exception {
        RestaurantParser.writeModel(controller.getModel());
    }

    /**
     * Loads the scene graph from {@link #GUI_BLUEPRINT_PATH} using
     * {@link FXMLLoader}.
     *
     * @return the loaded FXML root node
     * @throws IOException if the blueprint cannot be resolved or loaded
     */
    private Parent loadGui() throws IOException {
        FXMLLoader guiLoader = new FXMLLoader(getGuiBlueprintUrl());
        return guiLoader.load();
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
