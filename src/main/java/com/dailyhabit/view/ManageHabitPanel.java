package com.dailyhabit.view;

import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;

public class ManageHabitPanel extends JPanel {

    public ManageHabitPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // DUMMY: baris contoh untuk pratinjau tampilan. Ganti dengan data dari controller.
        Object[][] rows = {
            {"Baca Buku", "30 menit", "Academic", "DAILY", "1"},
            {"Gym Workout", "4 sesi", "Health", "WEEKLY", "4"},
            {"Minum Air", "8 gelas", "Health", "DAILY", "8"},
            {"Belajar Java", "1 jam", "Productivity", "DAILY", "1"},
            {"Meditasi", "10 menit", "Personal", "DAILY", "1"}
        };
        JTable table = StyledTable.create(new String[]{"Nama Habit", "Deskripsi", "Kategori", "Tipe", "Target"}, rows, -1);
        add(StyledTable.card("Kelola Habit", table), BorderLayout.CENTER);
        // TODO: tombol tambah/edit/hapus + kolom pencarian real-time
    }
}
