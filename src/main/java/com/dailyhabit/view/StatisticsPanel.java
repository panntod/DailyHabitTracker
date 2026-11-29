package com.dailyhabit.view;

import com.dailyhabit.controller.ProgressController;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.ProgressCard;
import com.dailyhabit.view.components.Theme;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class StatisticsPanel extends JPanel {
    private final ProgressController progressController;

    private ProgressCard cardTotal;
    private ProgressCard cardDailyProgress;
    private ProgressCard cardWeekly;
    private ProgressCard cardMonthly;
    private ProgressCard cardStreak;
    private ProgressCard cardLongest;
    private ProgressCard cardConsistent;
    private JLabel lblStatus;

    public StatisticsPanel(ProgressController progressController) {
        this.progressController = progressController;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
    }

    private void initUI() {
        JLabel title = new JLabel("Statistik & Progres");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        lblStatus = Theme.statusLabel("Memuat data performa...");

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(lblStatus);

        CustomButton btnRefresh = new CustomButton("Refresh").compact(100);
        btnRefresh.addActionListener(e -> loadStatistics());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        cardTotal = new ProgressCard("Total Penyelesaian", "0", "Sepanjang waktu", Theme.CARD_SCHEMES[0]);
        cardDailyProgress = new ProgressCard("Progres Hari Ini", "0%", "0 dari 0 habit",
                Theme.CARD_SCHEMES[1], true);
        cardWeekly = new ProgressCard("Minggu Ini", "0", "Senin sampai Minggu", Theme.CARD_SCHEMES[2]);
        cardMonthly = new ProgressCard("Bulan Ini", "0", "Bulan berjalan", Theme.CARD_SCHEMES[3]);
        cardStreak = new ProgressCard("Streak Saat Ini", "0 hari", "Hari berturut-turut", Theme.CARD_SCHEMES[0]);
        cardLongest = new ProgressCard("Rekor Streak", "0 hari", "Terpanjang", Theme.CARD_SCHEMES[1]);
        cardConsistent = new ProgressCard("Habit Paling Konsisten", "-", "Penyelesaian terbanyak",
                Theme.CARD_SCHEMES[2]);

        JPanel grid = new JPanel(new GridLayout(2, 4, 18, 18));
        grid.setOpaque(false);
        grid.add(cardTotal);
        grid.add(cardDailyProgress);
        grid.add(cardWeekly);
        grid.add(cardMonthly);
        grid.add(cardStreak);
        grid.add(cardLongest);
        grid.add(cardConsistent);
        grid.add(new JPanel() {{ setOpaque(false); }});

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(grid, BorderLayout.NORTH);
        add(north, BorderLayout.CENTER);
    }

    public void loadStatistics() {
        lblStatus.setText("Mengambil data statistik terkini...");
        progressController.loadStatisticsData(
                data -> SwingUtilities.invokeLater(() -> renderData(data)),
                error -> SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + error);
                    JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
                })
        );
    }

    private void renderData(ProgressController.StatisticsData data) {
        lblStatus.setText("Statistik berhasil dimuat dari basis data.");

        cardTotal.updateData(String.valueOf(data.getTotalCompletions()), "Total aktivitas tercatat", 0);

        int pct = (int) Math.round(data.getDailySummary().getPercentage());
        String dailySub = data.getDailySummary().getCompletedHabits() + " dari "
                + data.getDailySummary().getTotalHabits() + " habit selesai";
        cardDailyProgress.updateData(pct + "%", dailySub, pct);

        cardWeekly.updateData(String.valueOf(data.getWeeklyCompletions()), "Penyelesaian minggu ini", 0);
        cardMonthly.updateData(String.valueOf(data.getMonthlyCompletions()), "Penyelesaian bulan ini", 0);
        cardStreak.updateData(data.getStreakInfo().getCurrentStreak() + " hari", "Hari berturut-turut", 0);
        cardLongest.updateData(data.getStreakInfo().getLongestStreak() + " hari", "Rekor terpanjang", 0);
        cardConsistent.updateData(data.getMostConsistentHabit(), "Habit terfavorit", 0);
    }
}
