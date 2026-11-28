import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class GuiController {
    private Restaurant model;
    private GuiView view;

    public GuiController(Restaurant model, GuiView view) {
        this.model = model;
        this.view = view;
    }

    @FXML
    private void onNewRestaurantPressed(ActionEvent event) {
        System.out.println(event);
    }

    @FXML
    private void onOpenRestaurantPressed(ActionEvent event) {
        System.out.println(event);
    }

    @FXML
    private void onSavePressed(ActionEvent event) {
        System.out.println(event);
    }

    @FXML
    private void onSaveAsPressed(ActionEvent event) {
        System.out.println(event);
    }

    /**
     * Handles File → Quit from the FXML menu.
     *
     * @param event the menu action event
     */
    @FXML
    private void onQuitPressed(ActionEvent event) {
        Platform.exit();
    }
}
