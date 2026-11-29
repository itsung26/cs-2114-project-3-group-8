import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * JavaFX controller for the waitlist GUI. Holds the {@link Restaurant} model
 * and {@link GuiView}, and receives {@code @FXML} callbacks from the menu
 * defined in the UI blueprint.
 */
public class GuiController {
    private Restaurant model;
    private GuiView view;
    private Stage window;

    /**
     * Creates a controller wired to the given model and view.
     *
     * @param model the restaurant state this controller operates on
     * @param view the GUI presentation layer
     */
    public GuiController(Restaurant model, GuiView view, Stage window) {
        this.model = model;
        this.view = view;
        this.window = window;
    }

    /**
     * Handles File → New Restaurant from the FXML menu.
     *
     * @param event the menu action event
     */
    @FXML
    private void onNewRestaurantPressed(ActionEvent event) {
        System.out.println(event);
    }

    /**
     * Handles File → Open Restaurant from the FXML menu.
     *
     * @param event the menu action event
     */
    @FXML
    private void onOpenRestaurantPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open File");

        File file = chooser.showOpenDialog(window);

        System.out.println(file);
    }

    /**
     * Handles File → Save from the FXML menu.
     *
     * @param event the menu action event
     */
    @FXML
    private void onSavePressed(ActionEvent event) {
        System.out.println(event);
    }

    /**
     * Handles File → Save As from the FXML menu.
     *
     * @param event the menu action event
     */
    @FXML
    private void onSaveAsPressed(ActionEvent event) {
        System.out.println(event);
    }

    /**
     * Handles File → Quit from the FXML menu.
     * Requests a JavaFX application shutdown via {@link Platform#exit()}.
     *
     * @param event the menu action event
     */
    @FXML
    private void onQuitPressed(ActionEvent event) {
        Platform.exit();
    }
}
