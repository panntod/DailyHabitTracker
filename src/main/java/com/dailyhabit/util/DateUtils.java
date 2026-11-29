package com.dailyhabit.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

public final class DateUtils {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtils() {}

    public static String formatLong(LocalDate d) { return d.format(LONG_DATE); }
    public static String formatShort(LocalDate d) { return d.format(SHORT_DATE); }

    public static LocalDate startOfWeek(LocalDate d) {
        return d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDate endOfWeek(LocalDate d) {
        return d.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    public static LocalDate startOfMonth(LocalDate d) { return d.withDayOfMonth(1); }
    public static LocalDate endOfMonth(LocalDate d) { return d.with(TemporalAdjusters.lastDayOfMonth()); }
}
