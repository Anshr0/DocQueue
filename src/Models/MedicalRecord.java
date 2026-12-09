package Models;

import java.io.Serializable;
import java.time.LocalDate;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate date;
    private String diagnosis;
    private String notes;
    private Doctor doctor;
    private Patient patient;

    public MedicalRecord(LocalDate date, String diagnosis, String notes, Doctor doctor, Patient patient) {
        this.date = date;
        this.diagnosis = diagnosis;
        this.notes = (notes == null) ? "" : notes.trim();
        this.doctor = doctor;
        this.patient = patient;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = (notes == null) ? "" : notes.trim();
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    // Used by Doctor.editMedicalRecord() to enforce "doctors can only edit their own records"
    public boolean isCreatedBy(Doctor doctor) {
        return this.doctor == doctor;
    }
}
