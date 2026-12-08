package com.dailyhabit.view.components;

import com.dailyhabit.util.DateUtils;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.border.LineBorder;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Pemilih tanggal berupa kalender popup.
 * Kotaknya menampilkan tanggal terpilih (atau "Pilih tanggal" bila kosong);
 * klik kotak untuk membuka kalender, lalu klik sebuah tanggal untuk memilihnya.
 * <ul>
 *   <li>&lt; &gt; pindah bulan, &laquo; &raquo; pindah tahun</li>
 *   <li>"Hari ini" memilih hari ini, "Hapus" mengosongkan pilihan (tanpa batas)</li>
 *   <li>{@link #setMinDate(LocalDate)} menonaktifkan semua tanggal sebelum batas tersebut</li>
 * </ul>
 */
public class DatePicker extends JComponent {
    private static final int ARC = 10;
    private static final int WIDTH = 176;
    private static final int HEIGHT = 38;
    private static final Color ICON = new Color(0x6B6780);
    private static final Color HOVER_BG = new Color(0xEDE7FD);

    private static final String[] MONTHS = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] WEEKDAYS = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};

    private LocalDate selected;
    private final JPopupMenu popup = new JPopupMenu();
    private final CalendarPanel calendar = new CalendarPanel();
    private long popupClosedAt;
    private LocalDate minDate;
    private final List<Consumer<LocalDate>> listeners = new ArrayList<>();

    public DatePicker() {
        setFont(Theme.font(Font.PLAIN, 13));
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension size = new Dimension(WIDTH, HEIGHT);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);

        popup.setBorder(new LineBorder(Theme.FIELD_LINE, 1));
        popup.setBackground(Color.WHITE);
        popup.add(calendar);
        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                repaint();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                popupClosedAt = System.currentTimeMillis();
                repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!isEnabled()) return;
                requestFocusInWindow();
                toggle();
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });

        AbstractAction toggleAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isEnabled()) toggle();
            }
        };
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggle");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "toggle");
        getActionMap().put("toggle", toggleAction);
    }

    /** Tanggal terpilih, atau null bila belum dipilih (artinya tanpa batas). */
    public LocalDate getDate() {
        return selected;
    }

    public void setDate(LocalDate date) {
        boolean changed = !Objects.equals(this.selected, date);
        this.selected = date;
        repaint();
        if (changed) {
            for (Consumer<LocalDate> l : listeners) l.accept(date);
        }
    }

    public void clear() {
        setDate(null);
    }

    /** Dipanggil setiap tanggal terpilih berubah (null bila dikosongkan). */
    public void addDateListener(Consumer<LocalDate> listener) {
        listeners.add(listener);
    }

    /**
     * Batas tanggal paling awal yang boleh dipilih (null = tanpa batas).
     * Tanggal sebelum batas tidak bisa diklik; pilihan yang sudah ada tapi kini
     * sebelum batas otomatis dikosongkan.
     */
    public void setMinDate(LocalDate min) {
        this.minDate = min;
        if (selected != null && min != null && selected.isBefore(min)) {
            clear();
        }
        calendar.showMonth(calendar.shown);
        repaint();
    }

    public LocalDate getMinDate() {
        return minDate;
    }

    private boolean isSelectable(LocalDate d) {
        return minDate == null || !d.isBefore(minDate);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        repaint();
    }

    private void toggle() {
        if (popup.isVisible()) {
            popup.setVisible(false);
            return;
        }
        // klik di kotak saat popup terbuka menutup popup lebih dulu; jangan langsung dibuka lagi
        if (System.currentTimeMillis() - popupClosedAt < 250) return;
        LocalDate today = LocalDate.now();
        LocalDate anchor = selected != null ? selected
                : (minDate != null && minDate.isAfter(today) ? minDate : today);
        calendar.showMonth(YearMonth.from(anchor));
        popup.show(this, 0, getHeight() + 4);
    }

    /** Kotak field: latar membulat, ikon kalender, teks tanggal, dan panah. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        int w = getWidth(), h = getHeight();
        boolean active = isEnabled() && (hasFocus() || popup.isVisible());

        g2.setColor(isEnabled() ? Color.WHITE : new Color(0xF1F0F5));
        g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        g2.setColor(active ? Theme.PRIMARY : Theme.FIELD_LINE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);

        int cy = h / 2;
        g2.setColor(ICON);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(13, cy - 5, 14, 13, 3, 3);
        g2.drawLine(13, cy - 1, 27, cy - 1);
        g2.drawLine(18, cy - 8, 18, cy - 4);
        g2.drawLine(22, cy - 8, 22, cy - 4);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = selected != null ? DateUtils.formatDate(selected) : "Pilih tanggal";
        g2.setColor(selected != null && isEnabled() ? Theme.TEXT : Theme.MUTED);
        g2.drawString(text, 38, (h - fm.getHeight()) / 2 + fm.getAscent());

        g2.setColor(isEnabled() ? new Color(0x6B6780) : new Color(0xC3C0CC));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int ax = w - 16;
        g2.drawPolyline(new int[]{ax - 4, ax, ax + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
        g2.dispose();
    }

    // ---------- kalender popup ----------

    private class CalendarPanel extends JPanel {
        private YearMonth shown = YearMonth.now();
        private final JLabel title = new JLabel("", JLabel.CENTER);
        private final DayGrid grid = new DayGrid();
        private TextLink todayLink;

        CalendarPanel() {
            super(new BorderLayout(0, 8));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));

            title.setFont(Theme.font(Font.BOLD, 14));
            title.setForeground(Theme.TEXT);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            left.setOpaque(false);
            left.add(new NavButton(-1, true, () -> showMonth(shown.minusYears(1))));
            left.add(new NavButton(-1, false, () -> showMonth(shown.minusMonths(1))));

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            right.setOpaque(false);
            right.add(new NavButton(1, false, () -> showMonth(shown.plusMonths(1))));
            right.add(new NavButton(1, true, () -> showMonth(shown.plusYears(1))));

            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.add(left, BorderLayout.WEST);
            header.add(title, BorderLayout.CENTER);
            header.add(right, BorderLayout.EAST);

            JPanel footer = new JPanel(new BorderLayout());
            footer.setOpaque(false);
            footer.setBorder(BorderFactory.createEmptyBorder(2, 6, 0, 6));
            footer.add(new TextLink("Hapus", () -> {
                clear();
                popup.setVisible(false);
            }), BorderLayout.WEST);
            todayLink = new TextLink("Hari ini", () -> {
                setDate(LocalDate.now());
                popup.setVisible(false);
            });
            footer.add(todayLink, BorderLayout.EAST);

            add(header, BorderLayout.NORTH);
            add(grid, BorderLayout.CENTER);
            add(footer, BorderLayout.SOUTH);
            showMonth(shown);
        }

        void showMonth(YearMonth ym) {
            shown = ym;
            title.setText(MONTHS[ym.getMonthValue() - 1] + " " + ym.getYear());
            todayLink.setActive(isSelectable(LocalDate.now()));
            grid.repaint();
        }

        /** Grid nama hari + 6 baris tanggal (selalu 6 baris agar ukuran popup tidak berubah). */
        private class DayGrid extends JComponent {
            private static final int CELL_W = 40;
            private static final int CELL_H = 36;
            private static final int HEAD_H = 28;
            private int hover = -1;

            DayGrid() {
                setPreferredSize(new Dimension(CELL_W * 7, HEAD_H + CELL_H * 6));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                MouseAdapter m = new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        int idx = cellAt(e.getX(), e.getY());
                        LocalDate hd = dateAt(idx);
                        if (hd == null || !isSelectable(hd)) idx = -1;   // tanggal nonaktif tidak di-hover
                        if (idx != hover) {
                            hover = idx;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = -1;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        LocalDate d = dateAt(cellAt(e.getX(), e.getY()));
                        if (d != null && isSelectable(d)) {
                            setDate(d);
                            popup.setVisible(false);
                        }
                    }
                };
                addMouseListener(m);
                addMouseMotionListener(m);
            }

            private int cellAt(int x, int y) {
                if (y < HEAD_H || x < 0 || x >= CELL_W * 7) return -1;
                int row = (y - HEAD_H) / CELL_H;
                if (row > 5) return -1;
                return row * 7 + x / CELL_W;
            }

            private LocalDate dateAt(int idx) {
                if (idx < 0) return null;
                int offset = shown.atDay(1).getDayOfWeek().getValue() % 7;   // minggu = kolom 0
                int day = idx - offset + 1;
                if (day < 1 || day > shown.lengthOfMonth()) return null;
                return shown.atDay(day);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.aa(g);
                LocalDate today = LocalDate.now();

                g2.setFont(Theme.font(Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.MUTED);
                for (int c = 0; c < 7; c++) {
                    int tx = c * CELL_W + (CELL_W - fm.stringWidth(WEEKDAYS[c])) / 2;
                    g2.drawString(WEEKDAYS[c], tx, (HEAD_H - fm.getHeight()) / 2 + fm.getAscent());
                }

                for (int idx = 0; idx < 42; idx++) {
                    LocalDate d = dateAt(idx);
                    if (d == null) continue;
                    int x = (idx % 7) * CELL_W, y = HEAD_H + (idx / 7) * CELL_H;
                    boolean isSelected = d.equals(selected);
                    boolean ok = isSelectable(d);

                    if (isSelected) {
                        g2.setColor(Theme.PRIMARY);
                        g2.fillRoundRect(x + 3, y + 2, CELL_W - 6, CELL_H - 4, 12, 12);
                    } else if (ok && idx == hover) {
                        g2.setColor(HOVER_BG);
                        g2.fillRoundRect(x + 3, y + 2, CELL_W - 6, CELL_H - 4, 12, 12);
                    }
                    if (!isSelected && ok && d.equals(today)) {
                        g2.setColor(Theme.PRIMARY);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(x + 3, y + 2, CELL_W - 7, CELL_H - 5, 12, 12);
                    }

                    g2.setFont(Theme.font(isSelected ? Font.BOLD : Font.PLAIN, 13));
                    fm = g2.getFontMetrics();
                    String s = String.valueOf(d.getDayOfMonth());
                    g2.setColor(isSelected ? Color.WHITE : (ok ? Theme.TEXT : new Color(0xC3C0CC)));
                    g2.drawString(s, x + (CELL_W - fm.stringWidth(s)) / 2,
                            y + (CELL_H - fm.getHeight()) / 2 + fm.getAscent());
                }
                g2.dispose();
            }
        }
    }

    /** Tombol panah pindah bulan (satu panah) atau pindah tahun (panah ganda). */
    private static class NavButton extends JComponent {
        private final int dir;
        private final boolean dbl;
        private boolean hover;

        NavButton(int dir, boolean dbl, Runnable action) {
            this.dir = dir;
            this.dbl = dbl;
            setPreferredSize(new Dimension(28, 28));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            g2.setColor(hover ? Theme.PRIMARY : ICON);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2, cy = getHeight() / 2;
            int[] offsets = dbl ? new int[]{-3, 3} : new int[]{0};
            for (int off : offsets) {
                int ox = cx + off;
                g2.drawPolyline(new int[]{ox - dir * 2, ox + dir * 2, ox - dir * 2},
                        new int[]{cy - 5, cy, cy + 5}, 3);
            }
            g2.dispose();
        }
    }

    /** Teks aksi kecil di bawah kalender ("Hapus", "Hari ini"). */
    private static class TextLink extends JLabel {
        private boolean active = true;

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Theme.PRIMARY : Theme.MUTED);
            setCursor(Cursor.getPredefinedCursor(active ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        TextLink(String text, Runnable action) {
            super(text);
            setFont(Theme.font(Font.BOLD, 12));
            setForeground(Theme.PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(4, 2, 2, 2));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (active) setForeground(new Color(0x5B21B6));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (active) setForeground(Theme.PRIMARY);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (active) action.run();
                }
            });
        }
    }
}
