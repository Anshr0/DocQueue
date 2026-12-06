package Models;

import java.util.ArrayList;

public class AppointmentSystem {
    private ArrayList<Doctor> doctors;
    private ArrayList<Patient> patients;
    private Person currentUser;

    public AppointmentSystem() {
        this.doctors = new ArrayList<>();
        this.patients = new ArrayList<>();
        this.currentUser = null;
    }

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public ArrayList<Doctor> getDoctors() {
        return doctors;
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }

    public ArrayList<Doctor> searchDoctorsByRating(double minRating) {
        ArrayList<Doctor> results = new ArrayList<>();
        for (Doctor doctor : doctors) {
            if (doctor.getAverageRating() >= minRating) {
                results.add(doctor);
            }
        }
        return results;
    }

    public Person getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Person user) {
        currentUser = user;
    }
}
