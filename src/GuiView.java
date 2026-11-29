import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

/**
 * Presentation layer for the JavaFX GUI. Shows the FXML scene on the primary
 * stage, updates restaurant-detail labels, and registers File-menu action
 * handlers on the cached {@link MenuItem}s.
 */
public class GuiView {
    /**
     * The node at the very top of the scene graph, used for {@code fx:id}
     * lookups.
     */
    private final Node rootNode;
    private final Label restaurantNameLabel;
    private final Label tableCountLabel;
    private final Label seatedGuestCountLabel;
    private final Label currentWaitlistSizeLabel;
    private final Label restaurantLoadStatusLabel;
    private final MenuItem newRestaurantButton;
    private final MenuItem openRestaurantButton;
    private final MenuItem saveButton;
    private final MenuItem saveAsButton;
    private final MenuItem quitButton;

    /**
     * Attaches {@code root} to {@code stage}, shows the window, and caches
     * labels and File-menu items looked up by {@code fx:id}.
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

        Scene scene = new Scene(root);
        stage.setTitle("waitlist");
        stage.setScene(scene);
        stage.show();

        rootNode = (Node)root;

        restaurantNameLabel = (Label)findNodeById("restaurantNameLabel");
        tableCountLabel = (Label)findNodeById("tableCountLabel");
        seatedGuestCountLabel = (Label)findNodeById("seatedGuestCountLabel");
        currentWaitlistSizeLabel = (Label)findNodeById("currentWaitlistSizeLabel");
        restaurantLoadStatusLabel = (Label)findNodeById("restaurantLoadStatusLabel");
        newRestaurantButton = findMenuItemById("newRestaurantButton");
        openRestaurantButton = findMenuItemById("openRestaurantButton");
        saveButton = findMenuItemById("saveButton");
        saveAsButton = findMenuItemById("saveAsButton");
        quitButton = findMenuItemById("quitButton");
    }

    /**
     * Sets the text of the restaurant load-status label.
     *
     * @param status the status message to display; {@code null} is treated as
     *               an empty string
     */
    public void setRestaurantLoadStatusText(String status) {
        status = (status == null ? "" : status);

        restaurantLoadStatusLabel.setText(status);
    }

    /**
     * Sets the text of the restaurant name label.
     *
     * @param restaurantName the name to display; {@code null} is treated as
     *                       an empty string
     */
    public void setRestaurantNameText(String restaurantName) {
        // restaurantName becomes "" if null.
        restaurantName = (restaurantName == null ? "" : restaurantName);
        
        restaurantNameLabel.setText(restaurantName);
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
     * Registers the action handler for File → New Restaurant.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void addnewRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        newRestaurantButton.setOnAction(eventHandler);
    }

    /**
     * Registers the action handler for File → Open Restaurant.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void addopenRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        openRestaurantButton.setOnAction(eventHandler);
    }

    /**
     * Registers the action handler for File → Save.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void addsaveButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveButton.setOnAction(eventHandler);
    }

    /**
     * Registers the action handler for File → Save As.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void addsaveAsButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveAsButton.setOnAction(eventHandler);
    }

    /**
     * Registers the action handler for File → Quit.
     *
     * @param eventHandler the handler to invoke when the menu item is chosen
     */
    public void addquitButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        quitButton.setOnAction(eventHandler);
    }

    /**
     * Looks up a descendant of {@link #rootNode} by its {@code fx:id}.
     *
     * @param id the node's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link Node}, or {@code null} if none is found
     */
    private Node findNodeById(String id) {
        if (id == null || id == "") {
            return null;
        }

        Node found = rootNode.lookup("#" + id);
        return found;
    }

    /**
     * Looks up a {@link MenuItem} under this view's {@link MenuBar} by
     * {@code fx:id}. Menu items are not scene-graph nodes, so
     * {@link #findNodeById(String)} cannot find them. Assumes the menu bar
     * contains exactly one {@link Menu} (the File menu).
     *
     * @param id the menu item's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link MenuItem}, or {@code null} if none is found
     */
    private MenuItem findMenuItemById(String id) {
        if (id == null || id == "") {
            return null;
        }

        MenuBar menuBar = (MenuBar)findNodeById("menuBar");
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
}
