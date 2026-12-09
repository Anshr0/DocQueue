package Models;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String email;

    public Person(String name, LocalDate dateOfBirth, String phoneNumber, String email) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void updateProfile(String name, LocalDate dateOfBirth, String phoneNumber, String email) {
        setName(name);
        setDateOfBirth(dateOfBirth);
        setPhoneNumber(phoneNumber);
        setEmail(email);
    }

    // Implemented by Doctor and Patient, returns "Doctor" or "Patient"
    public abstract String getRole();

    // Used when a Person is shown in a JList (e.g. StartPanel's userList)
    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}
