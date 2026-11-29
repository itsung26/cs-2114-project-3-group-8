import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;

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

        // Subscribe observers to observable events.
        view.addnewRestaurantButtonEventHandler(e -> onNewRestaurantPressed(e));
        view.addopenRestaurantButtonEventHandler(e -> onOpenRestaurantPressed(e));
        view.addsaveButtonEventHandler(e -> onSavePressed(e));
        view.addsaveAsButtonEventHandler(e -> onSaveAsPressed(e));
        view.addquitButtonEventHandler(e -> onQuitPressed(e));
        view.addCreateNewRestaurantButtonEventHandler(e -> onCreateNewRestaurantPressed(e));
    }

    public Restaurant getModel() {
        return model;
    }

    public void setModel(Restaurant model) {
        this.model = model;

        if (model == null) {
            view.setRestaurantLoadStatusText("No Restaurant Loaded");
            view.setRestaurantNameText(null);
            view.setTableCountText(0);
            view.setSeatedGuestCountText(0, 0);
            view.setCurrentWaitlistSizeText(0);
        } else {
            view.setRestaurantLoadStatusText(model.getName());
            view.setRestaurantNameText(model.getName());
            view.setTableCountText(model.getTables().length);
            view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
            view.setCurrentWaitlistSizeText(model.getWaitlistSnapshot().length);
        }
    }

    /**
     * Handles File -> New Restaurant from the FXML menu.
     * Selects the New Restaurant tab.
     * This handler handles when the MenuItem button is clicked, not the
     * button in the "New Restaurant" tab (see {@link #onCreateNewRestaurantPressed}).
     *
     * @param event the menu action event
     */
    private void onNewRestaurantPressed(ActionEvent event) {
        view.setActiveTab(1);
    }

    /**
     * Handles Create Restaurant on the New Restaurant tab.
     * Validates inputs, builds a {@link Restaurant}, then selects the Restaurant tab.
     *
     * @param event the button action event
     */
    private void onCreateNewRestaurantPressed(ActionEvent event) {
        String name = view.getNewRestaurantNameInput();
        String tableCountText = view.getNewRestaurantTableCountInput();
        String tableCapacityText = view.getNewRestaurantTableCapacityInput();

        if (name.isEmpty()) {
            view.setNewRestaurantSetupErrorText("Restaurant name is required.");
            return;
        }

        int tableCount;
        try {
            tableCount = Integer.parseInt(tableCountText);
        } catch (NumberFormatException e) {
            view.setNewRestaurantSetupErrorText("Number of tables must be a whole number.");
            return;
        }
        if (tableCount <= 0) {
            view.setNewRestaurantSetupErrorText("Number of tables must be greater than 0.");
            return;
        }

        int tableCapacity;
        try {
            tableCapacity = Integer.parseInt(tableCapacityText);
        } catch (NumberFormatException e) {
            view.setNewRestaurantSetupErrorText("Seats per table must be a whole number.");
            return;
        }
        if (tableCapacity <= 0) {
            view.setNewRestaurantSetupErrorText("Seats per table must be greater than 0.");
            return;
        }

        // Clear the text fields.
        view.setNewRestaurantNameInput(null);
        view.setNewRestaurantTableCountInput(null);
        view.setNewRestaurantTableCapacityInput(null);
        view.setNewRestaurantSetupErrorText(null);

        setModel(new Restaurant(name, tableCount, tableCapacity));
    }

    /**
     * Handles File -> Open Restaurant from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onOpenRestaurantPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open RESTAURANT file");
        chooser.setInitialDirectory(new File("savedata/restaurants"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Restaurant Models", "*.RESTAURANT"));

        File file = chooser.showOpenDialog(window);

        if (file != null) {
            Restaurant newModel = null;

            try {
                newModel = RestaurantParser.readModel(file.getAbsolutePath());
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return;
            }

            setModel(newModel);
        }
    }

    /**
     * Handles File -> Save from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onSavePressed(ActionEvent event) {
        if (model == null) {
            return;
        }

        RestaurantParser.writeModel(model);
    }

    /**
     * Handles File -> Save As from the FXML menu.
     *
     * @param event the menu action event
     */
    private void onSaveAsPressed(ActionEvent event) {
        if (model == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Save Directory");
        chooser.setInitialDirectory(new File("savedata/restaurants"));
        chooser.setInitialFileName(model.getName() + ".RESTAURANT");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Restaurant Models", "*.RESTAURANT"));

        File fileToSave = chooser.showSaveDialog(window);

        if (fileToSave != null) {
            RestaurantParser.writeModel(model, fileToSave.getAbsolutePath());
        }
    }

    /**
     * Handles File -> Quit from the FXML menu.
     * Requests a JavaFX application shutdown via {@link Platform#exit()}.
     *
     * @param event the menu action event
     */
    private void onQuitPressed(ActionEvent event) {
        Platform.exit();
    }
}
