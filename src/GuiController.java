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
        this.view = view;
        this.window = window;
        setModel(model);

        view.addnewRestaurantButtonEventHandler(e -> onNewRestaurantPressed(e));
        view.addopenRestaurantButtonEventHandler(e -> onOpenRestaurantPressed(e));
        view.addsaveButtonEventHandler(e -> onSavePressed(e));
        view.addsaveAsButtonEventHandler(e -> onSaveAsPressed(e));
        view.addquitButtonEventHandler(e -> onQuitPressed(e));
    }

    public Restaurant getModel() {
        return model;
    }

    public void setModel(Restaurant model) {
        this.model = model;

        if (model == null) {
            view.setRestaurantNameText(null);
            view.setTableCountText(0);
            view.setSeatedGuestCountText(0, 0);
            view.setCurrentWaitlistSizeText(0);
        } else {
            view.setRestaurantNameText(model.getName());
            view.setTableCountText(model.getTables().length);
            view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
            view.setCurrentWaitlistSizeText(model.getWaitlistSnapshot().length);
        }
    }

    /**
     * Handles File → New Restaurant from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onNewRestaurantPressed(ActionEvent event) {
        setModel(null);
    }

    /**
     * Handles File → Open Restaurant from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onOpenRestaurantPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open RESTAURANT file");
        chooser.setInitialDirectory(new File("savedata/restaurants"));

        File file = chooser.showOpenDialog(window);

        if (file != null) {
            throw new UnsupportedOperationException("Not implemented");
        }
    }

    /**
     * Handles File → Save from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onSavePressed(ActionEvent event) {
        System.out.println(event);
    }

    /**
     * Handles File → Save As from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onSaveAsPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Save Directory");
        chooser.setInitialDirectory(new File("savedata/restaurants"));
        chooser.setInitialFileName(model.getName() + ".RESTAURANT");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Restaurant Models", "*.RESTAURANT"));

        File fileToSave = chooser.showSaveDialog(window);

        if (fileToSave != null) {
            throw new UnsupportedOperationException("Not implemented");
        }
    }

    /**
     * Handles File → Quit from the FXML menu.
     * Requests a JavaFX application shutdown via {@link Platform#exit()}.
     *
     * @param event the menu action event
     */
    private void onQuitPressed(ActionEvent event) {
        Platform.exit();
    }
}
