package tyreshop.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;


public final class Date implements Serializable, Comparable<Date> {
    private static final long serialVersionUID = 1L;

    private final int day;
    private final int month;
    private final int year;

    public Date(int day, int month, int year) {
        if (year < 1900 || year > 2100 || month < 1 || month > 12
                || day < 1 || day > daysInMonth(month, year)) {
            throw new IllegalArgumentException("Invalid date: " + day + "/" + month + "/" + year);
        }
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    public static int daysInMonth(int month, int year) {
        switch (month) {
            case 2: return isLeapYear(year) ? 29 : 28;
            case 4: case 6: case 9: case 11: return 30;
            default: return 31;
        }
    }

    public static Date today() {
        LocalDate now = LocalDate.now();
        return new Date(now.getDayOfMonth(), now.getMonthValue(), now.getYear());
    }

    public int getDay() { return day; }
    public int getMonth() { return month; }
    public int getYear() { return year; }

    public boolean isAfter(Date other) { return compareTo(other) > 0; }

    @Override
    public int compareTo(Date o) {
        if (year != o.year) return Integer.compare(year, o.year);
        if (month != o.month) return Integer.compare(month, o.month);
        return Integer.compare(day, o.day);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Date && compareTo((Date) o) == 0;
    }

    @Override
    public int hashCode() { return Objects.hash(day, month, year); }

    @Override
    public String toString() { return String.format("%04d-%02d-%02d", year, month, day); }
}
