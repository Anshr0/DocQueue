package Models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;

    private ArrayList<Doctor> registeredDoctors;
    private ArrayList<Appointment> appointments;
    private ArrayList<MedicalRecord> medicalHistory;

    public Patient(String name, LocalDate dateOfBirth, String phoneNumber, String email) {
        super(name, dateOfBirth, phoneNumber, email);
        this.registeredDoctors = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.medicalHistory = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public ArrayList<Doctor> getRegisteredDoctors() {
        return registeredDoctors;
    }

    public void registerWithDoctor(Doctor doctor) {
        if (doctor == null || isRegisteredWith(doctor)) {
            return;
        }
        registeredDoctors.add(doctor);
        doctor.addPatient(this);
    }

    public boolean isRegisteredWith(Doctor doctor) {
        return registeredDoctors.contains(doctor);
    }

    public ArrayList<Appointment> getAppointments() {
        return appointments;
    }

    // Returns the new appointment, or null if the doctor is not available at that time
    public Appointment bookAppointment(Doctor doctor, LocalDateTime dateTime) {
        if (!doctor.isAvailable(dateTime)) {
            return null;
        }
        Appointment appointment = new Appointment(this, doctor, dateTime);
        appointments.add(appointment);
        doctor.addAppointment(appointment);
        return appointment;
    }

    public void cancelAppointment(Appointment appointment) {
        appointment.cancel();
        appointment.getDoctor().removeAppointment(appointment);
        appointments.remove(appointment);
    }

    // Returns the new appointment, or null if the new time is unavailable
    // (in which case the original appointment is kept)
    public Appointment rescheduleAppointment(Appointment appointment, LocalDateTime newDateTime) {
        Doctor doctor = appointment.getDoctor();
        if (!doctor.isAvailable(newDateTime)) {
            return null;
        }
        cancelAppointment(appointment);
        return bookAppointment(doctor, newDateTime);
    }

    public Rating rateDoctor(Doctor doctor, int stars, String note) {
        Rating rating = new Rating(stars, note, this, doctor);
        doctor.addRating(rating);
        return rating;
    }

    public ArrayList<MedicalRecord> getMedicalHistory() {
        return medicalHistory;
    }

    public void addMedicalRecord(MedicalRecord record) {
        medicalHistory.add(record);
    }
}
