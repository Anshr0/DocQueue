import GUIs.MainFrame;
import Models.AppointmentSystem;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppointmentSystem system = new AppointmentSystem();
            MainFrame frame = new MainFrame(system);
            frame.setVisible(true);
        });
    }
}