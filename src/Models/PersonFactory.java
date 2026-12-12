package Models;

import java.time.LocalDate;

// Factory pattern: the one place that decides which kind of Person to create.
// Callers ask for a role by name instead of calling the Doctor/Patient constructors,
// so adding a new role only means changing this class.
public final class PersonFactory {
    public static final String PATIENT = "Patient";
    public static final String DOCTOR = "Doctor";

    private PersonFactory() {
    }

    // The roles a profile can be created with (Patient first, so it is the default choice)
    public static String[] getRoles() {
        return new String[] {PATIENT, DOCTOR};
    }

    public static Person createPerson(String role, String name, LocalDate dateOfBirth,
            String phoneNumber, String email) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        switch (role) {
            case DOCTOR:
                return new Doctor(name, dateOfBirth, phoneNumber, email);
            case PATIENT:
                return new Patient(name, dateOfBirth, phoneNumber, email);
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
}
