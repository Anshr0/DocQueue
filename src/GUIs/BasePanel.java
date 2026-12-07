package GUIs;

import Models.AppointmentSystem;

import javax.swing.JPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public abstract class BasePanel extends JPanel implements ActionListener {
    protected MainFrame frame;
    protected AppointmentSystem system;

    public BasePanel(MainFrame frame) {
        this.frame = frame;
        this.system = frame.getSystem();
    }

    // Called by MainFrame every time this screen is shown, so it can reload data.
    public abstract void refresh();

    @Override
    public abstract void actionPerformed(ActionEvent e);
}
