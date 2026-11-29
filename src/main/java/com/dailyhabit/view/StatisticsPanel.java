package com.dailyhabit.view;

import com.dailyhabit.view.components.ProgressCard;
import com.dailyhabit.view.components.Theme;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class StatisticsPanel extends JPanel {

    public StatisticsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // DUMMY: nilai contoh untuk pratinjau. TODO: isi dari ProgressController
        String[][] metrics = {
            {"Total Penyelesaian", "128", "Sepanjang waktu"},
            {"Progres Hari Ini", "60%", "Kepatuhan target harian"},
            {"Minggu Ini", "14", "Senin sampai Minggu"},
            {"Bulan Ini", "42", "Bulan berjalan"},
            {"Streak Saat Ini", "5 hari", "Hari berturut-turut"},
            {"Rekor Streak", "12 hari", "Terpanjang"},
            {"Habit Paling Konsisten", "Baca Buku", "Penyelesaian terbanyak"}
        };
        JPanel grid = new JPanel(new GridLayout(2, 4, 18, 18));
        grid.setOpaque(false);
        for (int i = 0; i < metrics.length; i++) {
            grid.add(new ProgressCard(metrics[i][0], metrics[i][1], metrics[i][2],
                    Theme.CARD_SCHEMES[i % Theme.CARD_SCHEMES.length]));
        }
        grid.add(new JPanel() {{ setOpaque(false); }});

        add(grid, BorderLayout.NORTH);
    }
}
