package GUIs;

import Models.Doctor;
import Models.Patient;
import Models.Person;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

public class HomePanel extends BasePanel {

    private JLabel welcomeLabel;
    private JPanel buttonPanel;
    private JButton logoutButton;

    public HomePanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        welcomeLabel = new JLabel("", SwingConstants.CENTER);
        add(welcomeLabel, BorderLayout.NORTH);

        // One button per row
        buttonPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        JPanel centerWrapper = new JPanel(); // keeps the buttons from stretching
        centerWrapper.add(buttonPanel);
        add(centerWrapper, BorderLayout.CENTER);

        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(this);
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        // Rebuild the menu, since the user may have changed
        buttonPanel.removeAll();

        Person user = system.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getName());
            addMenuButton("My Profile", MainFrame.PROFILE);

            if (user instanceof Patient) {
                addMenuButton("Browse Doctors", MainFrame.DOCTOR_BROWSER);
                addMenuButton("Appointments", MainFrame.APPOINTMENTS);
                addMenuButton("Medical History", MainFrame.MEDICAL_HISTORY);
            } else if (user instanceof Doctor) {
                addMenuButton("Browse Patients", MainFrame.PATIENT_BROWSER);
            }
        }

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutButton) {
            frame.logout();
        } else {
            frame.showScreen(e.getActionCommand());
        }
    }

    private void addMenuButton(String text, String screen) {
        JButton button = new JButton(text);
        button.setActionCommand(screen);
        button.addActionListener(this);
        buttonPanel.add(button);
    }
}
