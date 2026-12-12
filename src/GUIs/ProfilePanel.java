package GUIs;

import Models.Person;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

public class ProfilePanel extends BasePanel {

    private JTextField nameField;
    private JTextField dobField;
    private JTextField phoneField;
    private JTextField emailField;
    private JButton editButton;
    private JButton saveButton;
    private JButton backButton;

    public ProfilePanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(new JLabel("My Profile", SwingConstants.CENTER), BorderLayout.NORTH);

        nameField = new JTextField(20);
        dobField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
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

        editButton = new JButton("Edit");
        editButton.addActionListener(this);
        saveButton = new JButton("Save");
        saveButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        setFieldsEditable(false);
    }

    @Override
    public void refresh() {
        Person user = facade.getCurrentUser();
        if (user != null) {
            nameField.setText(user.getName());
            dobField.setText(user.getDateOfBirth().toString());
            phoneField.setText(user.getPhoneNumber());
            emailField.setText(user.getEmail());
        }
        setFieldsEditable(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == editButton) {
            setFieldsEditable(true);
        } else if (e.getSource() == backButton) {
            frame.showScreen(MainFrame.HOME);
        } else if (e.getSource() == saveButton) {
            String error = facade.updateProfile(facade.getCurrentUser(),
                    nameField.getText(), dobField.getText(),
                    phoneField.getText(), emailField.getText());
            if (error != null) {
                JOptionPane.showMessageDialog(this, error);
                return;
            }
            JOptionPane.showMessageDialog(this, "Profile saved.");
            refresh();
        }
    }

    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        dobField.setEditable(editable);
        phoneField.setEditable(editable);
        emailField.setEditable(editable);
        editButton.setEnabled(!editable);
        saveButton.setEnabled(editable);
    }
}
