package GUIs;

import Models.Doctor;
import Models.Patient;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

public class DoctorBrowserPanel extends BasePanel {

    private JTable doctorTable;
    private TableModelAdapter<Doctor> tableModel;
    private JTextField minRatingField;
    private JButton searchButton;
    private JButton showAllButton;
    private JButton registerButton;
    private JButton viewRatingsButton;
    private JButton rateButton;
    private JButton backButton;

    public DoctorBrowserPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ----- Search bar (top) -----
        minRatingField = new JTextField(5);
        minRatingField.addActionListener(this); // Enter searches too
        searchButton = new JButton("Search");
        searchButton.addActionListener(this);
        showAllButton = new JButton("Show All");
        showAllButton.addActionListener(this);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Doctors    Minimum rating (1-5):"));
        searchPanel.add(minRatingField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        add(searchPanel, BorderLayout.NORTH);

        // ----- Doctor table (center) -----
        tableModel = new TableModelAdapter<>(
                new String[] {"Name", "Email", "Phone", "Average Rating", "Registered"},
                d -> new Object[] {
                        d.getName(), d.getEmail(), d.getPhoneNumber(), formatRating(d),
                        isRegistered(d) ? "Yes" : "No"
                });
        doctorTable = new JTable(tableModel);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(doctorTable), BorderLayout.CENTER);

        // ----- Buttons (bottom) -----
        registerButton = new JButton("Register");
        registerButton.addActionListener(this);
        viewRatingsButton = new JButton("View Ratings");
        viewRatingsButton.addActionListener(this);
        rateButton = new JButton("Rate Doctor");
        rateButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(registerButton);
        buttonPanel.add(viewRatingsButton);
        buttonPanel.add(rateButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        minRatingField.setText("");
        loadDoctors(facade.getDoctors());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backButton) {
            frame.showScreen(MainFrame.HOME);
        } else if (source == showAllButton) {
            refresh();
        } else if (source == searchButton || source == minRatingField) {
            searchByRating();
        } else if (source == registerButton) {
            registerWithSelectedDoctor();
        } else if (source == viewRatingsButton) {
            Doctor doctor = getSelectedDoctor();
            if (doctor == null) {
                JOptionPane.showMessageDialog(this, "Please select a doctor");
                return;
            }
            new ViewRatingsDialog(frame, doctor).setVisible(true);
        } else if (source == rateButton) {
            Doctor doctor = getSelectedDoctor();
            Patient patient = facade.getCurrentPatient();
            if (doctor == null || patient == null) {
                JOptionPane.showMessageDialog(this, "Please select a doctor");
                return;
            }
            if (!patient.isRegisteredWith(doctor)) {
                JOptionPane.showMessageDialog(this,
                        "You can only rate doctors you are registered with");
                return;
            }
            new AddRatingDialog(frame, doctor, patient).setVisible(true);
            tableModel.refreshAll(); // so the new average shows
        }
    }

    private void searchByRating() {
        double minRating;
        try {
            minRating = Double.parseDouble(minRatingField.getText().trim());
        } catch (NumberFormatException ex) {
            minRating = -1;
        }
        if (minRating < 1 || minRating > 5) {
            JOptionPane.showMessageDialog(this, "Enter a rating from 1 to 5",
                    "Invalid rating", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<Doctor> results = facade.searchDoctorsByRating(minRating);
        loadDoctors(results);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No doctors found");
        }
    }

    private void registerWithSelectedDoctor() {
        Doctor doctor = getSelectedDoctor();
        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor",
                    "No doctor selected", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Patient patient = facade.getCurrentPatient();
        if (patient == null) {
            return;
        }
        if (patient.isRegisteredWith(doctor)) {
            JOptionPane.showMessageDialog(this, "You are already registered with this doctor",
                    "Already registered", JOptionPane.ERROR_MESSAGE);
            return;
        }

        facade.registerWithDoctor(patient, doctor);
        tableModel.refreshRow(doctorTable.getSelectedRow()); // "Registered" now shows Yes
        JOptionPane.showMessageDialog(this, "Successfully registered with doctor");
    }

    private void loadDoctors(ArrayList<Doctor> doctors) {
        tableModel.setItems(doctors);
    }

    private Doctor getSelectedDoctor() {
        return tableModel.getItemAt(doctorTable.getSelectedRow());
    }

    private String formatRating(Doctor doctor) {
        if (doctor.getRatings().isEmpty()) {
            return "No ratings";
        }
        return String.format("%.1f (%d)", doctor.getAverageRating(), doctor.getRatings().size());
    }

    private boolean isRegistered(Doctor doctor) {
        Patient patient = facade.getCurrentPatient();
        return patient != null && patient.isRegisteredWith(doctor);
    }
}
