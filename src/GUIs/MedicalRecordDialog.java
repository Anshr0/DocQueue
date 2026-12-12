package GUIs;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import Models.Doctor;
import Models.MedicalRecord;
import Models.Patient;

// Uses FormDialogTemplate (Template Method): only the fields and the save logic are defined here.
public class MedicalRecordDialog extends FormDialogTemplate {
    private Patient patient;
    private MedicalRecord record; // null when creating, set when editing
    private JTextField diagnosisField;
    private JTextArea notesArea;

    // Create mode: new record for this patient
    public MedicalRecordDialog(MainFrame frame, Patient patient) {
        this(frame, patient, null);
    }

    // Edit mode: existing record
    public MedicalRecordDialog(MainFrame frame, Patient patient, MedicalRecord record) {
        super(frame, record == null ? "Add Medical Record" : "Edit Medical Record");
        this.patient = patient;
        this.record = record;

        diagnosisField = new JTextField(20);
        notesArea = new JTextArea(5, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        // Pre-fill the fields when editing
        if (record != null) {
            diagnosisField.setText(record.getDiagnosis());
            notesArea.setText(record.getNotes());
        }

        buildDialog("Save");
    }

    @Override
    protected void addFields() {
        addRow("Patient:", new JLabel(patient.getName()));
        addRow("Diagnosis:", diagnosisField);
        addRow("Notes (optional):", new JScrollPane(notesArea));
    }

    @Override
    protected boolean submit() {
        String diagnosis = diagnosisField.getText().trim();
        String notes = notesArea.getText().trim();

        if (diagnosis.isEmpty()) {
            showError("Diagnosis cannot be empty.");
            return false;
        }

        Doctor doctor = frame.getFacade().getCurrentDoctor();
        if (doctor == null) {
            showError("Only doctors can change medical records.");
            return false;
        }

        if (record == null) {
            // Create mode
            if (frame.getFacade().createMedicalRecord(doctor, patient, diagnosis, notes) == null) {
                showError("This patient is not registered with you.");
                return false;
            }
        } else {
            // Edit mode
            if (!frame.getFacade().editMedicalRecord(doctor, record, diagnosis, notes)) {
                showError("You can only edit your own records.");
                return false;
            }
        }
        return true;
    }
}
