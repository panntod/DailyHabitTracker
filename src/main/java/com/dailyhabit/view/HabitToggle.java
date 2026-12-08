package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Habit;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.time.LocalDate;

/**
 * Logika bersama "selesaikan" dan "batalkan" habit hari ini, dipakai Dashboard dan Habit Hari Ini.
 * Setiap pencatatan dan pembatalan meminta konfirmasi lebih dulu.
 */
final class HabitToggle {
    private HabitToggle() {}

    /** Mencatat satu penyelesaian hari ini. */
    static void complete(Component parent, HabitController controller, Habit habit, Runnable onDone) {
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Lanjutkan menyelesaikan habit '" + habit.getNamaHabit()
                        + "'? Progress saat ini: " + habit.getCompletedCount()
                        + "/" + habit.getTarget() + ".",
                "Konfirmasi Penyelesaian", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        controller.completeHabit(habit.getIdHabit(), LocalDate.now(),
                () -> SwingUtilities.invokeLater(onDone),
                error -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent, error, "Informasi", JOptionPane.WARNING_MESSAGE)));
    }

    /** Membatalkan satu penyelesaian terakhir hari ini. Bisa diulang sampai tidak ada lagi catatan hari ini. */
    static void undo(Component parent, HabitController controller, Habit habit, Runnable onDone) {
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Batalkan satu penyelesaian terakhir habit '" + habit.getNamaHabit()
                        + "' hari ini? Progress saat ini: " + habit.getCompletedCount()
                        + "/" + habit.getTarget() + ".",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        controller.undoCompletion(habit.getIdHabit(), LocalDate.now(),
                () -> SwingUtilities.invokeLater(onDone),
                error -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent, error, "Error", JOptionPane.ERROR_MESSAGE)));
    }
}
