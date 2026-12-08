package GUIs;

import Models.Doctor;
import Models.Patient;
import Models.Person;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class PatientBrowserPanel extends BasePanel {

    private JTable patientTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchButton;
    private JButton showAllButton;
    private JButton viewHistoryButton;
    private JButton backButton;

    // The patients currently shown, in the same order as the table rows
    private ArrayList<Patient> shownPatients = new ArrayList<>();

    public PatientBrowserPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ----- Search bar (top) -----
        searchField = new JTextField(20);
        searchField.addActionListener(this); // Enter searches too
        searchButton = new JButton("Search");
        searchButton.addActionListener(this);
        showAllButton = new JButton("Show All");
        showAllButton.addActionListener(this);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("My Patients    Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        add(searchPanel, BorderLayout.NORTH);

        // ----- Patient table (center) -----
        tableModel = new DefaultTableModel(
                new String[] {"Name", "Date of Birth", "Phone", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientTable.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(patientTable), BorderLayout.CENTER);

        // ----- Buttons (bottom) -----
        viewHistoryButton = new JButton("View Medical History");
        viewHistoryButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(viewHistoryButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        searchField.setText("");
        Doctor doctor = getCurrentDoctor();
        loadPatients(doctor != null ? doctor.getPatients() : new ArrayList<>());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backButton) {
            frame.showScreen(MainFrame.HOME);
        } else if (source == showAllButton) {
            refresh();
        } else if (source == searchButton || source == searchField) {
            Doctor doctor = getCurrentDoctor();
            if (doctor == null) {
                return;
            }
            ArrayList<Patient> results = doctor.searchPatients(searchField.getText());
            loadPatients(results);
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No patients found");
            }
        } else if (source == viewHistoryButton) {
            int row = patientTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a patient");
                return;
            }
            MedicalHistoryPanel historyPanel =
                    (MedicalHistoryPanel) frame.getPanel(MainFrame.MEDICAL_HISTORY);
            historyPanel.setPatient(shownPatients.get(row));
            frame.showScreen(MainFrame.MEDICAL_HISTORY);
        }
    }

    private void loadPatients(ArrayList<Patient> patients) {
        shownPatients = new ArrayList<>(patients);
        tableModel.setRowCount(0);
        for (Patient p : shownPatients) {
            tableModel.addRow(new Object[] {
                    p.getName(), p.getDateOfBirth(), p.getPhoneNumber(), p.getEmail()
            });
        }
    }

    private Doctor getCurrentDoctor() {
        Person user = system.getCurrentUser();
        return (user instanceof Doctor) ? (Doctor) user : null;
    }
}
