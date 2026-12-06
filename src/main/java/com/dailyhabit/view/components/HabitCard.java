package com.dailyhabit.view.components;

import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.FrequencyHabit;
import com.dailyhabit.model.Habit;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.util.function.Consumer;

/** Kartu satu habit: nama, kategori, progress bar, dan tombol Selesaikan / Batal Selesai. */
public class HabitCard extends RoundedPanel {

    public HabitCard(Habit habit, Consumer<Habit> onToggle) {
        super(new BorderLayout(16, 6));
        setBorder(new EmptyBorder(14, 20, 18, 20));

        JLabel title = new JLabel(habit.getNamaHabit() + "  [" + habit.getHabitType() + "]");
        title.setFont(Theme.font(Font.BOLD, 14));
        title.setForeground(Theme.TEXT);

        String cat = habit.getCategory() != null ? habit.getCategory().getName() : "-";
        boolean daily = habit instanceof DailyHabit;
        String meta = cat + "  |  Target: " + habit.getTarget() + "x " + (daily ? "per hari" : "per minggu");
        if (habit.getDeskripsi() != null && !habit.getDeskripsi().trim().isEmpty()) {
            meta += "  |  " + habit.getDeskripsi().trim();
        }
        if (habit instanceof FrequencyHabit) {
            meta = cat + "  |  Jadwal: " + String.join(", ", ((FrequencyHabit) habit).getJadwalWaktu());
            if (habit.getDeskripsi() != null && !habit.getDeskripsi().trim().isEmpty()) {
                meta += "  |  " + habit.getDeskripsi().trim();
            }
        }
        JLabel sub = new JLabel(meta);
        if (habit instanceof FrequencyHabit) {
            sub.setToolTipText(meta);
        }
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.MUTED);

        JPanel top = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        top.setOpaque(false);
        top.add(title);
        top.add(sub);

        int progress = (int) Math.round(habit.getProgress());   // polimorfis: bergantung pada Daily/Weekly
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.min(100, progress));
        bar.setPreferredSize(new Dimension(0, 20));
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = Theme.aa(g);
                int w = c.getWidth(), bh = 10, y = (c.getHeight() - bh) / 2;
                g2.setColor(new Color(0xE9ECF6));
                g2.fillRoundRect(0, y, w, bh, bh, bh);
                int fw = (int) (w * progressBar.getPercentComplete());
                if (fw > 0) {
                    g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, w, 0, Theme.PURPLE));
                    g2.fillRoundRect(0, y, Math.max(fw, bh), bh, bh, bh);
                }
                g2.dispose();
            }
        });
        bar.setBorderPainted(false);   // setelah setUI, agar tidak ditimpa border bawaan
        bar.setOpaque(false);
        JLabel pct = new JLabel(progress + "% (" + habit.getCompletedCount() + "/" + habit.getTarget() + ")");
        pct.setFont(Theme.font(Font.BOLD, 12));
        pct.setForeground(Theme.TEXT);

        JPanel progressRow = new JPanel(new BorderLayout(10, 0));
        progressRow.setOpaque(false);
        progressRow.add(bar, BorderLayout.CENTER);
        progressRow.add(pct, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(progressRow, BorderLayout.SOUTH);

        String actionLabel = habit.isCompletedToday()
                ? "Batal Selesai"
                : habit.getCompletedCount() > 0
                        ? "Lanjutkan (" + habit.getCompletedCount() + "/" + habit.getTarget() + ")"
                        : "Selesaikan";
        CustomButton action = habit.isCompletedToday()
                ? new CustomButton(actionLabel, CustomButton.NEUTRAL)
                : new CustomButton(actionLabel);
        action.addActionListener(e -> { if (onToggle != null) onToggle.accept(habit); });

        JPanel buttonWrap = new JPanel(new GridBagLayout());   // agar tombol tidak melar vertikal
        buttonWrap.setOpaque(false);
        buttonWrap.add(action);

        add(center, BorderLayout.CENTER);
        add(buttonWrap, BorderLayout.EAST);
    }
}
