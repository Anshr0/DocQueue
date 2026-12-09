package GUIs;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JDialog;

public abstract class BaseDialog extends JDialog implements ActionListener {
    protected MainFrame frame;

    public BaseDialog(MainFrame frame, String title) {
        super(frame, title, true); // true = modal, blocks the main window until closed
        this.frame = frame;
    }

    @Override
    public abstract void actionPerformed(ActionEvent e);
}