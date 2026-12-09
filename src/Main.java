import Data.DataStore;
import GUIs.MainFrame;
import Models.AppointmentSystem;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppointmentSystem system = DataStore.load();
            MainFrame frame = new MainFrame(system);
            frame.setVisible(true);
        });
    }
}