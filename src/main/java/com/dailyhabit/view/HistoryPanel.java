package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Category;
import com.dailyhabit.model.HabitLog;
import com.dailyhabit.util.DateUtils;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {
    private final HabitController habitController;
    private JTable table;
    private JComboBox<CategoryWrapper> cmbCategory;
    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JLabel lblStatus;

    public HistoryPanel(HabitController habitController) {
        this.habitController = habitController;

        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
        loadCategories();
    }

    private void initUI() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));

        JLabel title = new JLabel("Riwayat Aktivitas");
        title.setFont(Theme.font(Font.BOLD, 16));
        title.setForeground(Theme.TEXT);

        // Filter: kategori + rentang tanggal
        cmbCategory = new JComboBox<>();
        Theme.styleCombo(cmbCategory);
        cmbCategory.setPreferredSize(new Dimension(160, 36));

        txtStartDate = new JTextField(10);
        Theme.styleField(txtStartDate);
        txtStartDate.setToolTipText("Format: YYYY-MM-DD, kosongkan untuk tanpa batas");
        txtEndDate = new JTextField(10);
        Theme.styleField(txtEndDate);
        txtEndDate.setToolTipText("Format: YYYY-MM-DD, kosongkan untuk tanpa batas");

        CustomButton btnFilter = new CustomButton("Filter").compact(90);
        btnFilter.addActionListener(e -> applyFilter());
        CustomButton btnReset = new CustomButton("Reset", CustomButton.NEUTRAL).compact(90);
        btnReset.addActionListener(e -> resetFilter());
        txtStartDate.addActionListener(e -> applyFilter());
        txtEndDate.addActionListener(e -> applyFilter());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        filters.setOpaque(false);
        filters.add(labeled("Kategori", cmbCategory));
        filters.add(labeled("Tanggal Mulai (YYYY-MM-DD)", txtStartDate));
        filters.add(labeled("Sampai", txtEndDate));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnFilter);
        buttons.add(btnReset);
        JPanel buttonsWrap = new JPanel(new BorderLayout());
        buttonsWrap.setOpaque(false);
        buttonsWrap.add(buttons, BorderLayout.SOUTH);
        filters.add(buttonsWrap);

        JPanel head = new JPanel(new BorderLayout(0, 12));
        head.setOpaque(false);
        head.add(title, BorderLayout.NORTH);
        head.add(filters, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        String[] columnNames = {"No", "Nama Habit", "Kategori", "Tipe", "Tanggal Selesai", "Status"};
        table = StyledTable.create(columnNames, new Object[0][], 5);
        StyledTable.setWidths(table, 50, 240, 130, 90, 140, 120);
        StyledTable.centerColumns(table, 0, 3, 4);
        card.add(StyledTable.scroll(table), BorderLayout.CENTER);

        lblStatus = Theme.statusLabel("Siap.");
        card.add(lblStatus, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    /** Label kecil di atas sebuah field filter. */
    private static JPanel labeled(String label, java.awt.Component field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Theme.fieldLabel(label);
        l.setAlignmentX(LEFT_ALIGNMENT);
        ((javax.swing.JComponent) field).setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(javax.swing.Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    public void loadHistory() {
        applyFilter();
    }

    private void applyFilter() {
        LocalDate start = parseDate(txtStartDate.getText().trim());
        LocalDate end = parseDate(txtEndDate.getText().trim());

        CategoryWrapper selectedCat = (CategoryWrapper) cmbCategory.getSelectedItem();
        Integer catId = (selectedCat != null && selectedCat.category != null) ? selectedCat.category.getId() : null;

        lblStatus.setText("Mengambil data riwayat...");
        habitController.loadHistory(start, end, catId,
                logs -> SwingUtilities.invokeLater(() -> renderLogs(logs)),
                error -> SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + error);
                    JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
                })
        );
    }

    private void resetFilter() {
        txtStartDate.setText("");
        txtEndDate.setText("");
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
        applyFilter();
    }

    private void renderLogs(List<HabitLog> logs) {
        if (logs == null || logs.isEmpty()) {
            StyledTable.setRows(table, new Object[0][]);
            lblStatus.setText("Tidak ada catatan riwayat yang sesuai.");
            return;
        }

        lblStatus.setText("Total: " + logs.size() + " catatan riwayat ditemukan.");
        List<Object[]> rows = new ArrayList<>();
        int no = 1;
        for (HabitLog log : logs) {
            String status = log.getStatus();
            if ("COMPLETED".equalsIgnoreCase(status)) status = "Selesai";
            rows.add(new Object[]{
                    no++,
                    log.getHabitName() != null ? log.getHabitName() : "Habit #" + log.getHabitId(),
                    log.getCategoryName() != null ? log.getCategoryName() : "-",
                    log.getHabitType() != null ? log.getHabitType() : "-",
                    DateUtils.formatDate(log.getCompletionDate()),
                    status
            });
        }
        StyledTable.setRows(table, rows.toArray(new Object[0][]));
    }

    private void loadCategories() {
        habitController.loadCategories(
                cats -> SwingUtilities.invokeLater(() -> {
                    cmbCategory.removeAllItems();
                    cmbCategory.addItem(new CategoryWrapper(null, "Semua Kategori"));
                    for (Category c : cats) {
                        cmbCategory.addItem(new CategoryWrapper(c, c.getName()));
                    }
                }),
                error -> System.err.println("Gagal memuat kategori history: " + error)
        );
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private static class CategoryWrapper {
        private final Category category;
        private final String label;

        public CategoryWrapper(Category category, String label) {
            this.category = category;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
