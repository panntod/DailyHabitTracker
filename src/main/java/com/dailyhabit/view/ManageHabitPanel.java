package com.dailyhabit.view;

import com.dailyhabit.controller.HabitController;
import com.dailyhabit.model.Category;
import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.FrequencyHabit;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.WeeklyHabit;
import com.dailyhabit.view.components.ConfirmDialog;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.StyledTable;
import com.dailyhabit.view.components.Theme;
import com.dailyhabit.util.ValidationUtils;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class ManageHabitPanel extends JPanel {
    private final HabitController habitController;
    private final Runnable onDataChanged;
    private final List<Category> categories = new ArrayList<>();
    private final List<Habit> loadedHabits = new ArrayList<>();

    private JTable table;
    private JTextField txtSearch;
    private JLabel lblStatus;

    public ManageHabitPanel(HabitController habitController, Runnable onDataChanged) {
        this.habitController = habitController;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
        loadCategories();
    }

    private void initUI() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));

        JLabel title = new JLabel("Kelola Habit");
        title.setFont(Theme.font(Font.BOLD, 16));
        title.setForeground(Theme.TEXT);

        // Toolbar: pencarian (kiri) + operasi (kanan)
        txtSearch = new JTextField(18);
        Theme.styleField(txtSearch);
        txtSearch.setToolTipText("Cari berdasarkan nama atau kategori");
        txtSearch.addActionListener(e -> performSearch());

        CustomButton btnSearch = new CustomButton("Cari").compact(80);
        btnSearch.addActionListener(e -> performSearch());
        CustomButton btnResetSearch = new CustomButton("Reset", CustomButton.NEUTRAL).outline().compact(80);
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadHabits();
        });

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);
        searchRow.add(btnResetSearch);

        CustomButton btnAdd = new CustomButton("Tambah Habit Baru").compact(160);
        btnAdd.addActionListener(e -> showHabitDialog(null));
        CustomButton btnEdit = new CustomButton("Edit", CustomButton.ACCENT).outline().compact(80);
        btnEdit.addActionListener(e -> handleEditSelected());
        CustomButton btnDelete = new CustomButton("Hapus", CustomButton.DANGER).compact(80);
        btnDelete.addActionListener(e -> handleDeleteSelected());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnAdd);
        btnRow.add(btnEdit);
        btnRow.add(btnDelete);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(searchRow, BorderLayout.WEST);
        toolbar.add(btnRow, BorderLayout.EAST);

        JPanel head = new JPanel(new BorderLayout(0, 12));
        head.setOpaque(false);
        head.add(title, BorderLayout.NORTH);
        head.add(toolbar, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        // Tabel
        String[] columns = {"ID", "Nama Habit", "Kategori", "Tipe", "Target", "Status Progres", "Aktif"};
        table = StyledTable.create(columns, new Object[0][], 6);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        StyledTable.setWidths(table, 40, 220, 110, 80, 100, 130, 80);
        StyledTable.centerColumns(table, 0, 3, 4, 5);
        card.add(StyledTable.scroll(table), BorderLayout.CENTER);

        lblStatus = Theme.statusLabel("Siap.");
        card.add(lblStatus, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void loadHabits() {
        lblStatus.setText("Mengambil data habit...");
        habitController.loadHabits(false,
                habits -> SwingUtilities.invokeLater(() -> renderHabitTable(habits)),
                error -> SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + error);
                    JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
                })
        );
    }

    private void performSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadHabits();
            return;
        }

        lblStatus.setText("Mencari data: " + keyword + "...");
        habitController.searchHabits(keyword,
                habits -> SwingUtilities.invokeLater(() -> renderHabitTable(habits)),
                error -> SwingUtilities.invokeLater(() -> lblStatus.setText("Gagal mencari: " + error))
        );
    }

    private void renderHabitTable(List<Habit> habits) {
        loadedHabits.clear();
        List<Object[]> rows = new ArrayList<>();

        if (habits != null) {
            loadedHabits.addAll(habits);
            lblStatus.setText("Total: " + habits.size() + " habit terdaftar.");

            for (Habit h : habits) {
                String catName = h.getCategory() != null ? h.getCategory().getName() : "-";
                int pct = (int) Math.round(h.getProgress());
                rows.add(new Object[]{
                        h.getIdHabit(),
                        h.getNamaHabit(),
                        catName,
                        h.getHabitType(),
                        h.getTarget() + (h instanceof DailyHabit ? " / hari" : " / minggu"),
                        pct + "% (" + h.getCompletedCount() + "/" + h.getTarget() + ")",
                        h.isActive() ? "Ya" : "Tidak"
                });
            }
        }
        StyledTable.setRows(table, rows.toArray(new Object[0][]));
    }

    private void handleEditSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= loadedHabits.size()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris habit pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showHabitDialog(loadedHabits.get(row));
    }

    private void handleDeleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= loadedHabits.size()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris habit pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit habit = loadedHabits.get(row);
        boolean confirmed = ConfirmDialog.confirmDanger(this,
                "Konfirmasi Hapus",
                "Apakah Anda yakin ingin menghapus habit '" + habit.getNamaHabit() + "'?\nRiwayat terkait juga akan dihapus.",
                "Ya, Hapus", "Batal");

        if (confirmed) {
            habitController.deleteHabit(habit.getIdHabit(),
                    () -> SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Habit berhasil dihapus.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                        loadHabits();
                        if (onDataChanged != null) onDataChanged.run();
                    }),
                    error -> SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, error, "Gagal", JOptionPane.ERROR_MESSAGE))
            );
        }
    }

    private void loadCategories() {
        habitController.loadCategories(
                cats -> SwingUtilities.invokeLater(() -> {
                    categories.clear();
                    categories.addAll(cats);
                }),
                error -> System.err.println("Gagal memuat kategori: " + error)
        );
    }

    private void showHabitDialog(Habit habitToEdit) {
        boolean isEdit = habitToEdit != null;
        java.awt.Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : (JFrame) null,
                isEdit ? "Edit Habit" : "Tambah Habit Baru", true);
        dialog.setResizable(false);

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(java.awt.Color.WHITE);
        main.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel heading = new JLabel(isEdit ? "Edit Habit" : "Tambah Habit Baru");
        heading.setFont(Theme.font(Font.BOLD, 18));
        heading.setForeground(Theme.TEXT);
        main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(isEdit ? habitToEdit.getNamaHabit() : "", 24);
        Theme.styleField(txtName);
        JTextField txtDesc = new JTextField(isEdit && habitToEdit.getDeskripsi() != null ? habitToEdit.getDeskripsi() : "", 24);
        Theme.styleField(txtDesc);

        JComboBox<Category> cmbCategory = new JComboBox<>(categories.toArray(new Category[0]));
        Theme.styleCombo(cmbCategory);
        if (isEdit && habitToEdit.getCategory() != null) {
            for (int i = 0; i < cmbCategory.getItemCount(); i++) {
                if (cmbCategory.getItemAt(i).getId() == habitToEdit.getCategory().getId()) {
                    cmbCategory.setSelectedIndex(i);
                    break;
                }
            }
        }

        JComboBox<String> cmbType = new JComboBox<>(new String[]{"DAILY", "WEEKLY", "FREKUENSI"});
        Theme.styleCombo(cmbType);
        if (isEdit) {
            cmbType.setSelectedItem(typeLabel(habitToEdit.getHabitType()));
            cmbType.setEnabled(false);
        }

        JSpinner spnTarget = new JSpinner(new SpinnerNumberModel(isEdit ? habitToEdit.getTarget() : 1, 1, 100, 1));
        Theme.styleSpinner(spnTarget);

        int y = 0;
        y = addField(form, g, y, "Nama Habit", txtName);
        y = addField(form, g, y, "Deskripsi", txtDesc);
        y = addField(form, g, y, "Kategori", cmbCategory);
        y = addField(form, g, y, "Tipe Habit", cmbType);
        // Baris target: Daily/Weekly memakai input angka; Frekuensi menampilkan "Repetisi" otomatis
        JLabel lblTarget = Theme.fieldLabel("Target Frekuensi");
        JLabel lblRepeat = new JLabel("0x per hari");
        lblRepeat.setFont(Theme.font(Font.PLAIN, 13));
        lblRepeat.setForeground(Theme.TEXT);
        lblRepeat.setPreferredSize(new Dimension(lblRepeat.getPreferredSize().width, 38));
        java.awt.CardLayout targetCards = new java.awt.CardLayout();
        JPanel targetHolder = new JPanel(targetCards);
        targetHolder.setOpaque(false);
        targetHolder.add(spnTarget, "target");
        targetHolder.add(lblRepeat, "repeat");
        g.gridy = y++;
        g.insets = new Insets(10, 0, 3, 0);
        form.add(lblTarget, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        form.add(targetHolder, g);

        // Bagian jadwal waktu: hanya tampil ketika tipe "Frekuensi" dipilih
        DefaultListModel<String> timeModel = new DefaultListModel<>();
        if (isEdit && habitToEdit instanceof FrequencyHabit) {
            for (String t : ((FrequencyHabit) habitToEdit).getJadwalWaktu()) {
                timeModel.addElement(t);
            }
        }
        // "Repetisi" otomatis = jumlah waktu pada jadwal
        Runnable updateRepeat = () -> lblRepeat.setText(timeModel.size() + "x per hari");
        updateRepeat.run();
        JSpinner spnHour = new JSpinner(new SpinnerNumberModel(7, 0, 23, 1));
        JSpinner spnMinute = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        spnHour.setEditor(new JSpinner.NumberEditor(spnHour, "00"));
        spnMinute.setEditor(new JSpinner.NumberEditor(spnMinute, "00"));
        Theme.styleSpinner(spnHour);
        Theme.styleSpinner(spnMinute);
        spnHour.setPreferredSize(new Dimension(64, 38));
        spnMinute.setPreferredSize(new Dimension(64, 38));
        spnHour.setToolTipText("Jam (00-23)");
        spnMinute.setToolTipText("Menit (00-59)");
        // Pilih lewat tombol panah, bukan diketik
        ((JSpinner.DefaultEditor) spnHour.getEditor()).getTextField().setEditable(false);
        ((JSpinner.DefaultEditor) spnMinute.getEditor()).getTextField().setEditable(false);
        JLabel lblColon = new JLabel(":");
        lblColon.setFont(Theme.font(Font.BOLD, 16));
        CustomButton btnAddTime = new CustomButton("Tambah").compact(90);
        CustomButton btnRemoveTime = new CustomButton("Hapus Waktu", CustomButton.DANGER).compact(120);
        JList<String> lstTimes = new JList<>(timeModel);
        lstTimes.setFont(Theme.font(Font.PLAIN, 13));
        lstTimes.setVisibleRowCount(4);
        JScrollPane timeScroll = new JScrollPane(lstTimes);
        timeScroll.setPreferredSize(new Dimension(240, 90));

        JPanel timeInputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        timeInputRow.setOpaque(false);
        timeInputRow.add(spnHour);
        timeInputRow.add(lblColon);
        timeInputRow.add(spnMinute);
        timeInputRow.add(btnAddTime);
        timeInputRow.add(btnRemoveTime);

        JPanel schedulePanel = new JPanel(new BorderLayout(0, 6));
        schedulePanel.setOpaque(false);
        schedulePanel.add(Theme.fieldLabel("Jadwal Waktu (atur jam & menit, lalu klik Tambah)"), BorderLayout.NORTH);
        JPanel scheduleBody = new JPanel(new BorderLayout(0, 6));
        scheduleBody.setOpaque(false);
        scheduleBody.add(timeInputRow, BorderLayout.NORTH);
        scheduleBody.add(timeScroll, BorderLayout.CENTER);
        schedulePanel.add(scheduleBody, BorderLayout.CENTER);
        g.gridy = y++;
        g.insets = new Insets(10, 0, 0, 0);
        form.add(schedulePanel, g);

        // Menambah satu waktu ke daftar: validasi format, tolak duplikat, jaga urutan naik
        java.util.function.Supplier<Boolean> addTime = () -> {
            String raw = String.format("%02d:%02d", (int) spnHour.getValue(), (int) spnMinute.getValue());
            if (!ValidationUtils.isValidTime(raw)) {
                JOptionPane.showMessageDialog(dialog,
                        "Format waktu tidak valid. Gunakan format jam:menit 24 jam (00:00 - 23:59), contoh 07:30.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            String normalized = ValidationUtils.normalizeTime(raw);
            if (timeModel.contains(normalized)) {
                JOptionPane.showMessageDialog(dialog, "Waktu " + normalized + " sudah ada di jadwal.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            List<String> all = new ArrayList<>();
            for (int i = 0; i < timeModel.size(); i++) {
                all.add(timeModel.get(i));
            }
            all.add(normalized);
            java.util.Collections.sort(all);
            timeModel.clear();
            for (String t : all) {
                timeModel.addElement(t);
            }
            updateRepeat.run();
            return true;
        };
        btnAddTime.addActionListener(e -> addTime.get());
        btnRemoveTime.addActionListener(e -> {
            int idx = lstTimes.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(dialog, "Pilih waktu pada daftar yang ingin dihapus.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            timeModel.remove(idx);
            updateRepeat.run();
        });

        // Tampilkan/sembunyikan bagian jadwal sesuai tipe; target tidak dipakai untuk Frekuensi
        Runnable syncType = () -> {
            boolean frequency = "FREKUENSI".equals(cmbType.getSelectedItem());
            schedulePanel.setVisible(frequency);
            if (frequency) {
                spnTarget.setValue(1);
            }
            spnTarget.setEnabled(!frequency);
            lblTarget.setText(frequency ? "Repetisi" : "Target Frekuensi");
            targetCards.show(targetHolder, frequency ? "repeat" : "target");
            dialog.pack();
        };
        cmbType.addActionListener(e -> syncType.run());
        boolean startFrequency = "FREKUENSI".equals(cmbType.getSelectedItem());
        schedulePanel.setVisible(startFrequency);
        spnTarget.setEnabled(!startFrequency);
        lblTarget.setText(startFrequency ? "Repetisi" : "Target Frekuensi");
        targetCards.show(targetHolder, startFrequency ? "repeat" : "target");
        main.add(form, BorderLayout.CENTER);

        CustomButton btnCancel = new CustomButton("Batal", CustomButton.NEUTRAL).outline().compact(100);
        btnCancel.addActionListener(e -> dialog.dispose());

        CustomButton btnSave = new CustomButton(isEdit ? "Simpan" : "Tambah").compact(100);
        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String desc = txtDesc.getText().trim();
            Category selectedCat = (Category) cmbCategory.getSelectedItem();
            int targetVal = (int) spnTarget.getValue();
            boolean frequency = "FREKUENSI".equals(cmbType.getSelectedItem());
            List<String> schedule = new ArrayList<>();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama habit tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedCat == null) {
                JOptionPane.showMessageDialog(dialog, "Silakan pilih kategori.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (frequency) {
                for (int i = 0; i < timeModel.size(); i++) {
                    schedule.add(timeModel.get(i));
                }
                if (schedule.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Tambahkan minimal satu waktu pada jadwal Frekuensi.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            if (isEdit) {
                String newType = typeCode((String) cmbType.getSelectedItem());
                // DailyHabit & WeeklyHabit adalah class berbeda, jadi bila tipe diganti
                // objeknya dibuat ulang dengan tipe baru (id, pemilik, tanggal dibuat, status tetap).
                Habit updated;
                if (newType.equalsIgnoreCase(habitToEdit.getHabitType())) {
                    updated = habitToEdit;
                } else if ("WEEKLY".equalsIgnoreCase(newType)) {
                    updated = new WeeklyHabit(habitToEdit.getIdHabit(), habitToEdit.getUserId(), name, desc,
                            selectedCat, targetVal, habitToEdit.getCreatedAt(), habitToEdit.isActive());
                } else if ("FREQUENCY".equalsIgnoreCase(newType)) {
                    updated = new FrequencyHabit(habitToEdit.getIdHabit(), habitToEdit.getUserId(), name, desc,
                            selectedCat, targetVal, habitToEdit.getCreatedAt(), habitToEdit.isActive());
                } else {
                    updated = new DailyHabit(habitToEdit.getIdHabit(), habitToEdit.getUserId(), name, desc,
                            selectedCat, targetVal, habitToEdit.getCreatedAt(), habitToEdit.isActive());
                }
                updated.setNamaHabit(name);
                updated.setDeskripsi(desc);
                updated.setCategory(selectedCat);
                updated.setTarget(targetVal);

                if (updated instanceof FrequencyHabit) {
                    ((FrequencyHabit) updated).setJadwalWaktu(schedule);
                }

                habitController.updateHabit(updated,
                        () -> SwingUtilities.invokeLater(() -> {
                            dialog.dispose();
                            loadHabits();
                            if (onDataChanged != null) onDataChanged.run();
                        }),
                        error -> SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(dialog, error, "Gagal", JOptionPane.ERROR_MESSAGE))
                );
            } else {
                String typeStr = typeCode((String) cmbType.getSelectedItem());
                habitController.createHabit(name, desc, selectedCat.getId(), typeStr, targetVal, schedule,
                        () -> SwingUtilities.invokeLater(() -> {
                            dialog.dispose();
                            loadHabits();
                            if (onDataChanged != null) onDataChanged.run();
                        }),
                        error -> SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(dialog, error, "Gagal", JOptionPane.ERROR_MESSAGE))
                );
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        main.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(main);
        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

        /** Label dropdown -> kode tipe habit yang disimpan (Daily/Weekly/Frekuensi). */
    private static String typeCode(String label) {
        if ("WEEKLY".equals(label)) return "WEEKLY";
        if ("FREKUENSI".equals(label)) return "FREQUENCY";
        return "DAILY";
    }

    /** Kode tipe habit -> label dropdown. */
    private static String typeLabel(String code) {
        if ("WEEKLY".equalsIgnoreCase(code)) return "WEEKLY";
        if ("FREQUENCY".equalsIgnoreCase(code)) return "FREKUENSI";
        return "DAILY";
    }

    /** Tambahkan satu baris form (label di atas field); kembalikan indeks baris berikutnya. */
    private static int addField(JPanel form, GridBagConstraints g, int y, String label, java.awt.Component field) {
        g.gridy = y++;
        g.insets = new Insets(y == 1 ? 0 : 10, 0, 3, 0);
        form.add(Theme.fieldLabel(label), g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        form.add(field, g);
        return y;
    }
}
