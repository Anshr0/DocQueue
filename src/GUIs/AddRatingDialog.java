package GUIs;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import Models.Doctor;
import Models.Patient;
import Models.Rating;

// Uses FormDialogTemplate (Template Method): only the fields and the submit logic are defined here.
public class AddRatingDialog extends FormDialogTemplate {
    private Doctor doctor;
    private Patient patient;
    private JComboBox<Integer> starsBox;
    private JTextArea noteArea;

    public AddRatingDialog(MainFrame frame, Doctor doctor, Patient patient) {
        super(frame, "Rate " + doctor.getName());
        this.doctor = doctor;
        this.patient = patient;

        starsBox = new JComboBox<>(new Integer[] {1, 2, 3, 4, 5});
        starsBox.setSelectedItem(5);
        noteArea = new JTextArea(4, 20);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);

        buildDialog("Submit");
    }

    @Override
    protected void addFields() {
        addRow("Doctor:", new JLabel(doctor.getName()));
        addRow("Stars (1-5):", starsBox);
        addRow("Note (optional):", new JScrollPane(noteArea));
    }

    @Override
    protected boolean submit() {
        int stars = (Integer) starsBox.getSelectedItem();
        String note = noteArea.getText().trim();

        Rating rating = frame.getFacade().rateDoctor(patient, doctor, stars, note);
        if (rating == null) {
            showError("Could not add the rating.");
            return false;
        }

        JOptionPane.showMessageDialog(this, "Thank you for your rating!");
        return true;
    }
}
