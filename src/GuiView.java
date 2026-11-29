import javax.naming.OperationNotSupportedException;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;

/**
 * Presentation layer for the JavaFX GUI. Handles window setup on the primary
 * stage and updates labeled controls once initialized.
 * Must be initialized via {@link #initialize(Stage, Parent)} before GUI
 * update methods can be called.
 */
public class GuiView {
    /**
     * The node at the very top of the tree. If it is {@code null}, then the
     * {@code GuiView} is not considered initialized because it has no way to
     * reach lower nodes in the tree.
     */
    private Node rootNode;

    /**
     * Label that shows the current restaurant name ({@code fx:id}
     * {@code restaurantNameLabel}). Resolved during
     * {@link #initialize(Stage, Parent)}.
     */
    private Label restaurantNameLabel;

    /**
     * Label that shows the restaurant's table count ({@code fx:id}
     * {@code tableCountLabel}). Resolved during
     * {@link #initialize(Stage, Parent)}.
     */
    private Label tableCountLabel;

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
    public void initialize(Stage stage, Parent root) {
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
    }

    /**
     * Sets the text of the restaurant name label.
     * Requires that {@link #initialize(Stage, Parent)} has already run.
     *
     * @param restaurantName the name to display; {@code null} is treated as
     *                       an empty string
     * @throws IllegalStateException if this view has not been initialized
     */
    public void setRestaurantNameText(String restaurantName) {
        throwIfNotInitialized();
        // restaurantName becomes "" if null.
        restaurantName = (restaurantName == null ? "" : restaurantName);
        
        restaurantNameLabel.setText(restaurantName);
    }

    /**
     * Sets the text of the table count label to the decimal form of
     * {@code tableCount}.
     * Requires that {@link #initialize(Stage, Parent)} has already run.
     *
     * @param tableCount the number of tables to display
     * @throws IllegalStateException if this view has not been initialized
     */
    public void setTableCountText(int tableCount) {
        throwIfNotInitialized();
        String numberString = String.valueOf(tableCount);

        tableCountLabel.setText(numberString);
    }

    /**
     * Looks up a descendant of {@link #rootNode} by its {@code fx:id}.
     * Requires that {@link #initialize(Stage, Parent)} has already run.
     *
     * @param id the node's {@code fx:id}; {@code null} or empty returns
     *           {@code null} without searching
     * @return the matching {@link Node}, or {@code null} if none is found
     * @throws IllegalStateException if this view has not been initialized
     */
    private Node findNodeById(String id) {
        throwIfNotInitialized();
        if (id == null || id == "") {
            return null;
        }

        Node found = rootNode.lookup("#" + id);
        return found;
    }

    /**
     * Ensures {@link #rootNode} is set so node lookups and UI updates are safe.
     *
     * @throws IllegalStateException if {@link #initialize(Stage, Parent)} has
     *                               not been called yet
     */
    private void throwIfNotInitialized() {
        if (rootNode == null) {
            throw new IllegalStateException("GuiView is not initialized.");
        }
    }
}
