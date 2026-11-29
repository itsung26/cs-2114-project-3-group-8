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
 * Presentation layer for the JavaFX GUI. Handles window setup on the primary
 * stage and updates labeled controls.
 */
public class GuiView {
    /**
     * The node at the very top of the tree.
     */
    private final Node rootNode;
    private final Label restaurantNameLabel;
    private final Label tableCountLabel;
    private final Label seatedGuestCountLabel;
    private final Label currentWaitlistSizeLabel;
    private final MenuItem newRestaurantButton;
    private final MenuItem openRestaurantButton;
    private final MenuItem saveButton;
    private final MenuItem saveAsButton;
    private final MenuItem quitButton;

    /**
     * Attaches {@code root} to {@code stage}, shows the window, and caches
     * labeled controls looked up by {@code fx:id}.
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
        newRestaurantButton = findMenuItemById("newRestaurantButton");
        openRestaurantButton = findMenuItemById("openRestaurantButton");
        saveButton = findMenuItemById("saveButton");
        saveAsButton = findMenuItemById("saveAsButton");
        quitButton = findMenuItemById("quitButton");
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
     * Sets the text of the table count label to the decimal form of
     * {@code tableCount}.
     *
     * @param tableCount the number of tables to display
     */
    public void setTableCountText(int tableCount) {
        String numberString = String.valueOf(tableCount);
        String textToDisplay = numberString + " Tables";

        tableCountLabel.setText(textToDisplay);
    }

    public void setSeatedGuestCountText(int currentGuests, int maximumGuests) {
        String textToDisplay = String.valueOf(currentGuests) + "/" + String.valueOf(maximumGuests) + " Guests";
        seatedGuestCountLabel.setText(textToDisplay);
    }

    public void setCurrentWaitlistSizeText(int partiesWaiting) {
        String textToDisplay = String.valueOf(partiesWaiting);
        textToDisplay += " Parties";
        currentWaitlistSizeLabel.setText(textToDisplay);
    }

    public void addnewRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        newRestaurantButton.setOnAction(eventHandler);
    }

    public void addopenRestaurantButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        openRestaurantButton.setOnAction(eventHandler);
    }

    public void addsaveButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveButton.setOnAction(eventHandler);
    }

    public void addsaveAsButtonEventHandler(EventHandler<ActionEvent> eventHandler) {
        saveAsButton.setOnAction(eventHandler);
    }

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
     * {@link #findNodeById(String)} cannot find them.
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
