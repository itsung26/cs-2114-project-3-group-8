import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Presentation layer for the JavaFX GUI. Handles window setup on the primary
 * stage.
 */
public class GuiView {
    /**
     * Shows the given UI root on the primary stage.
     *
     * @param stage the application window
     * @param root the loaded scene graph root
     */
    public void showGui(Stage stage, Parent root) {
        Scene scene = new Scene(root);
        stage.setTitle("waitlist");
        stage.setScene(scene);
        stage.show();
    }
}
