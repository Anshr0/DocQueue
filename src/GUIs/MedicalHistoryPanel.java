package GUIs;

import Models.Doctor;
import Models.MedicalRecord;
import Models.Patient;
import Models.Person;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class MedicalHistoryPanel extends BasePanel {

    private Patient patient;
    private JTable recordTable;
    private DefaultTableModel tableModel;
    private JButton addRecordButton;
    private JButton editRecordButton;
    private JButton backButton;

    private JLabel titleLabel;
    // The records currently shown, in the same order as the table rows
    private ArrayList<MedicalRecord> shownRecords = new ArrayList<>();

    public MedicalHistoryPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        titleLabel = new JLabel("Medical History", SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[] {"Date", "Diagnosis", "Doctor", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recordTable = new JTable(tableModel);
        recordTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recordTable.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(recordTable), BorderLayout.CENTER);

        addRecordButton = new JButton("Add Record");
        addRecordButton.addActionListener(this);
        editRecordButton = new JButton("Edit Record");
        editRecordButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addRecordButton);
        buttonPanel.add(editRecordButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Called by PatientBrowserPanel before showing this screen to a doctor
    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    @Override
    public void refresh() {
        Person user = system.getCurrentUser();

        // A patient always sees their own history
        if (user instanceof Patient) {
            patient = (Patient) user;
        }

        // Only doctors can add or edit records
        boolean isDoctor = user instanceof Doctor;
        addRecordButton.setVisible(isDoctor);
        editRecordButton.setVisible(isDoctor);

        tableModel.setRowCount(0);
        shownRecords = new ArrayList<>();
        if (patient == null) {
            titleLabel.setText("Medical History");
            return;
        }

        titleLabel.setText("Medical History: " + patient.getName());
        shownRecords.addAll(patient.getMedicalHistory());
        for (MedicalRecord r : shownRecords) {
            tableModel.addRow(new Object[] {
                    r.getDate(), r.getDiagnosis(), "Dr. " + r.getDoctor().getName(), r.getNotes()
            });
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backButton) {
            boolean isDoctor = system.getCurrentUser() instanceof Doctor;
            frame.showScreen(isDoctor ? MainFrame.PATIENT_BROWSER : MainFrame.HOME);
        } else if (source == addRecordButton) {
            if (patient == null) {
                return;
            }
            // TODO: replace with MedicalRecordDialog once it is implemented:
            // new MedicalRecordDialog(frame, patient, null).setVisible(true);
            // refresh();
            JOptionPane.showMessageDialog(this, "Adding records is not available yet.");
        } else if (source == editRecordButton) {
            int row = recordTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a record");
                return;
            }
            MedicalRecord record = shownRecords.get(row);
            if (!record.isCreatedBy((Doctor) system.getCurrentUser())) {
                JOptionPane.showMessageDialog(this, "You can only edit your own records");
                return;
            }
            // TODO: replace with MedicalRecordDialog once it is implemented:
            // new MedicalRecordDialog(frame, patient, record).setVisible(true);
            // refresh();
            JOptionPane.showMessageDialog(this, "Editing records is not available yet.");
        }
    }
}
