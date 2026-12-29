package tyreshop;

import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import tyreshop.data.DataStore;
import tyreshop.data.SampleData;
import tyreshop.ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        File folder = new File(args.length > 0 ? args[0] : "data");
        SwingUtilities.invokeLater(() -> {
            try {
                DataStore store = new DataStore(folder);
                SampleData.addIfEmpty(store);
                new MainFrame(store).setVisible(true);
            } catch (IOException | java.io.UncheckedIOException e) {
                // Stop here so that damaged files are never overwritten with empty data.
                JOptionPane.showMessageDialog(null, "Could not load data:\n" + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
