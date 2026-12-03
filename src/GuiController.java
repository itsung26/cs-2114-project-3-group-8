import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

import javax.naming.OperationNotSupportedException;

/**
 * JavaFX controller for the waitlist GUI. Holds the {@link Restaurant} model
 * and {@link GuiView}, owns the primary {@link Stage} for file dialogs, and
 * registers File-menu / New Restaurant form handlers on the view.
 */
public class GuiController {
    private Restaurant model;
    private GuiView view;
    private Stage window;

    /**
     * Creates a controller wired to the given model, view, and stage, then
     * attaches File-menu and Create Restaurant action handlers.
     *
     * @param model the restaurant state this controller operates on; may be
     *              {@code null} until a restaurant is created or opened
     * @param view the GUI presentation layer
     * @param window the primary stage used as owner for open/save dialogs
     */
    public GuiController(Restaurant model, GuiView view, Stage window) {
        this.view = view;
        this.window = window;
        setModel(model);

        // Subscribe observers to observable events.
        view.setNewRestaurantButtonEventHandler(e -> onNewRestaurantPressed(e));
        view.setOpenRestaurantButtonEventHandler(e -> onOpenRestaurantPressed(e));
        view.setSaveButtonEventHandler(e -> onSavePressed(e));
        view.setSaveAsButtonEventHandler(e -> onSaveAsPressed(e));
        view.setQuitButtonEventHandler(e -> onQuitPressed(e));
        view.setCreateNewRestaurantButtonEventHandler(e -> onCreateNewRestaurantPressed(e));
        view.setAddPartyToWaitlistButtonEventHandler(e -> onAddPartyToWaitlistButtonPressed(e));
        view.setSeatNextPartyButtonEventHandler(e -> onSeatNextPartyButtonPressed(e));
        view.setClearAllTablesButtonEventHandler(e -> onClearAllTablesButtonPressed(e));
        view.setClearWaitlistButtonEventHandler(e -> onClearWaitlistButtonPressed(e));
    }

    /**
     * Returns the restaurant currently managed by this controller.
     *
     * @return the active {@link Restaurant}, or {@code null} if none is loaded
     */
    public Restaurant getModel() {
        return model;
    }

    /**
     * Replaces the active restaurant and refreshes the Restaurant-tab labels
     * from its state. When {@code model} is {@code null}, clears those labels
     * and shows a "No Restaurant Loaded" status.
     *
     * @param model the restaurant to display; {@code null} clears the UI
     */
    public void setModel(Restaurant model) {
        this.model = model;

        if (model == null) {
            rebuildSeatingMap();
            // Clear the gui queue display.
            view.clearWaitlistDisplayVBox();
            // Disable all buttons that run model logic.
            view.setClearAllTablesButtonDisabled(true);
            view.setAddPartyToWaitlistButtonDisabled(true);
            view.setSeatNextPartyButtonDisabled(true);
            view.setClearWaitlistButtonDisabled(true);
            // Update user-facing readouts.
            view.setRestaurantLoadStatusText("No Restaurant Loaded");
            view.setRestaurantNameText(null);
            view.setTableCountText(0);
            view.setCapacityPerTableText(0);
            view.setMaxPartySizeText(0);
            view.setSeatedGuestCountText(0, 0);
            view.setCurrentWaitlistSizeText(0);
        } else {
            rebuildSeatingMap();
            // Clear the gui queue display.
            view.clearWaitlistDisplayVBox();
            // Build the waitlist queue GUI display from the newly set model.
            for (Party party : model.getWaitlistSnapshot()) {
                view.addPartyToWaitlistDisplayVBox(party.getName(), party.getSize());
            }
            // re-enable buttons that run model logic
            view.setAddPartyToWaitlistButtonDisabled(false);
            view.setSeatNextPartyButtonDisabled(false);
            view.setClearAllTablesButtonDisabled(false);
            view.setClearWaitlistButtonDisabled(false);
            // Update user-facing readouts.
            view.setRestaurantLoadStatusText(model.getName());
            view.setRestaurantNameText(model.getName());
            view.setTableCountText(model.getTablesSnapshot().length);
            view.setCapacityPerTableText(model.getTablesSnapshot()[0].getCapacity());
            view.setMaxPartySizeText(model.getTablesSnapshot()[0].getCapacity());
            view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
            view.setCurrentWaitlistSizeText(model.getWaitlistSnapshot().length);
        }
    }

    /**
     * Handles File → New Restaurant. Selects the New Restaurant tab.
     * Distinct from {@link #onCreateNewRestaurantPressed}, which submits the
     * setup form on that tab.
     *
     * @param event the menu action event
     */
    private void onNewRestaurantPressed(ActionEvent event) {
        view.setActiveTab(1);
    }

    /**
     * Handles Create Restaurant on the New Restaurant tab. Validates name,
     * table count, and seats-per-table; on failure sets the setup error label
     * and returns. On success, clears the form, installs a new
     * {@link Restaurant} via {@link #setModel}, and selects the Restaurant tab.
     *
     * @param event the button action event
     */
    private void onCreateNewRestaurantPressed(ActionEvent event) {
        // Save the old restaurant before creating a new one.
        saveIfUserWantsTo();

        String name = view.getNewRestaurantNameText();
        String tableCountText = view.getNewRestaurantTableCountText();
        String tableCapacityText = view.getNewRestaurantTableCapacityText();

        if (name.isBlank()) {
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
        view.setNewRestaurantNameText(null);
        view.setNewRestaurantTableCountText(null);
        view.setNewRestaurantTableCapacityText(null);
        view.setNewRestaurantSetupErrorText(null);

        // Clear the error readout label.
        view.setFileLoadErrorText(null);

        setModel(new Restaurant(name, tableCount, tableCapacity));
        view.setActiveTab(0);
    }

    /**
     * Handles File → Open Restaurant. Shows a {@link FileChooser} for
     * {@code .RESTAURANT} files under {@code savedata/restaurants}. On a
     * successful choice, loads the model with {@link RestaurantParser} and
     * calls {@link #setModel}. Cancel leaves the current model unchanged.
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
            saveIfUserWantsTo();

            Restaurant newModel = null;

            try {
                newModel = RestaurantParser.readModel(file.getAbsolutePath());
                view.setFileLoadErrorText(""); // blank error text on successful load.
            } catch (Exception e) {
                e.printStackTrace();
                view.setFileLoadErrorText("ERROR: Failed to load " + file.toString());
                return;
            }

            setModel(newModel);
        }
    }

    /**
     * Handles File → Save. Writes the current model to the default
     * {@link RestaurantParser} path under {@code savedata/restaurants}. Does
     * nothing when no restaurant is loaded.
     *
     * @param event the menu action event
     */
    private void onSavePressed(ActionEvent event) {
        if (model == null) {
            return;
        }

        try {
            RestaurantParser.writeModel(model);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles File → Save As. Shows a {@link FileChooser} seeded with the
     * restaurant name and writes to the chosen path via
     * {@link RestaurantParser}. Does nothing when no restaurant is loaded or
     * the dialog is cancelled.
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
            try {
                RestaurantParser.writeModel(model, fileToSave.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Handles File → Quit. Requests a JavaFX application shutdown via
     * {@link Platform#exit()}.
     *
     * @param event the menu action event
     */
    private void onQuitPressed(ActionEvent event) {
        saveIfUserWantsTo();
        Platform.exit();
    }

    private void onAddPartyToWaitlistButtonPressed(ActionEvent event) {
        String newPartyName = view.getAddPartyNameFieldText();
        String newPartySizeText = view.getAddPartySizeFieldText();

        if (newPartyName.isBlank()) {
            view.setWaitlistActionErrorText("Enter a valid party name.");
            return;
        }

        int newPartySize;
        try {
            newPartySize = Integer.parseInt(newPartySizeText);
        } catch (NumberFormatException e) {
            view.setWaitlistActionErrorText("Party size must be a whole number.");
            return;
        }

        if (newPartySize < 1) {
            view.setWaitlistActionErrorText("Party size must be at least 1");
            return;
        }

        if (newPartySize > model.getTablesSnapshot()[0].getCapacity()) {
            view.setWaitlistActionErrorText("Party is too large for this restaurant to accommodate.");
            return;
        }

        Party newParty = new Party(newPartyName, newPartySize);
        model.addPartyToWaitlist(newParty);

        view.setAddPartyNameFieldText(null);
        view.setAddPartySizeFieldText(null);
        view.addPartyToWaitlistDisplayVBox(newParty.getName(), newParty.getSize());
        view.setWaitlistActionErrorText(null);
        view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
    }

    private void onSeatNextPartyButtonPressed(ActionEvent event) {
        try {
            model.seatNextParty();
        } catch (OperationNotSupportedException e) {
            view.setWaitlistActionErrorText(e.getMessage());
            return;
        }
        view.removePartyFromWaitlistDisplayVBox();
        view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
        rebuildSeatingMap();
    }

    private void onClearAllTablesButtonPressed(ActionEvent event) {
        boolean userIsSure = view.confirm(
            "Confirmation",
            "Are you sure you want to do this? This will kick all guests out of the restaurant."
        );
        if (userIsSure) {
            model.clearAllTables();
            view.setSeatedGuestCountText(model.getGuestCount(), model.getGuestCapacity());
            rebuildSeatingMap();
        }
    }

    /**
     * Clears the seating map grid and rebuilds it from the current model's
     * tables. When no model is loaded, only clears the grid.
     */
    private void rebuildSeatingMap() {
        view.clearSeatingMapGrid();
        if (model == null) {
            return;
        }
        for (Table table : model.getTablesSnapshot()) {
            String partyName = (table.getSeatedParty() == null ? null : table.getSeatedParty().getName());
            view.addTableToSeatingMapGrid(table.getTableNumber(), partyName);
        }
    }

    private void onClearWaitlistButtonPressed(ActionEvent event) {
        model.ClearWaitlist();
        view.clearWaitlistDisplayVBox();
    }

    
    private void saveIfUserWantsTo() {
        if (model == null) {
            return;
        }

        boolean userWantsToSave = view.confirm("Unsaved Changes", "Save unsaved changes to " + model.getName() + ".RESTAURANT?");
        if (userWantsToSave) {
            try {
                RestaurantParser.writeModel(model);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
