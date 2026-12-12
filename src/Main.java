import Data.DataStore;
import GUIs.MainFrame;
import Services.DocQueueFacade;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DocQueueFacade facade = new DocQueueFacade(DataStore.load());
            MainFrame frame = new MainFrame(facade);
            frame.setVisible(true);
        });
    }
}
