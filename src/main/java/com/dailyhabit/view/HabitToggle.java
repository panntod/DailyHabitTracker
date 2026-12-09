package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Habit;
import com.dailyhabit.view.components.ConfirmDialog;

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
        boolean confirmed = ConfirmDialog.confirm(parent,
                "Konfirmasi Penyelesaian",
                "Lanjutkan menyelesaikan habit '" + habit.getNamaHabit()
                        + "'?\nProgress saat ini: " + habit.getCompletedCount()
                        + "/" + habit.getTarget() + ".",
                "Ya", "Batal");
        if (!confirmed) return;
        controller.completeHabit(habit.getIdHabit(), LocalDate.now(),
                () -> SwingUtilities.invokeLater(onDone),
                error -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent, error, "Informasi", JOptionPane.WARNING_MESSAGE)));
    }

    /** Membatalkan satu penyelesaian terakhir hari ini. Bisa diulang sampai tidak ada lagi catatan hari ini. */
    static void undo(Component parent, HabitController controller, Habit habit, Runnable onDone) {
        boolean confirmed = ConfirmDialog.confirm(parent,
                "Konfirmasi Pembatalan",
                "Batalkan satu penyelesaian terakhir habit '" + habit.getNamaHabit()
                        + "' hari ini?\nProgress saat ini: " + habit.getCompletedCount()
                        + "/" + habit.getTarget() + ".",
                "Ya", "Tidak");
        if (!confirmed) return;
        controller.undoCompletion(habit.getIdHabit(), LocalDate.now(),
                () -> SwingUtilities.invokeLater(onDone),
                error -> SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent, error, "Error", JOptionPane.ERROR_MESSAGE)));
    }
}
