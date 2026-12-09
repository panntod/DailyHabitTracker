package com.dailyhabit.view;

import com.dailyhabit.model.Habit;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Urutan tampil daftar habit hari ini: yang belum selesai di atas, yang selesai di bawah.
 * Setelah ada yang diselesaikan atau dibatalkan, urutan ditahan sebentar supaya perubahan tombolnya
 * terlihat lebih dulu (kartu "Selesai" abu-abu masih di tempatnya), lalu daftar dirapikan ulang otomatis.
 * Dipakai bersama oleh halaman Habit Hari Ini dan Dashboard.
 */
final class HabitOrdering {
    /** Lama kartu bertahan di posisinya sebelum pindah. */
    private static final int SETTLE_DELAY_MS = 1000;

    private List<Integer> displayOrder = new ArrayList<>();
    private boolean keepOrder;
    private Timer settleTimer;

    /** Mengurutkan habit untuk ditampilkan dan mengingat urutannya (dipakai saat fase "tahan"). */
    List<Habit> arrange(List<Habit> habits) {
        List<Habit> ordered = new ArrayList<>(habits);
        if (keepOrder) {
            Map<Integer, Integer> position = new HashMap<>();
            for (int i = 0; i < displayOrder.size(); i++) position.put(displayOrder.get(i), i);
            ordered.sort(Comparator.comparingInt(h -> position.getOrDefault(h.getIdHabit(), Integer.MAX_VALUE)));
        } else {
            ordered.sort(Comparator.comparing(Habit::isCompletedToday));   // false (belum) dulu; sort stabil
        }
        displayOrder = new ArrayList<>();
        for (Habit h : ordered) displayOrder.add(h.getIdHabit());
        return ordered;
    }

    /** Tahan urutan sekarang, lalu setelah jeda lepas dan panggil {@code rerender} untuk menggambar ulang terurut. */
    void holdThenSettle(Runnable rerender) {
        keepOrder = true;
        if (settleTimer != null) settleTimer.stop();
        settleTimer = new Timer(SETTLE_DELAY_MS, e -> {
            keepOrder = false;
            rerender.run();
        });
        settleTimer.setRepeats(false);
        settleTimer.start();
    }
}
