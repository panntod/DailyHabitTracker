package com.dailyhabit.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * Hitung streak (hari berturut-turut ada habit yang diselesaikan).
 * Logika murni tanpa database, jadi mudah di-unit-test.
 */
public final class StreakCalculator {
    private StreakCalculator() {}

    /** Streak yang sedang berjalan: sampai hari ini, atau sampai kemarin jika hari ini belum ada yang selesai. */
    public static int currentStreak(List<LocalDate> dates, LocalDate today) {
        List<LocalDate> sorted = new ArrayList<>(dates);
        Collections.sort(sorted, Collections.reverseOrder());
        LocalDate expected = sorted.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        for (LocalDate d : sorted) {
            if (d.equals(expected)) {
                streak++;
                expected = expected.minusDays(1);
            } else if (d.isBefore(expected)) {
                break;
            }
        }
        return streak;
    }

    /** Streak terpanjang sepanjang riwayat. */
    public static int longestStreak(List<LocalDate> dates) {
        List<LocalDate> sorted = new ArrayList<>(new TreeSet<>(dates));
        int best = 0, run = 0;
        LocalDate prev = null;
        for (LocalDate d : sorted) {
            run = (prev != null && prev.plusDays(1).equals(d)) ? run + 1 : 1;
            best = Math.max(best, run);
            prev = d;
        }
        return best;
    }
}
