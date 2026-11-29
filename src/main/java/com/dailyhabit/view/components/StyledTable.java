package com.dailyhabit.view.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Pembuat JTable bergaya modern + kartu pembungkusnya. Hanya urusan tampilan. */
public final class StyledTable {
    private StyledTable() {}

    /** statusColumn = indeks kolom yang ditampilkan sebagai badge berwarna (atau -1). */
    public static JTable create(String[] columns, Object[][] rows, int statusColumn) {
        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        t.setRowHeight(40);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(Theme.LINE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFont(Theme.font(Font.PLAIN, 12));
        t.setForeground(Theme.TEXT);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xEEF0FF));
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        });

        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(Color.WHITE);
                setForeground(Theme.TEXT);
                setFont(Theme.font(Font.BOLD, 12));
                setHorizontalAlignment(c == statusColumn || isCentered(tb, c) ? CENTER : LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                        new EmptyBorder(0, 10, 0, 10)));
                return this;
            }
        });

        if (statusColumn >= 0) {
            t.getColumnModel().getColumn(statusColumn).setCellRenderer(new BadgeRenderer());
        }
        return t;
    }

    /** Kartu putih berjudul yang membungkus tabel di dalam scroll pane. */
    public static RoundedPanel card(String title, JTable table) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.font(Font.BOLD, 16));
        lbl.setForeground(Theme.TEXT);

        card.add(lbl, BorderLayout.NORTH);
        card.add(scroll(table), BorderLayout.CENTER);
        return card;
    }

    /** Scroll pane transparan di atas latar halaman, untuk daftar kartu (HabitCard). */
    public static JScrollPane scrollList(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        slim(sp.getVerticalScrollBar(), Theme.BG);
        return sp;
    }

    /** Scroll pane bergaya (tanpa border, scrollbar tipis) untuk tabel. */
    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        slim(sp.getVerticalScrollBar());
        slim(sp.getHorizontalScrollBar());
        return sp;
    }

    // ---------- helper untuk tabel yang datanya berubah ----------

    /** Ganti seluruh isi tabel (dipanggil setelah data dari controller tiba). */
    public static void setRows(JTable table, Object[][] rows) {
        DefaultTableModel m = (DefaultTableModel) table.getModel();
        m.setRowCount(0);
        for (Object[] r : rows) m.addRow(r);
    }

    /** Lebar awal tiap kolom (urut sesuai kolom). */
    public static void setWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Ratakan tengah kolom tertentu (isi sel dan judul kolom). */
    public static void centerColumns(JTable table, int... cols) {
        java.util.Set<Integer> set = new java.util.HashSet<>();
        for (int c : cols) set.add(c);
        table.putClientProperty("centerCols", set);
        for (int c : cols) {
            if (table.getColumnModel().getColumn(c).getCellRenderer() instanceof BadgeRenderer) continue;
            table.getColumnModel().getColumn(c).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                               boolean foc, int r, int cc) {
                    Component comp = super.getTableCellRendererComponent(tb, v, sel, false, r, cc);
                    setHorizontalAlignment(CENTER);
                    setBorder(new EmptyBorder(0, 10, 0, 10));
                    return comp;
                }
            });
        }
    }

    private static boolean isCentered(JTable t, int col) {
        Object o = t.getClientProperty("centerCols");
        return o instanceof java.util.Set && ((java.util.Set<?>) o).contains(col);
    }

    // ---------- badge status ----------

    private static Color badgeColor(String label) {
        switch (label) {
            case "SELESAI": case "COMPLETED": case "YA": case "APPROVED": return new Color(0x7B80F0);
            case "BELUM": case "PENDING":    return new Color(0xB45DF0);
            case "TERLEWAT": case "TIDAK": case "REJECT":  return new Color(0xE3C527);
            default:                         return Theme.MUTED;
        }
    }

    private static class BadgeRenderer extends JPanel implements TableCellRenderer {
        private String text = "";

        BadgeRenderer() { setOpaque(true); }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean foc, int row, int col) {
            text = value == null ? "" : value.toString();
            setBackground(sel ? table.getSelectionBackground() : table.getBackground());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.aa(g);
            String label = text.toUpperCase();
            g2.setFont(Theme.font(Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int bw = 92, bh = 24;
            int x = (getWidth() - bw) / 2, y = (getHeight() - bh) / 2;
            g2.setColor(badgeColor(label));
            g2.fillRoundRect(x, y, bw, bh, 5, 5);
            g2.setColor(Color.WHITE);
            g2.drawString(label, x + (bw - fm.stringWidth(label)) / 2,
                    y + (bh - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ---------- scrollbar tipis ----------

    private static void slim(JScrollBar bar) {
        slim(bar, Color.WHITE);
    }

    /** Scrollbar tipis dengan warna track tertentu (agar menyatu dengan latar). */
    public static void slim(JScrollBar bar, Color track) {
        bar.setPreferredSize(new Dimension(8, 8));
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(0xCDD1E0);
                trackColor = track;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(track);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = Theme.aa(g);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
                g2.dispose();
            }
        });
    }

    private static JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        return b;
    }
}
