package com.dailyhabit.view;

import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;

public class HistoryPanel extends JPanel {

    public HistoryPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // DUMMY: baris contoh untuk pratinjau tampilan. Ganti dengan data dari controller.
        Object[][] rows = {
            {"1", "Baca Buku", "Academic", "DAILY", "29-11-2026", "Selesai"},
            {"2", "Minum Air", "Health", "DAILY", "29-11-2026", "Selesai"},
            {"3", "Gym Workout", "Health", "WEEKLY", "28-11-2026", "Selesai"},
            {"4", "Belajar Java", "Productivity", "DAILY", "27-11-2026", "Selesai"},
            {"5", "Meditasi", "Personal", "DAILY", "26-11-2026", "Selesai"}
        };
        JTable table = StyledTable.create(new String[]{"No", "Nama Habit", "Kategori", "Tipe", "Tanggal Selesai", "Status"}, rows, 5);
        add(StyledTable.card("Riwayat Aktivitas", table), BorderLayout.CENTER);
        // TODO: filter kategori dan rentang tanggal + tombol Reset
    }
}
