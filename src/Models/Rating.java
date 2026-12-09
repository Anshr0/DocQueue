package Models;

import java.io.Serializable;
public class Rating implements Serializable {
    private static final long serialVersionUID = 1L;

    private int stars;
    private String note;
    private Patient patient;
    private Doctor doctor;

    public Rating(int stars, String note, Patient patient, Doctor doctor) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5.");
        }
        this.stars = stars;
        this.note = (note == null) ? "" : note.trim();
        this.patient = patient;
        this.doctor = doctor;
    }

    public int getStars() {
        return stars;
    }

    public String getNote() {
        return note;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    // Used by ViewRatingsDialog's JList<Rating>
    @Override
    public String toString() {
        String text = stars + "/5 by " + patient.getName();
        if (!note.isEmpty()) {
            text += ": " + note;
        }
        return text;
    }
}