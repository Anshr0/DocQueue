package GUIs;

import Services.DocQueueFacade;

import javax.swing.JPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public abstract class BasePanel extends JPanel implements ActionListener {
    protected MainFrame frame;
    protected DocQueueFacade facade;

    public BasePanel(MainFrame frame) {
        this.frame = frame;
        this.facade = frame.getFacade();
    }

    // Called by MainFrame every time this screen is shown, so it can reload data.
    public abstract void refresh();

    @Override
    public abstract void actionPerformed(ActionEvent e);
}
