package GUIs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import Models.Doctor;
import Models.MedicalRecord;
import Models.Patient;
import Models.Person;

public class MedicalRecordDialog extends BaseDialog {
    private Patient patient;
    private MedicalRecord record; // null when creating, set when editing
    private JTextField diagnosisField;
    private JTextArea notesArea;
    private JButton saveButton;
    private JButton cancelButton;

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
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        // Pre-fill the fields when editing
        if (record != null) {
            diagnosisField.setText(record.getDiagnosis());
            notesArea.setText(record.getNotes());
        }

        // Form layout
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Patient:"), c);
        c.gridx = 1;
        form.add(new JLabel(patient.getName()), c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Diagnosis:"), c);
        c.gridx = 1;
        form.add(diagnosisField, c);

        c.gridx = 0;
        c.gridy = 2;
        c.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Notes (optional):"), c);
        c.gridx = 1;
        form.add(new JScrollPane(notesArea), c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        saveButton.addActionListener(this);
        cancelButton.addActionListener(this);

        pack();
        setLocationRelativeTo(frame);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancelButton) {
            dispose();
            return;
        }

        if (e.getSource() == saveButton) {
            String diagnosis = diagnosisField.getText().trim();
            String notes = notesArea.getText().trim();

            if (diagnosis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Diagnosis cannot be empty.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Person user = frame.getSystem().getCurrentUser();
            if (!(user instanceof Doctor)) {
                JOptionPane.showMessageDialog(this, "Only doctors can change medical records.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Doctor doctor = (Doctor) user;

            if (record == null) {
                // Create mode
                MedicalRecord created = doctor.createMedicalRecord(patient, diagnosis, notes);
                if (created == null) {
                    JOptionPane.showMessageDialog(this, "This patient is not registered with you.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                // Edit mode
                boolean edited = doctor.editMedicalRecord(record, diagnosis, notes);
                if (!edited) {
                    JOptionPane.showMessageDialog(this, "You can only edit your own records.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            frame.saveData();
            dispose();
        }
    }
}