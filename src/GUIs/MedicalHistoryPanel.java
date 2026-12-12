package GUIs;

import Models.Doctor;
import Models.MedicalRecord;
import Models.Patient;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

public class MedicalHistoryPanel extends BasePanel {

    private Patient patient;
    private JTable recordTable;
    private TableModelAdapter<MedicalRecord> tableModel;
    private JButton addRecordButton;
    private JButton editRecordButton;
    private JButton backButton;

    private JLabel titleLabel;

    public MedicalHistoryPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        titleLabel = new JLabel("Medical History", SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new TableModelAdapter<>(
                new String[] {"Date", "Diagnosis", "Doctor", "Notes"},
                r -> new Object[] {
                        r.getDate(), r.getDiagnosis(), "Dr. " + r.getDoctor().getName(), r.getNotes()
                });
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
        // A patient always sees their own history
        Patient currentPatient = facade.getCurrentPatient();
        if (currentPatient != null) {
            patient = currentPatient;
        }

        // Only doctors can add or edit records
        boolean isDoctor = facade.getCurrentDoctor() != null;
        addRecordButton.setVisible(isDoctor);
        editRecordButton.setVisible(isDoctor);

        if (patient == null) {
            titleLabel.setText("Medical History");
            tableModel.setItems(new ArrayList<>());
            return;
        }

        titleLabel.setText("Medical History: " + patient.getName());
        tableModel.setItems(patient.getMedicalHistory());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backButton) {
            boolean isDoctor = facade.getCurrentDoctor() != null;
            frame.showScreen(isDoctor ? MainFrame.PATIENT_BROWSER : MainFrame.HOME);
        } else if (source == addRecordButton) {
            if (patient == null) {
                return;
            }
            new MedicalRecordDialog(frame, patient).setVisible(true);
            refresh();
        } else if (source == editRecordButton) {
            MedicalRecord record = tableModel.getItemAt(recordTable.getSelectedRow());
            if (record == null) {
                JOptionPane.showMessageDialog(this, "Select a record");
                return;
            }
            Doctor doctor = facade.getCurrentDoctor();
            if (!record.isCreatedBy(doctor)) {
                JOptionPane.showMessageDialog(this, "You can only edit your own records");
                return;
            }
            new MedicalRecordDialog(frame, patient, record).setVisible(true);
            refresh();
        }
    }
}
