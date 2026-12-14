package freshmart;

import freshmart.gui.MainFrame;
import freshmart.service.FreshMartSystem;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Starts the program. Loads the sample data and opens the main window.
public class Main {

    public static void main(String[] args) {
        FreshMartSystem system = new FreshMartSystem();
        system.loadSampleData();

        SwingUtilities.invokeLater(() -> {
            try {
                // Nimbus is built into Java and looks nicer than the default
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // if Nimbus is not available the default look is used
            }
            new MainFrame(system).setVisible(true);
        });
    }
}
