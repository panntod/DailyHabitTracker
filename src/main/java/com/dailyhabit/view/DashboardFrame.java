package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.controller.LoginController;
import com.dailyhabit.controller.ProgressController;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.User;
import com.dailyhabit.service.ProgressService;
import com.dailyhabit.view.components.HabitCard;
import com.dailyhabit.view.components.HeaderPanel;
import com.dailyhabit.view.components.ProgressCard;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Sidebar;
import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Frame utama: Sidebar + header + konten berganti via CardLayout. */
public class DashboardFrame extends JFrame {
    private final HabitController habitController;
    private final ProgressController progressController;

    private Sidebar sidebar;
    private CardLayout cardLayout;
    private JPanel mainContentCardPanel;

    // halaman
    private JPanel dashboardHomePanel;
    private DailyHabitPanel dailyHabitPanel;
    private ManageHabitPanel manageHabitPanel;
    private HistoryPanel historyPanel;
    private StatisticsPanel statisticsPanel;

    // komponen Dashboard
    private ProgressCard cardActive;
    private ProgressCard cardDoneToday;
    private ProgressCard cardPendingToday;
    private ProgressCard cardProgressPercent;
    private JPanel dashboardHabitCardsPanel;
    private final HabitOrdering habitOrdering = new HabitOrdering();
    private List<Habit> lastDashboardHabits = new ArrayList<>();
    private JLabel lblStreakCurrent;
    private JLabel lblStreakLongest;
    private JLabel lblComplianceRate;

    public DashboardFrame() {
        this(new HabitController(), new ProgressController());
    }

    /** Konstruktor dengan controller yang disuntikkan (memudahkan pengujian tanpa database). */
    public DashboardFrame(HabitController habitController, ProgressController progressController) {
        this.habitController = habitController;
        this.progressController = progressController;

        User user = LoginController.getCurrentUser();
        if (user == null) {
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            return;
        }

        initUI(user);
        loadAllData();
    }

    private void initUI(User user) {
        setTitle("Daily Habit Tracker - Sistem Manajemen Kebiasaan");
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        buildDashboardHomePanel();
        dailyHabitPanel = new DailyHabitPanel(habitController, this::loadAllData);
        manageHabitPanel = new ManageHabitPanel(habitController, this::loadAllData);
        historyPanel = new HistoryPanel(habitController);
        statisticsPanel = new StatisticsPanel(progressController);

        cardLayout = new CardLayout();
        mainContentCardPanel = new JPanel(cardLayout);
        mainContentCardPanel.setBackground(Theme.BG);
        mainContentCardPanel.add(dashboardHomePanel, "dashboard");
        mainContentCardPanel.add(dailyHabitPanel, "daily");
        mainContentCardPanel.add(manageHabitPanel, "manage");
        mainContentCardPanel.add(historyPanel, "history");
        mainContentCardPanel.add(statisticsPanel, "stats");

        JPanel right = new JPanel(new BorderLayout());
        // hamburger di header membuka/menutup sidebar (tanpa tombol Refresh: data sudah
        // dimuat ulang otomatis setiap ada perubahan dan setiap pindah menu)
        right.add(new HeaderPanel(user.getName(), null, () -> sidebar.toggle()),
                BorderLayout.NORTH);
        right.add(mainContentCardPanel, BorderLayout.CENTER);

        sidebar = new Sidebar(user.getName(), this::navigateTo, this::handleLogout);
        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private void buildDashboardHomePanel() {
        dashboardHomePanel = new JPanel(new BorderLayout(0, 20));
        dashboardHomePanel.setBackground(Theme.BG);
        dashboardHomePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Kartu metrik cepat
        JPanel metrics = new JPanel(new GridLayout(1, 4, 18, 0));
        metrics.setOpaque(false);
        cardActive = new ProgressCard("Total Habit Aktif", "0", "Habit berjalan", Theme.CARD_SCHEMES[0]);
        cardDoneToday = new ProgressCard("Selesai Hari Ini", "0", "Target harian", Theme.CARD_SCHEMES[1]);
        cardPendingToday = new ProgressCard("Belum Selesai", "0", "Perlu dikerjakan", Theme.CARD_SCHEMES[2]);
        cardProgressPercent = new ProgressCard("Progres Harian", "0%", "Tingkat penyelesaian",
                Theme.CARD_SCHEMES[3], true);
        metrics.add(cardActive);
        metrics.add(cardDoneToday);
        metrics.add(cardPendingToday);
        metrics.add(cardProgressPercent);
        dashboardHomePanel.add(metrics, BorderLayout.NORTH);

        // 2. Kiri: daftar habit hari ini | Kanan: ringkasan konsistensi
        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setOpaque(false);

        JLabel listTitle = new JLabel("Daftar Habit Hari Ini");
        listTitle.setFont(Theme.font(Font.BOLD, 16));
        listTitle.setForeground(Theme.TEXT);
        listTitle.setBorder(new EmptyBorder(0, 2, 10, 0));

        dashboardHabitCardsPanel = new JPanel();
        dashboardHabitCardsPanel.setLayout(new BoxLayout(dashboardHabitCardsPanel, BoxLayout.Y_AXIS));
        dashboardHabitCardsPanel.setOpaque(false);
        JScrollPane scroll = StyledTable.scrollList(dashboardHabitCardsPanel);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(listTitle, BorderLayout.NORTH);
        left.add(scroll, BorderLayout.CENTER);
        row.add(left, BorderLayout.CENTER);

        RoundedPanel summary = new RoundedPanel(new BorderLayout(0, 12));
        summary.setPreferredSize(new Dimension(280, 0));
        JLabel sumTitle = new JLabel("Ringkasan Konsistensi");
        sumTitle.setFont(Theme.font(Font.BOLD, 16));
        sumTitle.setForeground(Theme.TEXT);

        lblStreakCurrent = bigValue("0 hari", Theme.PRIMARY);
        lblStreakLongest = bigValue("0 hari", Theme.PURPLE);
        lblComplianceRate = bigValue("0%", new Color(0x1795CB));

        JPanel stats = new JPanel();
        stats.setOpaque(false);
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));
        addStat(stats, "Streak Saat Ini", lblStreakCurrent);
        addStat(stats, "Rekor Terpanjang", lblStreakLongest);
        addStat(stats, "Tingkat Kepatuhan", lblComplianceRate);

        JLabel notice = new JLabel("<html>Selesaikan habit secara teratur setiap hari "
                + "untuk mempertahankan rekor streak.</html>");
        notice.setFont(Theme.font(Font.PLAIN, 12));
        notice.setForeground(Theme.MUTED);

        summary.add(sumTitle, BorderLayout.NORTH);
        summary.add(stats, BorderLayout.CENTER);
        summary.add(notice, BorderLayout.SOUTH);
        row.add(summary, BorderLayout.EAST);

        dashboardHomePanel.add(row, BorderLayout.CENTER);
    }

    private static JLabel bigValue(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 24));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static void addStat(JPanel parent, String caption, JLabel value) {
        JLabel cap = new JLabel(caption);
        cap.setFont(Theme.font(Font.PLAIN, 12));
        cap.setForeground(Theme.MUTED);
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(cap);
        parent.add(value);
        parent.add(Box.createVerticalStrut(16));
    }

    private void navigateTo(String pageKey) {
        cardLayout.show(mainContentCardPanel, pageKey);
        switch (pageKey) {
            case "dashboard": loadDashboardData(); break;
            case "daily": dailyHabitPanel.loadDailyHabits(); break;
            case "manage": manageHabitPanel.loadHabits(); break;
            case "history": historyPanel.loadHistory(); break;
            case "stats": statisticsPanel.loadStatistics(); break;
            default: break;
        }
    }

    public void loadAllData() {
        loadDashboardData();
        dailyHabitPanel.loadDailyHabits();
        manageHabitPanel.loadHabits();
    }

    private void loadDashboardData() {
        progressController.loadDashboardData(
                data -> SwingUtilities.invokeLater(() -> renderDashboardData(data)),
                error -> SwingUtilities.invokeLater(() ->
                        System.err.println("Gagal memuat dashboard data: " + error))
        );
    }

    /** Daftar habit di Dashboard: belum selesai di atas, selesai di bawah (sama seperti halaman Habit Hari Ini). */
    private void renderDashboardHabitCards(List<Habit> habits) {
        lastDashboardHabits = habits == null ? new ArrayList<>() : habits;
        List<Habit> ordered = habitOrdering.arrange(lastDashboardHabits);

        dashboardHabitCardsPanel.removeAll();
        if (ordered.isEmpty()) {
            JLabel empty = Theme.statusLabel("Belum ada habit. Tambahkan habit baru di menu Kelola Habit.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            dashboardHabitCardsPanel.add(empty);
        } else {
            // Setelah selesai/batal: kartu tetap di tempatnya sebentar, lalu daftar dirapikan ulang
            Runnable afterChange = () -> {
                habitOrdering.holdThenSettle(() -> renderDashboardHabitCards(lastDashboardHabits));
                loadAllData();
            };
            for (Habit habit : ordered) {
                HabitCard card = new HabitCard(habit,
                        h -> HabitToggle.complete(this, habitController, h, afterChange),
                        h -> HabitToggle.undo(this, habitController, h, afterChange));
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
                dashboardHabitCardsPanel.add(card);
                dashboardHabitCardsPanel.add(Box.createVerticalStrut(12));
            }
        }
        dashboardHabitCardsPanel.revalidate();
        dashboardHabitCardsPanel.repaint();
    }

    private void renderDashboardData(ProgressController.DashboardData data) {
        ProgressService.DailySummary sum = data.getSummary();
        int pct = (int) Math.round(sum.getPercentage());

        cardActive.updateData(String.valueOf(sum.getTotalHabits()), "Habit aktif", 0);
        cardDoneToday.updateData(String.valueOf(sum.getCompletedHabits()), "Habit beres", 0);
        cardPendingToday.updateData(String.valueOf(sum.getPendingHabits()), "Tersisa hari ini", 0);
        cardProgressPercent.updateData(pct + "%",
                sum.getCompletedHabits() + " dari " + sum.getTotalHabits() + " selesai", pct);

        renderDashboardHabitCards(data.getHabits());

        lblStreakCurrent.setText(data.getStreak().getCurrentStreak() + " hari");
        lblStreakLongest.setText(data.getStreak().getLongestStreak() + " hari");
        lblComplianceRate.setText(pct + "%");
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin keluar?", "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            LoginController.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
