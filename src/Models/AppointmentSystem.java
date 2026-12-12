package Models;

import java.io.Serializable;
import java.util.ArrayList;

public class AppointmentSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Doctor> doctors;
    private ArrayList<Patient> patients;
    private transient Person currentUser; // not saved: each run starts logged out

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

    // Adds a Person made by PersonFactory to the matching list
    public void addPerson(Person person) {
        if (person instanceof Doctor) {
            addDoctor((Doctor) person);
        } else if (person instanceof Patient) {
            addPatient((Patient) person);
        }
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
