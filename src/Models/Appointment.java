package Models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String BOOKED = "Booked";
    public static final String CANCELLED = "Cancelled";

    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private String status;

    public Appointment(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.status = BOOKED;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getStatus() {
        return status;
    }

    public void cancel() {
        status = CANCELLED;
    }

    public boolean isCancelled() {
        return CANCELLED.equals(status);
    }

    // Used when an Appointment is shown in a JList (e.g. AppointmentPanel's appointmentList)
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE yyyy-MM-dd HH:mm");
        return dateTime.format(formatter) + " with Dr. " + doctor.getName() + " (" + status + ")";
    }
}
