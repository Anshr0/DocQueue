package GUIs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import Models.Doctor;
import Models.Patient;
import Models.Rating;

public class AddRatingDialog extends BaseDialog {
    private Doctor doctor;
    private Patient patient;
    private JComboBox<Integer> starsBox;
    private JTextArea noteArea;
    private JButton submitButton;
    private JButton cancelButton;

    public AddRatingDialog(MainFrame frame, Doctor doctor, Patient patient) {
        super(frame, "Rate " + doctor.getName());
        this.doctor = doctor;
        this.patient = patient;

        starsBox = new JComboBox<>(new Integer[] {1, 2, 3, 4, 5});
        starsBox.setSelectedItem(5);
        noteArea = new JTextArea(4, 20);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        submitButton = new JButton("Submit");
        cancelButton = new JButton("Cancel");

        // Form layout
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Doctor:"), c);
        c.gridx = 1;
        form.add(new JLabel(doctor.getName()), c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Stars (1-5):"), c);
        c.gridx = 1;
        form.add(starsBox, c);

        c.gridx = 0;
        c.gridy = 2;
        c.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Note (optional):"), c);
        c.gridx = 1;
        form.add(new JScrollPane(noteArea), c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(submitButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        submitButton.addActionListener(this);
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

        if (e.getSource() == submitButton) {
            int stars = (Integer) starsBox.getSelectedItem();
            String note = noteArea.getText().trim();

            Rating rating = patient.rateDoctor(doctor, stars, note);
            if (rating == null) {
                JOptionPane.showMessageDialog(this, "Could not add the rating.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            frame.saveData();

            JOptionPane.showMessageDialog(this, "Thank you for your rating!");
            dispose();
        }
    }
}