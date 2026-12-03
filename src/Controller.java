import javax.naming.OperationNotSupportedException;

public class Controller {
    private Restaurant model;
    private View view;

    // @FXML
    // private MenuItem quitMenuItem;

    public Controller(Restaurant model, View view) {
        if (model == null || view == null) {
            throw new IllegalArgumentException("Model and view must not be null.");
        }

        this.model = model;
        this.view = view;
    }

    public void setModel(Restaurant model) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null.");
        }

        this.model = model;
    }

    public void run() {
        boolean running = true;
        while (running) {
            view.showMenu();
            int choice = readInt("Choose an option", 1, 7);
            if (choice == 1) {
                model.addPartyToWaitlist(new Party("Demo party", 5));
            } else if (choice == 2) {
                int waitTime = model.getWaitTimeEstimate();
                if (waitTime < 0) {
                    view.display("The waitlist is empty.");
                } else {
                    view.display("Estimated wait time: " + waitTime + " minutes.");
                }
            } else if (choice == 3) {
                try {
                    model.seatNextParty();
                    view.display("The next party has been seated.");
                } catch (OperationNotSupportedException e) {
                    view.display(e.getMessage());
                }
            } else if (choice == 4) {
                // clearTable();
            } else if (choice == 5) {
                view.displayWaitlist(model.getWaitlistSnapshot());
            } else if (choice == 6) {
                // showTables();
            } else if (choice == 7) {
                running = false;
            }
        }
        view.display("Goodbye!");
        System.exit(0);
    }

    // public void addParty() {
    // if (model.toArray().size() >= 20) {
    // view.display("The waitlist is full (max " + 20
    // + " parties). Seat a party before adding another.");
    // return;
    // }
    // String name = readNonEmptyString("Enter party name");
    // int size = readInt("Enter party size", 1, 8);
    // try {
    // model.addParty(new Party(name, size));
    // view.display("Added party \"" + name + "\" (size " + size
    // + ") to the waitlist.");
    // }
    // catch (IllegalArgumentException e) {
    // view.display("Could not add party: " + e.getMessage());
    // }
    // }

    // public void seatNextParty() {
    // if (model.seatNextParty()) {
    // view.display("The next party has been seated.");
    // }
    // else if (model.getWaitlistSnapshot().isEmpty()) {
    // view.display("There is no party to seat in the waitlist.");
    // }
    // else {
    // view.display("No tables are available right now.");
    // }
    // }

    // public void clearTable() {
    // int numTables = model.getTablesSnapshot().size();
    // int tableNumber = readInt("Enter the table number to clear", 1,
    // numTables);

    // if (model.clearTable(tableNumber)) {
    // view.display("Table " + tableNumber
    // + " is now clean and available.");
    // }
    // else {
    // view.display("Table " + tableNumber + " is already empty.");
    // }
    // }

    // public void showWaitlist() {
    // Party[] waitlist = model.getWaitlistSnapshot();
    // if (waitlist.length == 0) {
    // view.display("The waitlist is empty.");
    // }
    // else {
    // view.displayWaitlist(waitlist);
    // }
    // }

    // public void showTables() {
    // view.showTables(model.getTablesSnapshot());
    // }

    private int readInt(String prompt, int min, int max) {
        String fullPrompt = prompt + " (" + min + "-" + max + ")";
        while (true) {
            String input = view.readInput(fullPrompt);
            try {
                int value = Integer.parseInt(input.trim());
                if (value >= min && value <= max) {
                    return value;
                }
                view.display("Input must be between " + min + " and " + max
                        + ".");
            } catch (NumberFormatException e) {
                view.display("Please enter a whole number between " + min
                        + " and " + max + ".");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            String input = view.readInput(prompt);
            if (input.isBlank()) {
                view.display("Entry cannot be empty. Please try again.");
            } else {
                return input.trim();
            }
        }
    }

    // /**
    //  * Calls stop() in Main.java.
    //  * @param action The type of action recieved.
    //  */
    // @FXML
    // private void onQuitMenuItemPressed(ActionEvent action) {
    //     Platform.exit();
    // }
}
