package Models;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Doctor extends Person {
    private static final long serialVersionUID = 1L;

    private ArrayList<Patient> patients;
    private ArrayList<Appointment> appointments;
    private ArrayList<Rating> ratings;

    public Doctor(String name, LocalDate dateOfBirth, String phoneNumber, String email) {
        super(name, dateOfBirth, phoneNumber, email);
        this.patients = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.ratings = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    // ---------- Patients ----------

    public ArrayList<Patient> getPatients() {
        return patients;
    }

    // Only updates this doctor's list. Patient.registerWithDoctor() updates the other side.
    public void addPatient(Patient patient) {
        if (patient != null && !patients.contains(patient)) {
            patients.add(patient);
        }
    }

    public ArrayList<Patient> searchPatients(String name) {
        ArrayList<Patient> results = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            results.addAll(patients);
            return results;
        }
        String query = name.trim().toLowerCase();
        for (Patient p : patients) {
            if (p.getName().toLowerCase().contains(query)) {
                results.add(p);
            }
        }
        return results;
    }

    // ---------- Appointments ----------

    // Works Monday to Saturday, 9:00 to 17:00, 60-minute appointments (last one starts at 16:00)
    public boolean isAvailable(LocalDateTime dateTime) {
        if (dateTime == null || dateTime.isBefore(LocalDateTime.now())) {
            return false;
        }
        if (dateTime.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return false;
        }
        if (dateTime.getMinute() != 0 || dateTime.getSecond() != 0 || dateTime.getNano() != 0) {
            return false;
        }
        if (dateTime.getHour() < 9 || dateTime.getHour() > 16) {
            return false;
        }

        for (Appointment a : appointments) {
            if (a.getDateTime().equals(dateTime)
                    && !"CANCELLED".equalsIgnoreCase(a.getStatus())) {
                return false;
            }
        }
        return true;
    }

    public ArrayList<LocalDateTime> getAvailableTimes(LocalDate date) {
        ArrayList<LocalDateTime> times = new ArrayList<>();
        if (date == null) {
            return times;
        }
        for (int hour = 9; hour <= 16; hour++) {
            LocalDateTime candidate = date.atTime(hour, 0);
            if (isAvailable(candidate)) {
                times.add(candidate);
            }
        }
        return times;
    }

    public void addAppointment(Appointment appointment) {
        if (appointment != null && !appointments.contains(appointment)) {
            appointments.add(appointment);
        }
    }

    public void removeAppointment(Appointment appointment) {
        appointments.remove(appointment);
    }

    // ---------- Medical records ----------

    // Returns the new record, or null if the patient is not registered with this doctor.
    public MedicalRecord createMedicalRecord(Patient patient, String diagnosis, String notes) {
        if (patient == null || !patient.isRegisteredWith(this)) {
            return null;
        }
        MedicalRecord record = new MedicalRecord(LocalDate.now(), diagnosis, notes, this, patient);
        patient.addMedicalRecord(record);
        return record;
    }

    // A doctor can only edit records they created.
    public boolean editMedicalRecord(MedicalRecord record, String diagnosis, String notes) {
        if (record == null || !record.isCreatedBy(this)) {
            return false;
        }
        record.setDiagnosis(diagnosis);
        record.setNotes(notes);
        return true;
    }

    // ---------- Ratings ----------

    public ArrayList<Rating> getRatings() {
        return ratings;
    }

    public void addRating(Rating rating) {
        if (rating != null) {
            ratings.add(rating);
        }
    }

    public double getAverageRating() {
        if (ratings.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (Rating r : ratings) {
            total += r.getStars();
        }
        return (double) total / ratings.size();
    }
}