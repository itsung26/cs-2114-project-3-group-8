/**
 * Console application entry point.
 * Acts as the composition root: it constructs the {@link Restaurant} model,
 * {@link View}, and {@link Controller}, then starts the menu loop.
 */
public class Main {
    /**
     * Starts the text-based menu loop.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Restaurant model = new Restaurant("Test Restaurant", 10);
        View view = new View();
        Controller controller = new Controller(model, view);
        controller.run();
    }
}
