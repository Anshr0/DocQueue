package GUIs;

import Models.PersonFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

public class CreateProfilePanel extends BasePanel {

    private JComboBox<String> roleBox;
    private JTextField nameField;
    private JTextField dobField;
    private JTextField phoneField;
    private JTextField emailField;
    private JButton createButton;
    private JButton backButton;

    public CreateProfilePanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(new JLabel("Create Profile", SwingConstants.CENTER), BorderLayout.NORTH);

        roleBox = new JComboBox<>(PersonFactory.getRoles());
        nameField = new JTextField(20);
        dobField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.add(new JLabel("Role:"));
        formPanel.add(roleBox);
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Date of birth (YYYY-MM-DD):"));
        formPanel.add(dobField);
        formPanel.add(new JLabel("Phone number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        JPanel centerWrapper = new JPanel(); // keeps the fields from stretching
        centerWrapper.add(formPanel);
        add(centerWrapper, BorderLayout.CENTER);

        createButton = new JButton("Create");
        createButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(createButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        // Start with an empty form each time
        roleBox.setSelectedIndex(0);
        nameField.setText("");
        dobField.setText("");
        phoneField.setText("");
        emailField.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            frame.showScreen(MainFrame.START);
        } else if (e.getSource() == createButton) {
            String error = facade.createProfile((String) roleBox.getSelectedItem(),
                    nameField.getText(), dobField.getText(),
                    phoneField.getText(), emailField.getText());
            if (error != null) {
                showError(error);
                return;
            }
            JOptionPane.showMessageDialog(this, "Profile created.");
            frame.showScreen(MainFrame.START);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input",
                JOptionPane.ERROR_MESSAGE);
    }
}
