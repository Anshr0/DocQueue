package Services;

import Data.DataStore;
import Models.Appointment;
import Models.AppointmentSystem;
import Models.Doctor;
import Models.MedicalRecord;
import Models.Patient;
import Models.Person;
import Models.PersonFactory;
import Models.ProfileValidator;
import Models.Rating;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Facade pattern: the single entry point the GUI uses for every use case.
// It hides the model classes' wiring, the logged-in session, and saving to disk:
// every method that changes data saves it automatically, so screens never save by themselves.
public class DocQueueFacade {
    private final AppointmentSystem system;

    public DocQueueFacade(AppointmentSystem system) {
        this.system = system;
    }

    // ---------- Session ----------

    public void login(Person user) {
        system.setCurrentUser(user);
    }

    public void logout() {
        system.setCurrentUser(null);
    }

    public Person getCurrentUser() {
        return system.getCurrentUser();
    }

    // The logged-in patient, or null if nobody or a doctor is logged in
    public Patient getCurrentPatient() {
        Person user = system.getCurrentUser();
        return (user instanceof Patient) ? (Patient) user : null;
    }

    // The logged-in doctor, or null if nobody or a patient is logged in
    public Doctor getCurrentDoctor() {
        Person user = system.getCurrentUser();
        return (user instanceof Doctor) ? (Doctor) user : null;
    }

    // ---------- Profiles ----------

    // All doctors followed by all patients
    public ArrayList<Person> getAllUsers() {
        ArrayList<Person> users = new ArrayList<>();
        users.addAll(system.getDoctors());
        users.addAll(system.getPatients());
        return users;
    }

    // Returns null on success, otherwise a message saying what is wrong with the input.
    public String createProfile(String role, String name, String dobText, String phoneNumber,
            String email) {
        String error = ProfileValidator.validate(name, dobText, phoneNumber, email);
        if (error != null) {
            return error;
        }
        Person person = PersonFactory.createPerson(role, name.trim(),
                LocalDate.parse(dobText.trim()), phoneNumber.trim(), email.trim());
        system.addPerson(person);
        save();
        return null;
    }

    // Returns null on success, otherwise a message saying what is wrong with the input.
    public String updateProfile(Person person, String name, String dobText, String phoneNumber,
            String email) {
        String error = ProfileValidator.validate(name, dobText, phoneNumber, email);
        if (error != null) {
            return error;
        }
        person.updateProfile(name.trim(), LocalDate.parse(dobText.trim()),
                phoneNumber.trim(), email.trim());
        save();
        return null;
    }

    // ---------- Doctors ----------

    public ArrayList<Doctor> getDoctors() {
        return system.getDoctors();
    }

    public ArrayList<Doctor> searchDoctorsByRating(double minRating) {
        return system.searchDoctorsByRating(minRating);
    }

    public void registerWithDoctor(Patient patient, Doctor doctor) {
        patient.registerWithDoctor(doctor);
        save();
    }

    public Rating rateDoctor(Patient patient, Doctor doctor, int stars, String note) {
        Rating rating = patient.rateDoctor(doctor, stars, note);
        save();
        return rating;
    }

    // ---------- Patients ----------

    public ArrayList<Patient> searchPatients(Doctor doctor, String name) {
        return doctor.searchPatients(name);
    }

    // ---------- Appointments ----------

    public ArrayList<LocalDateTime> getAvailableTimes(Doctor doctor, LocalDate date) {
        return doctor.getAvailableTimes(date);
    }

    // Returns the new appointment, or null if the doctor is not available at that time
    public Appointment bookAppointment(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        Appointment appointment = patient.bookAppointment(doctor, dateTime);
        if (appointment != null) {
            save();
        }
        return appointment;
    }

    // Returns the new appointment, or null if the new time is unavailable (original is kept)
    public Appointment rescheduleAppointment(Patient patient, Appointment appointment,
            LocalDateTime newDateTime) {
        Appointment rescheduled = patient.rescheduleAppointment(appointment, newDateTime);
        if (rescheduled != null) {
            save();
        }
        return rescheduled;
    }

    public void cancelAppointment(Patient patient, Appointment appointment) {
        patient.cancelAppointment(appointment);
        save();
    }

    // ---------- Medical records ----------

    // Returns the new record, or null if the patient is not registered with this doctor
    public MedicalRecord createMedicalRecord(Doctor doctor, Patient patient, String diagnosis,
            String notes) {
        MedicalRecord record = doctor.createMedicalRecord(patient, diagnosis, notes);
        if (record != null) {
            save();
        }
        return record;
    }

    // Returns false if the doctor did not create this record
    public boolean editMedicalRecord(Doctor doctor, MedicalRecord record, String diagnosis,
            String notes) {
        boolean edited = doctor.editMedicalRecord(record, diagnosis, notes);
        if (edited) {
            save();
        }
        return edited;
    }

    // ---------- Persistence ----------

    public void save() {
        DataStore.save(system);
    }
}
