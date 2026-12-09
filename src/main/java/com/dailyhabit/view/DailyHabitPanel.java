package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Habit;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.HabitCard;
import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

public class DailyHabitPanel extends JPanel {
    private final HabitController habitController;
    private final Runnable onDataChanged;
    private JPanel cardsContainer;
    private JLabel lblStatus;

    /** Urutan tampil: belum selesai di atas, selesai di bawah (dengan jeda setelah selesai/batal). */
    private final HabitOrdering ordering = new HabitOrdering();
    private List<Habit> lastHabits = new ArrayList<>();

    public DailyHabitPanel(HabitController habitController, Runnable onDataChanged) {
        this.habitController = habitController;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
    }

    private void initUI() {
        JLabel title = new JLabel("Habit Hari Ini");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);

        lblStatus = Theme.statusLabel("Memuat data...");

        JPanel titles = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(lblStatus);

        CustomButton btnRefresh = new CustomButton("Refresh").compact(100);
        btnRefresh.addActionListener(e -> loadDailyHabits());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setOpaque(false);
        add(StyledTable.scrollList(cardsContainer), BorderLayout.CENTER);
    }

    public void loadDailyHabits() {
        lblStatus.setText("Mengambil data habit aktif...");
        habitController.loadHabits(true,
                habits -> SwingUtilities.invokeLater(() -> renderHabitCards(habits)),
                error -> SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + error);
                    JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
                })
        );
    }

    private void renderHabitCards(List<Habit> habits) {
        lastHabits = habits == null ? new ArrayList<>() : habits;
        List<Habit> ordered = ordering.arrange(lastHabits);
        cardsContainer.removeAll();

        if (habits == null || habits.isEmpty()) {
            lblStatus.setText("Belum ada habit aktif.");
            JLabel empty = Theme.statusLabel("Belum ada data habit aktif. Silakan tambahkan di menu Kelola Habit.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            cardsContainer.add(empty);
        } else {
            long completed = habits.stream().filter(Habit::isCompletedToday).count();
            lblStatus.setText(completed + " dari " + habits.size() + " habit selesai hari ini.");

            for (Habit habit : ordered) {
                Runnable afterChange = () -> {
                    ordering.holdThenSettle(() -> renderHabitCards(lastHabits));
                    loadDailyHabits();
                    if (onDataChanged != null) onDataChanged.run();
                };
                HabitCard card = new HabitCard(habit,
                        h -> HabitToggle.complete(this, habitController, h, afterChange),
                        h -> HabitToggle.undo(this, habitController, h, afterChange));
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
                cardsContainer.add(card);
                cardsContainer.add(Box.createVerticalStrut(12));
            }
        }
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
}
