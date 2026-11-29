package com.dailyhabit.view;

import com.dailyhabit.model.User;
import com.dailyhabit.view.components.HeaderPanel;
import com.dailyhabit.view.components.ProgressCard;
import com.dailyhabit.view.components.Sidebar;
import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;

/** Frame utama: Sidebar + header + konten berganti via CardLayout. */
public class DashboardFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public DashboardFrame(User user) {
        setTitle("Daily Habit Tracker");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // halaman Dashboard: kartu metrik cepat + tabel habit hari ini
        JPanel dashboard = new JPanel(new BorderLayout(0, 20));
        dashboard.setBackground(Theme.BG);
        dashboard.setBorder(new EmptyBorder(20, 20, 20, 20));

        // DUMMY: nilai contoh untuk pratinjau. TODO: isi dari ProgressController
        JPanel metrics = new JPanel(new GridLayout(1, 4, 18, 0));
        metrics.setOpaque(false);
        metrics.add(new ProgressCard("Total Habit Aktif", "5", "Habit dalam daftar", Theme.CARD_SCHEMES[0]));
        metrics.add(new ProgressCard("Selesai Hari Ini", "3", "Dari 5 habit", Theme.CARD_SCHEMES[1]));
        metrics.add(new ProgressCard("Belum Selesai", "2", "Masih perlu dikerjakan", Theme.CARD_SCHEMES[2]));
        metrics.add(new ProgressCard("Progres Harian", "60%", "Kepatuhan target harian", Theme.CARD_SCHEMES[3]));

        // DUMMY: baris contoh. TODO: isi dari HabitController.todayHabits()
        Object[][] rows = {
            {"Baca Buku", "Academic", "DAILY", "100%", "Selesai"},
            {"Minum Air", "Health", "DAILY", "62%", "Belum"},
            {"Gym Workout", "Health", "WEEKLY", "50%", "Belum"},
            {"Belajar Java", "Productivity", "DAILY", "100%", "Selesai"},
            {"Meditasi", "Personal", "DAILY", "0%", "Terlewat"}
        };
        dashboard.add(metrics, BorderLayout.NORTH);
        dashboard.add(StyledTable.card("Habit Hari Ini", StyledTable.create(
                new String[]{"Habit", "Kategori", "Tipe", "Progres", "Status"}, rows, 4)), BorderLayout.CENTER);

        content.setBackground(Theme.BG);
        content.add(dashboard, "dashboard");
        content.add(new DailyHabitPanel(), "daily");
        content.add(new ManageHabitPanel(), "manage");
        content.add(new HistoryPanel(), "history");
        content.add(new StatisticsPanel(), "stats");

        JPanel right = new JPanel(new BorderLayout());
        right.add(new HeaderPanel(user.getName()), BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);

        add(new Sidebar(user.getName(), name -> cards.show(content, name)), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }
}
