package com.dailyhabit.view;

import com.dailyhabit.model.Category;
import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.WeeklyHabit;
import com.dailyhabit.view.components.HabitCard;
import com.dailyhabit.view.components.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

public class DailyHabitPanel extends JPanel {

    public DailyHabitPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Habit Hari Ini");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (Habit h : demoHabits()) {
            // TODO: sambungkan ke HabitController.complete(...) / undo(...)
            HabitCard card = new HabitCard(h, () -> { });
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
            list.add(card);
            list.add(Box.createVerticalStrut(12));
        }

        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);

        add(title, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
    }

    /** DUMMY: data contoh untuk pratinjau tampilan. Ganti dengan HabitController.todayHabits(). */
    private static List<Habit> demoHabits() {
        Habit baca = new DailyHabit(1, "Baca Buku", "30 menit", new Category(1, "Academic"), 1);
        baca.setCompletedToday(true);
        Habit air = new DailyHabit(1, "Minum Air", "8 gelas", new Category(2, "Health"), 8);
        air.setCompletedCount(5);
        Habit gym = new WeeklyHabit(1, "Gym Workout", "4 sesi", new Category(2, "Health"), 4);
        gym.setCompletedCount(2);
        return List.of(baca, air, gym);
    }
}
