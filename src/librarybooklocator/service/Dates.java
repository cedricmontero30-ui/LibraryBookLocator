package librarybooklocator.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Dates {

    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    private Dates() {
    }

    public static String format(LocalDate date) {
        return date == null ? "" : LONG.format(date);
    }

    public static String formatShort(LocalDate date) {
        return date == null ? "" : SHORT.format(date);
    }

    public static String money(double pesos) {
        return String.format(Locale.ENGLISH, "\u20b1%,.2f", pesos);
    }
}
