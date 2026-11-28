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

    /**
     * Handles File → Quit from the FXML menu.
     *
     * @param action the menu action event
     */
    @FXML
    private void onQuitMenuItemPressed(ActionEvent action) {
        Platform.exit();
    }
}
