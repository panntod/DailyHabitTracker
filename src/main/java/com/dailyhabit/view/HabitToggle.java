package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Habit;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.time.LocalDate;

/**
 * Logika bersama "selesaikan / batalkan" habit hari ini, dipakai Dashboard dan Habit Hari Ini.
 * Penyelesaian ganda ditolak oleh service; undo meminta konfirmasi lebih dulu.
 */
final class HabitToggle {
    private HabitToggle() {}

    static void toggle(Component parent, HabitController controller, Habit habit, Runnable onDone) {
        LocalDate today = LocalDate.now();
        if (habit.isCompletedToday()) {
            int confirm = JOptionPane.showConfirmDialog(parent,
                    "Batalkan penyelesaian habit '" + habit.getNamaHabit() + "' hari ini?",
                    "Konfirmasi Undo", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            controller.undoCompletion(habit.getIdHabit(), today,
                    () -> SwingUtilities.invokeLater(onDone),
                    error -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(parent, error, "Error", JOptionPane.ERROR_MESSAGE)));
        } else {
            controller.completeHabit(habit.getIdHabit(), today,
                    () -> SwingUtilities.invokeLater(onDone),
                    error -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(parent, error, "Informasi", JOptionPane.WARNING_MESSAGE)));
        }
    }
}
