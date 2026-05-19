
// Import the GUI class that builds the main application window
import gui.EmployeeGUI;

// Import SwingUtilities to safely launch the GUI on the Event Dispatch Thread (EDT)
import javax.swing.SwingUtilities;

public class start {

    /**
     * main - Java's standard program entry point.
     *
     * @param args Command-line arguments (not used by this application).
     */
    public static void main(String[] args) {
        // Schedule the EmployeeGUI constructor to run on the EDT.
        // EmployeeGUI::new is a method reference equivalent to: () -> new EmployeeGUI()
        SwingUtilities.invokeLater(EmployeeGUI::new);
    }
}

