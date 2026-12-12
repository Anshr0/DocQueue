package GUIs;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import Models.Person;

public class StartPanel extends BasePanel {

    private JList<Person> userList;
    private JButton loginButton;
    private JButton createProfileButton;

    public StartPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(new JLabel("Doctor Appointment System", SwingConstants.CENTER),
                BorderLayout.NORTH);

        userList = new JList<>();
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index,
                        isSelected, cellHasFocus);
                if (value instanceof Person) {
                    Person person = (Person) value;
                    setText(person.getName() + " (" + person.getRole() + ")");
                }
                return this;
            }
        });
        add(new JScrollPane(userList), BorderLayout.CENTER);

        loginButton = new JButton("Login");
        loginButton.addActionListener(this);

        createProfileButton = new JButton("Create Profile");
        createProfileButton.addActionListener(this);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(loginButton);
        buttonPanel.add(createProfileButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        userList.setListData(facade.getAllUsers().toArray(new Person[0]));
        userList.clearSelection();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            Person selected = userList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this,
                        "Select a profile to log in, or create a new one.");
                return;
            }
            facade.login(selected);
            frame.showScreen(MainFrame.HOME);
        } else if (e.getSource() == createProfileButton) {
            frame.showScreen(MainFrame.CREATE_PROFILE);
        }
    }
}
