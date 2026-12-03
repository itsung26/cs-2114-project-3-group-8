import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Presentation layer for the JavaFX GUI. Shows the FXML scene on the primary
 * stage, updates restaurant-detail labels, seating-map and waitlist displays,
 * switches among Restaurant, New Restaurant, and Waitlist tabs, and registers
 * File-menu / form action handlers for {@link GuiController}.
 */
public class GuiView {
    /**
     * Cached FXML controls. Field names match the corresponding {@code fx:id}
     * values in the UI blueprint.
     */
    private final Node rootNode;
    private final Label restaurantNameLabel;
    private final Label tableCountLabel;
    private final Label capacityPerTableLabel;
    private final Label seatedGuestCountLabel;
    private final Label currentWaitlistSizeLabel;
    private final Label restaurantLoadStatusLabel;
    private final Label fileLoadErrorLabel;
    private final MenuItem newRestaurantButton;
    private final MenuItem openRestaurantButton;
    private final MenuItem saveButton;
    private final MenuItem saveAsButton;
    private final MenuItem quitButton;
    private final Button clearAllTablesButton;
    private final TabPane mainTabPane;
    private final Tab restaurantTab; // Unused as of now.
    private final Tab newRestaurantTab;
    private final Tab waitlistTab;
    private final TextField newRestaurantNameField;
    private final TextField newRestaurantTableCountField;
    private final TextField newRestaurantTableCapacityField;
    private final Label newRestaurantSetupErrorLabel;
    private final Button createNewRestaurantButton;
    private final VBox waitlistDisplayVBox;
    private final TextField addPartyNameField;
    private final TextField addPartySizeField;
    private final Label waitTimeLabel;
    private final Button addPartyToWaitlistButton;
    private final Button seatNextPartyButton;
    private final Button clearWaitlistButton;
    private final Label waitlistActionErrorLabel;
    private final Label maxPartySizeLabel;
    private final FlowPane seatingMapGrid;

    /**
     * Attaches {@code root} to {@code stage}, shows the window, and caches
     * labels, tabs, seating-map / waitlist / setup-form controls, and
     * File-menu items looked up by {@code fx:id}.
     *
     * @param stage the primary JavaFX stage; must not be {@code null}
     * @param root the scene graph root loaded from FXML; must not be
     *             {@code null}
     * @throws IllegalArgumentException if {@code stage} or {@code root} is
     *                                  {@code null}
     */
    public GuiView(Stage stage, Parent root) {
        if (stage == null || root == null) {
            throw new IllegalArgumentException("Stage and root must not be null.");
        }

        // First initialize the window itself.
        Scene scene = new Scene(root);
        stage.setTitle("waitlist");
        stage.setScene(scene);
        stage.show();

        // Then initialize the reference to the root node (root of the GUI tree).
        rootNode = (Node)root;

        // Finally, initialize all references to lower GUI elements by searching the tree for them.
        // Initialize labels.
        restaurantNameLabel = (Label)findNodeById(rootNode, "restaurantNameLabel");
        tableCountLabel = (Label)findNodeById(rootNode, "tableCountLabel");
        capacityPerTableLabel = (Label)findNodeById(rootNode, "capacityPerTableLabel");
        seatedGuestCountLabel = (Label)findNodeById(rootNode, "seatedGuestCountLabel");
        currentWaitlistSizeLabel = (Label)findNodeById(rootNode, "currentWaitlistSizeLabel");
        restaurantLoadStatusLabel = (Label)findNodeById(rootNode, "restaurantLoadStatusLabel");
        fileLoadErrorLabel = (Label)findNodeById(rootNode, "fileLoadErrorLabel");

        // Initialize MenuItem buttons.
        newRestaurantButton = findMenuItemById("newRestaurantButton");
        openRestaurantButton = findMenuItemById("openRestaurantButton");
        saveButton = findMenuItemById("saveButton");
        saveAsButton = findMenuItemById("saveAsButton");
        quitButton = findMenuItemById("quitButton");

        // Initialize the tab pane and its tabs.
        mainTabPane = (TabPane)findNodeById(rootNode, "mainTabPane");
        restaurantTab = findTabById("restaurantTab");
        newRestaurantTab = findTabById("newRestaurantTab");
        waitlistTab = findTabById("waitlistTab");

        Node restaurantTabRoot = restaurantTab.getContent();
        clearAllTablesButton = (Button)findNodeById(restaurantTabRoot, "clearAllTablesButton");
        seatingMapGrid = (FlowPane)findNodeById(restaurantTabRoot, "seatingMapGrid");

        // Inactive tab content may not be reachable via root lookup, so search
        // within the New Restaurant tab's own content node.
        Node newRestaurantTabRoot = newRestaurantTab.getContent();
        newRestaurantNameField = (TextField)findNodeById(newRestaurantTabRoot, "newRestaurantNameField");
        newRestaurantTableCountField = (TextField)findNodeById(newRestaurantTabRoot, "newRestaurantTableCountField");
        newRestaurantTableCapacityField = (TextField)findNodeById(newRestaurantTabRoot, "newRestaurantTableCapacityField");
        newRestaurantSetupErrorLabel = (Label)findNodeById(newRestaurantTabRoot, "newRestaurantSetupErrorLabel");
        createNewRestaurantButton = (Button)findNodeById(newRestaurantTabRoot, "createNewRestaurantButton");

        Node waitlistTabRoot = waitlistTab.getContent();
        waitlistDisplayVBox = (VBox)findNodeById(waitlistTabRoot, "waitlistDisplayVBox");
        addPartyNameField = (TextField)findNodeById(waitlistTabRoot, "addPartyNameField");
        addPartySizeField = (TextField)findNodeById(waitlistTabRoot, "addPartySizeField");
        addPartyToWaitlistButton = (Button)findNodeById(waitlistTabRoot, "addPartyToWaitlistButton");
        seatNextPartyButton = (Button)findNodeById(waitlistTabRoot, "seatNextPartyButton");
        waitlistActionErrorLabel = (Label)findNodeById(waitlistTabRoot, "waitlistActionErrorLabel");
        clearWaitlistButton = (Button)findNodeById(waitlistTabRoot, "clearWaitlistButton");
        waitTimeLabel = (Label)findNodeById(waitlistTabRoot, "waitTimeLabel");
        maxPartySizeLabel = (Label)findNodeById(waitlistTabRoot, "maxPartySizeLabel");
    }

    //#region UI Updaters
    // ===========================================================================================
    /**
     * Inserts a table tile into the seating-map grid at {@code insertionIndex}.
     * Occupied tables (non-empty {@code partyName}) use a warm fill and show
     * the party name under the table number; empty tables use a green fill.
     *
     * @param tableNumber the table number shown as {@code T<n>}
     * @param partyName the seated party name, or empty/{@code null} for a free
     *                  table; {@code null} is treated as empty
     * @param insertionIndex zero-based index among current seating-map children
     *                       at which to insert; may equal the child count to
     *                       append
     * @throws IndexOutOfBoundsException if {@code insertionIndex} is negative
     *                                   or greater than the current child count
     */
    public void addTableToSeatingMapGrid(int tableNumber, String partyName, int insertionIndex) {
        partyName = (partyName == null ? "" : partyName);

        int childCount = seatingMapGrid.getChildren().size();
        if (insertionIndex < 0 || insertionIndex > childCount) {
            throw new IndexOutOfBoundsException(insertionIndex);
        }

        boolean occupied = !partyName.isEmpty();
        Color fill;
        Color stroke;
        if (occupied) {
            fill = new Color(232.0 / 255.0, 201.0 / 255.0, 196.0 / 255.0, 1.0);
            stroke = new Color(138.0 / 255.0, 79.0 / 255.0, 70.0 / 255.0, 1.0);
        }
        else {
            fill = new Color(220.0 / 255.0, 232.0 / 255.0, 212.0 / 255.0, 1.0);
            stroke = new Color(95.0 / 255.0, 122.0 / 255.0, 87.0 / 255.0, 1.0);
        }

        StackPane tablePane = new StackPane();
        tablePane.setPrefHeight(72.0);
        tablePane.setPrefWidth(72.0);

        Rectangle background = new Rectangle(72.0, 72.0);
        background.setArcHeight(12.0);
        background.setArcWidth(12.0);
        background.setFill(fill);
        background.setStroke(stroke);
        background.setStrokeWidth(1.5);

        VBox labels = new VBox(2.0);
        labels.setAlignment(Pos.CENTER);
        labels.setMouseTransparent(true);

        Label tableNumberLabel = new Label("T" + tableNumber);
        tableNumberLabel.setFont(Font.font("System", FontWeight.BOLD, 14.0));
        labels.getChildren().add(tableNumberLabel);

        if (occupied) {
            Label partyNameLabel = new Label(partyName);
            partyNameLabel.setFont(Font.font(10.0));
            labels.getChildren().add(partyNameLabel);
        }

        tablePane.getChildren().addAll(background, labels);
        seatingMapGrid.getChildren().add(insertionIndex, tablePane);
    }

    /**
     * Appends a table tile to the end of the seating-map grid.
     *
     * @param tableNumber the table number shown as {@code T<n>}
     * @param partyName the seated party name, or empty/{@code null} for a free
     *                  table; {@code null} is treated as empty
     * @see #addTableToSeatingMapGrid(int, String, int)
     */
    public void addTableToSeatingMapGrid(int tableNumber, String partyName) {
        addTableToSeatingMapGrid(tableNumber, partyName, seatingMapGrid.getChildren().size());
    }

    /**
     * Removes the seating-map tile at the given child index.
     *
     * @param at zero-based index of the tile to remove
     * @throws IndexOutOfBoundsException if {@code at} is negative or not less
     *                                   than the current child count
     */
    public void removeTableFromSeatingMapGrid(int at) {
        if (at < 0 || at >= seatingMapGrid.getChildren().size()) {
            throw new IndexOutOfBoundsException(at);
        }

        seatingMapGrid.getChildren().remove(at);
    }

    /**
     * Removes every tile from the seating-map grid.
     */
    public void clearSeatingMapGrid() {
        seatingMapGrid.getChildren().clear();
    }

    /**
     * Enables or disables the Clear Waitlist button.
     *
     * @param disabled {@code true} to disable the button; {@code false} to
     *                 enable it
     */
    public void setClearWaitlistButtonDisabled(boolean disabled) {
        clearWaitlistButton.setDisable(disabled);
    }

    /**
     * Enables or disables the Add Party to Waitlist button.
     *
     * @param disabled {@code true} to disable the button; {@code false} to
     *                 enable it
     */
    public void setAddPartyToWaitlistButtonDisabled(boolean disabled) {
        addPartyToWaitlistButton.setDisable(disabled);
    }

    /**
     * Enables or disables the Seat Next Party button.
     *
     * @param disabled {@code true} to disable the button; {@code false} to
     *                 enable it
     */
    public void setSeatNextPartyButtonDisabled(boolean disabled) {
        seatNextPartyButton.setDisable(disabled);
    }

    /**
     * Enables or disables the Clear All Tables button.
     *
     * @param disabled {@code true} to disable the button; {@code false} to
     *                 enable it
     */
    public void setClearAllTablesButtonDisabled(boolean disabled) {
        clearAllTablesButton.setDisable(disabled);
    }

    /**
     * Inserts a waitlist row showing {@code partyName} and {@code partySize}
     * at {@code insertionIndex}, then renumbers subsequent rows so displayed
     * positions stay contiguous from {@code 1}.
     *
     * @param partyName the party name to show; {@code null} is treated as empty
     * @param partySize the party size shown as {@code "N person"} or
     *                  {@code "N people"}
     * @param insertionIndex zero-based index among current waitlist children
     *                       at which to insert; may equal the child count to
     *                       append
     * @throws IndexOutOfBoundsException if {@code insertionIndex} is negative
     *                                   or greater than the current child count
     */
    public void addPartyToWaitlistDisplayVBox(String partyName, int partySize, int insertionIndex) {
        partyName = (partyName == null ? "" : partyName);

        int childCount = waitlistDisplayVBox.getChildren().size();
        if (insertionIndex < 0 || insertionIndex > childCount) {
            throw new IndexOutOfBoundsException(insertionIndex);
        }

        Font bold14 = Font.font("System", FontWeight.BOLD, 14.0);

        HBox newPartyDisplayHBox = new HBox();
        newPartyDisplayHBox.setAlignment(Pos.CENTER_LEFT);
        newPartyDisplayHBox.setSpacing(10.0);

        Label indexLabel = new Label((insertionIndex + 1) + ".");
        indexLabel.setMinWidth(28.0);
        indexLabel.setFont(bold14);

        Label nameLabel = new Label(partyName);
        nameLabel.setFont(bold14);

        Region blankSpaceDivider = new Region();
        HBox.setHgrow(blankSpaceDivider, Priority.ALWAYS);

        String sizeText = partySize + (partySize == 1 ? " person" : " people");
        Label sizeLabel = new Label(sizeText);

        newPartyDisplayHBox.getChildren().addAll(indexLabel, nameLabel, blankSpaceDivider, sizeLabel);

        waitlistDisplayVBox.getChildren().add(insertionIndex, newPartyDisplayHBox);

        // Renumber every row from the insertion point onward.
        for (int i = insertionIndex + 1; i < waitlistDisplayVBox.getChildren().size(); i++) {
            HBox row = (HBox)waitlistDisplayVBox.getChildren().get(i);
            Label rowIndexLabel = (Label)row.getChildren().get(0);
            rowIndexLabel.setText((i + 1) + ".");
        }
    }

    /**
     * Appends a waitlist row to the end of the waitlist display.
     *
     * @param partyName the party name to show; {@code null} is treated as empty
     * @param partySize the party size shown as {@code "N person"} or
     *                  {@code "N people"}
     * @see #addPartyToWaitlistDisplayVBox(String, int, int)
     */
    public void addPartyToWaitlistDisplayVBox(String partyName, int partySize) {
        addPartyToWaitlistDisplayVBox(partyName, partySize, waitlistDisplayVBox.getChildren().size());
    }

    /**
     * Removes the waitlist row at {@code childIndex}, then renumbers subsequent
     * rows so displayed positions stay contiguous from {@code 1}.
     *
     * @param childIndex zero-based index of the row to remove
     * @throws IndexOutOfBoundsException if {@code childIndex} is negative or
     *                                   not less than the current child count
     */
    public void removePartyFromWaitlistDisplayVBox(int childIndex) {
        if (childIndex < 0 || childIndex >= waitlistDisplayVBox.getChildrenUnmodifiable().size()) {
            throw new IndexOutOfBoundsException(childIndex);
        }

        waitlistDisplayVBox.getChildren().remove(childIndex);

        // Renumber every row from the removal point onward.
        for (int i = childIndex; i < waitlistDisplayVBox.getChildren().size(); i++) {
            HBox row = (HBox)waitlistDisplayVBox.getChildren().get(i);
            Label rowIndexLabel = (Label)row.getChildren().get(0);
            rowIndexLabel.setText((i + 1) + ".");
        }
    }

    /**
     * Removes the front waitlist row (index {@code 0}) if any rows exist.
     * Does nothing when the waitlist display is empty.
     *
     * @see #removePartyFromWaitlistDisplayVBox(int)
     */
    public void removePartyFromWaitlistDisplayVBox() {
        if (waitlistDisplayVBox.getChildrenUnmodifiable().isEmpty()) {
            return;
        }

        removePartyFromWaitlistDisplayVBox(0);
    }

    /**
     * Removes every row from the waitlist display.
     */
    public void clearWaitlistDisplayVBox() {
        waitlistDisplayVBox.getChildren().clear();
    }

    /**
     * Sets the party-size field on the waitlist form.
     *
     * @param text the value to display; {@code null} is treated as an empty
     *             string
     */
    public void setAddPartySizeFieldText(String text) {
        text = (text == null ? "" : text);

        addPartySizeField.setText(text);
    }

    /**
     * Sets the party-name field on the waitlist form.
     *
     * @param text the value to display; {@code null} is treated as an empty
     *             string
     */
    public void setAddPartyNameFieldText(String text) {
        text = (text == null ? "" : text);

        addPartyNameField.setText(text);
    }

    /**
     * Sets the waitlist action-error label text.
     *
     * @param text the error to show; {@code null} or empty clears it
     */
    public void setWaitlistActionErrorText(String text) {
        text = (text == null ? "" : text);

        waitlistActionErrorLabel.setText(text);
    }

    /**
     * Sets the file-load error label text (shown after Open Restaurant fails).
     *
     * @param text the error to show; {@code null} or empty clears it
     */
    public void setFileLoadErrorText(String text) {
        text = (text == null ? "" : text);

        fileLoadErrorLabel.setText(text);
    }

    /**
     * Sets the restaurant load-status label (for example the restaurant name
     * or {@code "No Restaurant Loaded"}).
     *
     * @param text the status message to display; {@code null} is treated as
     *               an empty string
     */
    public void setRestaurantLoadStatusText(String text) {
        text = (text == null ? "" : text);

        restaurantLoadStatusLabel.setText(text);
    }

    /**
     * Sets the text of the restaurant name label.
     *
     * @param text the name to display; {@code null} is treated as an empty
     *             string
     */
    public void setRestaurantNameText(String text) {
        // text becomes "" if null.
        text = (text == null ? "" : text);
        
        restaurantNameLabel.setText(text);
    }

    /**
     * Sets the table count label to {@code "<n> Tables"}, where {@code n} is
     * the decimal form of {@code tableCount}.
     *
     * @param tableCount the number of tables to display
     */
    public void setTableCountText(int tableCount) {
        String numberString = String.valueOf(tableCount);
        String textToDisplay = numberString + " Tables";

        tableCountLabel.setText(textToDisplay);
    }

    /**
     * Sets the capacity-per-table label to the decimal form of {@code capacity}.
     *
     * @param capacity the seats per table to display
     */
    public void setCapacityPerTableText(int capacity) {
        capacityPerTableLabel.setText(String.valueOf(capacity));
    }

    /**
     * Sets the wait-time label to the decimal form of {@code waitTimeMinutes},
     * or {@code "-"} when {@code waitTimeMinutes} is {@code -1}.
     *
     * @param waitTimeMinutes the estimated wait time in minutes, or
     *                        {@code -1} when no estimate is available
     */
    public void setWaitTimeText(int waitTimeMinutes) {
        if (waitTimeMinutes == -1) {
            waitTimeLabel.setText("-");
        } else {
            waitTimeLabel.setText(String.valueOf(waitTimeMinutes));
        }
    }

    /**
     * Sets the max-party-size label to the decimal form of {@code maxPartySize}.
     *
     * @param maxPartySize the largest party size this restaurant can seat
     */
    public void setMaxPartySizeText(int maxPartySize) {
        maxPartySizeLabel.setText(String.valueOf(maxPartySize));
    }

    /**
     * Sets the seated-guest label to
     * {@code "<currentGuests>/<maximumGuests> Guests"}.
     *
     * @param currentGuests the number of guests currently seated
     * @param maximumGuests the restaurant's total seating capacity
     */
    public void setSeatedGuestCountText(int currentGuests, int maximumGuests) {
        String textToDisplay = String.valueOf(currentGuests) + "/" + String.valueOf(maximumGuests) + " Guests";
        seatedGuestCountLabel.setText(textToDisplay);
    }

    /**
     * Sets the waitlist-size label to {@code "<partiesWaiting> Parties"}.
     *
     * @param partiesWaiting the number of parties currently on the waitlist
     */
    public void setCurrentWaitlistSizeText(int partiesWaiting) {
        String textToDisplay = String.valueOf(partiesWaiting);
        textToDisplay += " Parties";
        currentWaitlistSizeLabel.setText(textToDisplay);
    }

    /**
     * Sets the restaurant name field on the New Restaurant form.
     *
     * @param name the name to display; {@code null} is treated as an empty string
     */
    public void setNewRestaurantNameText(String name) {
        name = (name == null ? "" : name);
        newRestaurantNameField.setText(name);
    }

    /**
     * Sets the number-of-tables field on the New Restaurant form.
     *
     * @param tableCount the value to display; {@code null} is treated as an empty string
     */
    public void setNewRestaurantTableCountText(String tableCount) {
        tableCount = (tableCount == null ? "" : tableCount);
        newRestaurantTableCountField.setText(tableCount);
    }

    /**
     * Sets the seats-per-table field on the New Restaurant form.
     *
     * @param tableCapacity the value to display; {@code null} is treated as an empty string
     */
    public void setNewRestaurantTableCapacityText(String tableCapacity) {
        tableCapacity = (tableCapacity == null ? "" : tableCapacity);
        newRestaurantTableCapacityField.setText(tableCapacity);
    }

    /**
     * Sets the setup-form error label text.
     *
     * @param message the error to show; {@code null} or empty clears it
     */
    public void setNewRestaurantSetupErrorText(String message) {
        message = (message == null ? "" : message);
        newRestaurantSetupErrorLabel.setText(message);
    }
    //#endregion
    // ===========================================================================================

    //#region UI Getters
    // ===========================================================================================
    /**
     * Returns the raw party-size text from the waitlist form.
     *
     * @return the trimmed party-size field text; never {@code null}
     */
    public String getAddPartySizeFieldText() {
        String text = addPartySizeField.getText();
        return text == null ? "" : text.trim();
    }

    /**
     * Returns the party name typed into the waitlist form.
     *
     * @return the trimmed party-name field text; never {@code null}
     */
    public String getAddPartyNameFieldText() {
        String text = addPartyNameField.getText();
        return text == null ? "" : text.trim();
    }

    /**
     * Returns the restaurant name typed into the setup form.
     *
     * @return the trimmed name field text; never {@code null}
     */
    public String getNewRestaurantNameText() {
        String text = newRestaurantNameField.getText();
        return text == null ? "" : text.trim();
    }

    /**
     * Returns the raw table-count text from the setup form.
     *
     * @return the trimmed table-count field text; never {@code null}
     */
    public String getNewRestaurantTableCountText() {
        String text = newRestaurantTableCountField.getText();
        return text == null ? "" : text.trim();
    }

    /**
     * Returns the raw seats-per-table text from the setup form.
     *
     * @return the trimmed capacity field text; never {@code null}
     */
    public String getNewRestaurantTableCapacityText() {
        String text = newRestaurantTableCapacityField.getText();
        return text == null ? "" : text.trim();
    }
    //#endregion
    // ===========================================================================================

    //#region Tab Navigation
    // ===========================================================================================
    /**
     * Selects the tab at {@code tabIndex} in the main tab pane. Index
     * {@code 0} is Restaurant, {@code 1} is New Restaurant, and {@code 2} is
     * Waitlist.
     *
     * @param tabIndex zero-based index of the tab to select
     * @throws IndexOutOfBoundsException if {@code tabIndex} is negative or
     *                                   not less than the number of tabs
     */
    public void setActiveTab(int tabIndex) {
        if (tabIndex < 0 || tabIndex >= mainTabPane.getTabs().size()) {
            throw new IndexOutOfBoundsException(tabIndex);
        }

        mainTabPane.getSelectionModel().select(tabIndex);
    }
    //#endregion
    // ===========================================================================================

    //#region Dialogs
    // ===========================================================================================
    /**
     * Shows a blocking yes/no confirmation dialog owned by this view's window.
     *
     * @param title the dialog window title; {@code null} is treated as empty
     * @param message the prompt shown to the user; {@code null} is treated as
     *                empty
     * @return {@code true} if the user chose OK/Yes; {@code false} otherwise
     */
    public boolean confirm(String title, String message) {
        title = (title == null ? "" : title);
        message = (message == null ? "" : message);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Scene scene = rootNode.getScene();
        if (scene != null) {
            Window owner = scene.getWindow();
            if (owner != null) {
                alert.initOwner(owner);
            }
        }

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    //#endregion
    // ===========================================================================================

    //#region Event Handler Setters
    // ===========================================================================================
    /**
     * Sets the action handler for Clear Waitlist, replacing any previous
     * handler.
     *
     * @param eventHandler the handler to invoke when the button is pressed
     */
    public void setClearWaitlistButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        clearWaitlistButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for Seat Next Party, replacing any previous
     * handler.
     *
     * @param eventHandler the handler to invoke when the button is pressed
     */
    public void setSeatNextPartyButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        seatNextPartyButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for Add Party to Waitlist, replacing any
     * previous handler.
     *
     * @param eventHandler the handler to invoke when the button is pressed
     */
    public void setAddPartyToWaitlistButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        addPartyToWaitlistButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for Clear All Tables, replacing any previous
     * handler.
     *
     * @param eventHandler the handler to invoke when the button is pressed
     */
    public void setClearAllTablesButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        clearAllTablesButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for File → New Restaurant, replacing any
     * previous handler.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void setNewRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        newRestaurantButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for File → Open Restaurant, replacing any
     * previous handler.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void setOpenRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        openRestaurantButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for File → Save, replacing any previous handler.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void setSaveButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for File → Save As, replacing any previous
     * handler.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void setSaveAsButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveAsButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for File → Quit, replacing any previous handler.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void setQuitButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        quitButton.setOnAction(eventHandler);
    }

    /**
     * Sets the action handler for Create Restaurant on the setup form,
     * replacing any previous handler.
     *
     * @param eventHandler the handler to invoke when the button is pressed
     */
    public void setCreateNewRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        createNewRestaurantButton.setOnAction(eventHandler);
    }
    //#endregion
    // ===========================================================================================

    //#region Tree Searchers
    // ===========================================================================================
    /**
     * Looks up a descendant of {@code start} by its {@code fx:id}.
     *
     * @param start the node to begin the search from; {@code null} returns
     *              {@code null} without searching
     * @param id the node's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link Node}, or {@code null} if none is found
     */
    private Node findNodeById(Node start, String id) {
        if (start == null || id == null || id == "") {
            return null;
        }

        return start.lookup("#" + id);
    }

    /**
     * Looks up a {@link Tab} under {@link #mainTabPane} by {@code fx:id}.
     * Tabs are not scene-graph nodes, so {@link #findNodeById(Node, String)}
     * cannot find them.
     *
     * @param id the tab's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link Tab}, or {@code null} if none is found
     */
    private Tab findTabById(String id) {
        if (id == null || id == "" || mainTabPane == null) {
            return null;
        }

        for (Tab tab : mainTabPane.getTabs()) {
            if (id.equals(tab.getId())) {
                return tab;
            }
        }

        return null;
    }

    /**
     * Looks up a {@link MenuItem} under this view's {@link MenuBar} by
     * {@code fx:id}. Menu items are not scene-graph nodes, so
     * {@link #findNodeById(Node, String)} cannot find them. Assumes the menu
     * bar contains exactly one {@link Menu} (the File menu).
     *
     * @param id the menu item's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link MenuItem}, or {@code null} if none is found
     */
    private MenuItem findMenuItemById(String id) {
        if (id == null || id == "") {
            return null;
        }

        MenuBar menuBar = (MenuBar)findNodeById(rootNode, "menuBar");
        if (menuBar == null) {
            return null;
        }

        Menu menu = menuBar.getMenus().get(0);
        for (MenuItem item : menu.getItems()) {
            if (id.equals(item.getId())) {
                return item;
            }
        }

        return null;
    }
    //#endregion
    // ===========================================================================================
}
