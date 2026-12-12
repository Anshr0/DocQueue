package Models;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

// The clinic's schedule rules in one place: Monday to Saturday, 9:00 to 17:00,
// 60-minute appointments (so the last appointment starts at 16:00).
public final class WorkingHours {
    public static final int OPEN_HOUR = 9;
    public static final int LAST_START_HOUR = 16;

    private WorkingHours() {
    }

    public static boolean isWorkingDay(LocalDate date) {
        return date != null && date.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    // True if the time is exactly on the hour, on a working day, within working hours
    public static boolean isWorkingSlot(LocalDateTime dateTime) {
        if (dateTime == null || !isWorkingDay(dateTime.toLocalDate())) {
            return false;
        }
        if (dateTime.getMinute() != 0 || dateTime.getSecond() != 0 || dateTime.getNano() != 0) {
            return false;
        }
        return dateTime.getHour() >= OPEN_HOUR && dateTime.getHour() <= LAST_START_HOUR;
    }
}
