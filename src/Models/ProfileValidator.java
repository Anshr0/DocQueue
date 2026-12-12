package Models;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Checks the profile fields (name, date of birth, phone number, email).
// Used both when a profile is created and when it is edited.
public final class ProfileValidator {

    private ProfileValidator() {
    }

    // Returns an error message, or null if every field is valid.
    public static String validate(String name, String dobText, String phoneNumber, String email) {
        if (isBlank(name) || isBlank(dobText) || isBlank(phoneNumber) || isBlank(email)) {
            return "Fill in all fields.";
        }

        LocalDate dob;
        try {
            dob = LocalDate.parse(dobText.trim());
        } catch (DateTimeParseException ex) {
            return "Enter the date of birth as YYYY-MM-DD.";
        }
        if (dob.isAfter(LocalDate.now())) {
            return "Date of birth can't be in the future.";
        }

        String digits = phoneNumber.trim().replaceAll("[\\s().-]", "");
        if (!digits.matches("\\d{10}")) {
            return "Phone number must be 10 digits.";
        }

        if (!email.contains("@")) {
            return "Enter a valid email address.";
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
