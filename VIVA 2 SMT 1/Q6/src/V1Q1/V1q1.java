package V1Q1;

import java.util.Scanner;

public class V1q1 {
    static final String[] MONTH_NAMES = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    static final String[] DAY_NAMES = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    static Scanner sc = new Scanner(System.in);

    // ===================== REQUIRED METHODS =====================

    // 1. Leap year check
    static boolean isLeapYear(int year) {
        if (year % 400 == 0) return true;
        if (year % 100 == 0) return false;
        return year % 4 == 0;
    }

    // 2. Number of days in a month
    static int daysInMonth(int month, int year) {
        switch (month) {
            case 4: case 6: case 9: case 11:
                return 30;
            case 2:
                return isLeapYear(year) ? 29 : 28;
            default:
                return 31;
        }
    }

    // 3. Validate a date
    static boolean isValidDate(int day, int month, int year) {
        if (year < 1901 || year > 2100) return false;
        if (month < 1 || month > 12) return false;
        return day >= 1 && day <= daysInMonth(month, year);
    }

    // 4. Days since 1 January 1900 (which is day 0)
    static int daysSince1900(int day, int month, int year) {
        int days = 0;
        for (int y = 1900; y < year; y++) {
            days += isLeapYear(y) ? 366 : 365;
        }
        for (int m = 1; m < month; m++) {
            days += daysInMonth(m, year);
        }
        days += day - 1;
        return days;
    }

    // 5. Convert a day number back to {day, month, year}
    static int[] dateFromDays(int days) {
        int year = 1900;
        while (true) {
            int daysInYear = isLeapYear(year) ? 366 : 365;
            if (days >= daysInYear) {
                days -= daysInYear;
                year++;
            } else {
                break;
            }
        }
        int month = 1;
        while (days >= daysInMonth(month, year)) {
            days -= daysInMonth(month, year);
            month++;
        }
        int day = days + 1;
        return new int[] { day, month, year };
    }

    // 6. Weekday name (day 0 = Monday)
    static String dayName(int days) {
        int index = ((days % 7) + 7) % 7;
        return DAY_NAMES[index];
    }

    // 7. Parse "HH:MM" -> minutes since midnight, or -1 if invalid
    static int parseTime(String t) {
        if (t == null || t.length() != 5 || t.charAt(2) != ':') return -1;
        char h1 = t.charAt(0), h2 = t.charAt(1), m1 = t.charAt(3), m2 = t.charAt(4);
        if (!isDigit(h1) || !isDigit(h2) || !isDigit(m1) || !isDigit(m2)) return -1;
        int hours = (h1 - '0') * 10 + (h2 - '0');
        int minutes = (m1 - '0') * 10 + (m2 - '0');
        if (hours > 23 || minutes > 59) return -1;
        return hours * 60 + minutes;
    }

    // 8. Format minutes since midnight as "HH:MM"
    static String formatTime(int minutes) {
        return twoDigits(minutes / 60) + ":" + twoDigits(minutes % 60);
    }

    // 9. Format UTC offset, e.g. "UTC+8", "UTC-5", "UTC+0"
    static String formatOffset(int offset) {
        if (offset < 0) return "UTC" + offset;   // already contains '-'
        return "UTC+" + offset;
    }

    // ===================== HELPER METHODS =====================

    static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    static String twoDigits(int n) {
        return (n < 10 ? "0" : "") + n;
    }

    // Reads a whole number; returns Integer.MIN_VALUE if the input is not a number
    static int readInt(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return Integer.MIN_VALUE;
        }
    }

    static int readInRange(String prompt, int min, int max, String errorMsg) {
        while (true) {
            int value = readInt(prompt);
            if (value != Integer.MIN_VALUE && value >= min && value <= max) {
                return value;
            }
            System.out.println(errorMsg);
        }
    }

    static int readDay(int month, int year) {
        while (true) {
            int day = readInt("Enter departure day: ");
            if (day != Integer.MIN_VALUE && isValidDate(day, month, year)) {
                return day;
            }
            System.out.println("Invalid day for " + MONTH_NAMES[month - 1] + " " + year);
        }
    }

    static int readTime() {
        while (true) {
            System.out.print("Enter departure time (HH:MM): ");
            int minutes = parseTime(sc.nextLine().trim());
            if (minutes != -1) return minutes;
            System.out.println("Invalid time. Use HH:MM (24-hour)");
        }
    }

    // Builds e.g. "Thursday, 31 December 2026, 22:30 (UTC+8)"
    static String describe(int days, int minutesOfDay, int offset) {
        int[] date = dateFromDays(days);
        return dayName(days) + ", " + twoDigits(date[0]) + " "
                + MONTH_NAMES[date[1] - 1] + " " + date[2] + ", "
                + formatTime(minutesOfDay) + " (" + formatOffset(offset) + ")";
    }

    // ===================== MAIN =====================

    public static void main(String[] args) {
        int month = readInRange("Enter departure month (1-12): ", 1, 12,
                "Please enter a number between 1 and 12");
        int year = readInRange("Enter departure year (1901-2100): ", 1901, 2100,
                "Please enter a year between 1901 and 2100");
        int day = readDay(month, year);
        int depMinutes = readTime();
        int flightHours = readInRange("Enter flight hours (0-48): ", 0, 48,
                "Please enter a number between 0 and 48");
        int flightMinutes = readInRange("Enter flight minutes (0-59): ", 0, 59,
                "Please enter a number between 0 and 59");
        int depOffset = readInRange("Enter departure UTC offset (-12 to 14): ", -12, 14,
                "Please enter a number between -12 and 14");
        int arrOffset = readInRange("Enter arrival UTC offset (-12 to 14): ", -12, 14,
                "Please enter a number between -12 and 14");

        // Departure as total minutes since 1 Jan 1900
        int depDays = daysSince1900(day, month, year);
        int flightTotal = flightHours * 60 + flightMinutes;
        int offsetChange = (arrOffset - depOffset) * 60;

        int totalMinutes = depDays * 1440 + depMinutes + flightTotal + offsetChange;

        // Convert back (floor division handles going to an earlier day)
        int arrDays = Math.floorDiv(totalMinutes, 1440);
        int arrMinutes = Math.floorMod(totalMinutes, 1440);

        System.out.println("Departure: " + describe(depDays, depMinutes, depOffset));
        System.out.println("Flight time: " + flightHours + "h " + flightMinutes + "m");
        System.out.println("Arrival: " + describe(arrDays, arrMinutes, arrOffset));

        int diff = arrDays - depDays;
        if (diff == 0) {
            System.out.println("Arrival is on the same calendar date.");
        } else if (diff > 0) {
            System.out.println("Arrival is " + diff + " calendar day(s) later.");
        } else {
            System.out.println("Arrival is " + (-diff) + " calendar day(s) earlier.");
        }
    }
}

