package GUIs;

import Models.Appointment;
import Models.Doctor;
import Models.Patient;
import Models.Person;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class AppointmentPanel extends BasePanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private JComboBox<Doctor> doctorBox;
    private JTextField dateField;
    private JComboBox<LocalDateTime> timeBox;
    private JList<Appointment> appointmentList;
    private JButton bookButton;
    private JButton cancelButton;
    private JButton rescheduleButton;
    private JButton backButton;

    // Stops doctorBox from reacting while refresh() is refilling it
    private boolean loading = false;

    public AppointmentPanel(MainFrame frame) {
        super(frame);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(new JLabel("Appointments", SwingConstants.CENTER), BorderLayout.NORTH);

        // ----- Booking form (left) -----
        doctorBox = new JComboBox<>();
        doctorBox.addActionListener(this);

        dateField = new JTextField(12);
        dateField.addActionListener(this); // pressing Enter loads the available times

        timeBox = new JComboBox<>();
        timeBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LocalDateTime) {
                    setText(((LocalDateTime) value).format(TIME_FORMAT));
                }
                return this;
            }
        });

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        formPanel.add(new JLabel("Doctor:"));
        formPanel.add(doctorBox);
        formPanel.add(new JLabel("Date (YYYY-MM-DD), press Enter:"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Available time:"));
        formPanel.add(timeBox);

        JPanel formWrapper = new JPanel(); // keeps the fields from stretching
        formWrapper.add(formPanel);
        add(formWrapper, BorderLayout.WEST);

        // ----- Current appointments (center) -----
        appointmentList = new JList<>();
        appointmentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        appointmentList.addListSelectionListener(e -> {
            // Selecting an appointment picks its doctor, ready for rescheduling
            Appointment selected = appointmentList.getSelectedValue();
            if (!e.getValueIsAdjusting() && selected != null) {
                doctorBox.setSelectedItem(selected.getDoctor());
            }
        });

        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.add(new JLabel("My appointments:"), BorderLayout.NORTH);
        listPanel.add(new JScrollPane(appointmentList), BorderLayout.CENTER);
        add(listPanel, BorderLayout.CENTER);

        // ----- Buttons (bottom) -----
        bookButton = new JButton("Book");
        bookButton.addActionListener(this);
        rescheduleButton = new JButton("Reschedule");
        rescheduleButton.addActionListener(this);
        cancelButton = new JButton("Cancel Appointment");
        cancelButton.addActionListener(this);
        backButton = new JButton("Back");
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(bookButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        Patient patient = getCurrentPatient();

        loading = true;
        doctorBox.removeAllItems();
        timeBox.removeAllItems();
        dateField.setText("");
        if (patient != null) {
            for (Doctor doctor : patient.getRegisteredDoctors()) {
                doctorBox.addItem(doctor);
            }
            appointmentList.setListData(patient.getAppointments().toArray(new Appointment[0]));
        } else {
            appointmentList.setListData(new Appointment[0]);
        }
        appointmentList.clearSelection();
        loading = false;

        if (patient != null && patient.getRegisteredDoctors().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please register with a doctor first");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backButton) {
            frame.showScreen(MainFrame.HOME);
        } else if (source == dateField) {
            loadAvailableTimes();
        } else if (source == doctorBox) {
            // A different doctor has different free times
            timeBox.removeAllItems();
            if (!loading && !dateField.getText().trim().isEmpty()) {
                loadAvailableTimes();
            }
        } else if (source == bookButton) {
            bookAppointment();
        } else if (source == rescheduleButton) {
            rescheduleAppointment();
        } else if (source == cancelButton) {
            cancelAppointment();
        }
    }

    private void loadAvailableTimes() {
        timeBox.removeAllItems();

        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            date = null;
        }
        if (date == null || date.isBefore(LocalDate.now())
                || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid date (Monday to Saturday)",
                    "Invalid date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<LocalDateTime> availableTimes = doctor.getAvailableTimes(date);
        if (availableTimes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available times on this date");
            return;
        }
        for (LocalDateTime time : availableTimes) {
            timeBox.addItem(time);
        }
    }

    private void bookAppointment() {
        Patient patient = getCurrentPatient();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        LocalDateTime dateTime = (LocalDateTime) timeBox.getSelectedItem();
        if (patient == null || doctor == null || dateTime == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor, date and time");
            return;
        }

        Appointment result = patient.bookAppointment(doctor, dateTime);
        if (result == null) {
            JOptionPane.showMessageDialog(this, "This time is no longer available",
                    "Booking failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.saveData();
        refresh();
        JOptionPane.showMessageDialog(this, "Appointment booked");
    }

    private void rescheduleAppointment() {
        Patient patient = getCurrentPatient();
        Appointment selected = appointmentList.getSelectedValue();
        LocalDateTime newDateTime = (LocalDateTime) timeBox.getSelectedItem();
        if (patient == null || selected == null || newDateTime == null) {
            JOptionPane.showMessageDialog(this, "Please select an appointment and a new time");
            return;
        }
        // The times in timeBox belong to the doctor in doctorBox, which must match the appointment
        if (doctorBox.getSelectedItem() != selected.getDoctor()) {
            JOptionPane.showMessageDialog(this,
                    "An appointment can only be rescheduled with the same doctor");
            return;
        }

        Appointment result = patient.rescheduleAppointment(selected, newDateTime);
        if (result == null) {
            JOptionPane.showMessageDialog(this,
                    "This time is no longer available. Your original appointment was kept.",
                    "Reschedule failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.saveData();
        refresh();
        JOptionPane.showMessageDialog(this, "Appointment rescheduled");
    }

    private void cancelAppointment() {
        Patient patient = getCurrentPatient();
        Appointment selected = appointmentList.getSelectedValue();
        if (patient == null || selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an appointment");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel this appointment?\n" + selected, "Cancel Appointment",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        patient.cancelAppointment(selected);
        frame.saveData();
        refresh();
        JOptionPane.showMessageDialog(this, "Appointment cancelled");
    }

    private Patient getCurrentPatient() {
        Person user = system.getCurrentUser();
        return (user instanceof Patient) ? (Patient) user : null;
    }
}
