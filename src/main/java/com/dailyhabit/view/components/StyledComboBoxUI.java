package com.dailyhabit.view.components;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Tampilan JComboBox satu kotak: latar membulat + border tipis digambar sekali,
 * tombol panah tanpa border/latar sendiri (tidak ada "kotak dalam kotak"),
 * dan daftar popup yang senada dengan Theme.
 */
public class StyledComboBoxUI extends BasicComboBoxUI {
    private static final int ARC = 10;
    private static final int MIN_HEIGHT = 38;
    private static final Color DISABLED_BG = new Color(0xF1F0F5);

    @Override
    protected void installDefaults() {
        super.installDefaults();
        squareButton = false;   // lebar tombol panah ikut preferredSize (ramping), bukan persegi
    }

    @Override
    protected JButton createArrowButton() {
        return new ArrowButton();
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup p = new BasicComboPopup(comboBox) {
            @Override
            protected JScrollPane createScroller() {
                JScrollPane sp = super.createScroller();
                StyledTable.slim(sp.getVerticalScrollBar(), Color.WHITE);
                sp.setBorder(javax.swing.BorderFactory.createEmptyBorder());
                return sp;
            }
        };
        p.setBorder(new LineBorder(Theme.FIELD_LINE, 1));
        p.getList().setBackground(Color.WHITE);
        return p;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        return new Dimension(d.width, Math.max(d.height, MIN_HEIGHT));
    }

    /** Satu-satunya tempat kotak combo digambar. */
    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = Theme.aa(g);
        int w = c.getWidth(), h = c.getHeight();
        boolean enabled = comboBox.isEnabled();
        boolean active = enabled && (comboBox.hasFocus() || comboBox.isPopupVisible());

        g2.setColor(enabled ? Color.WHITE : DISABLED_BG);
        g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        g2.setColor(active ? Theme.PRIMARY : Theme.FIELD_LINE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        g2.dispose();

        paintCurrentValue(g, rectangleForCurrentValue(), false);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        // sengaja kosong: latar sudah digambar di paint()
    }

    @Override
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        @SuppressWarnings("unchecked")
        javax.swing.ListCellRenderer<Object> r = (javax.swing.ListCellRenderer<Object>) comboBox.getRenderer();
        Component comp = r.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
        comp.setFont(comboBox.getFont());
        comp.setForeground(comboBox.isEnabled() ? Theme.TEXT : Theme.MUTED);
        if (comp instanceof JComponent) ((JComponent) comp).setOpaque(false);
        currentValuePane.paintComponent(g, comp, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
    }

    // ---------- tombol panah ----------

    private static class ArrowButton extends JButton {
        ArrowButton() {
            setBorder(null);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(24, MIN_HEIGHT));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            g2.setColor(isEnabled() ? new Color(0x6B6780) : new Color(0xC3C0CC));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2, cy = getHeight() / 2;
            g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
            g2.dispose();
        }
    }

    // ---------- renderer item ----------

    /**
     * Item popup lega. Item yang sedang di-hover (JList popup memindahkan seleksi mengikuti mouse)
     * atau dipilih lewat keyboard diwarnai ungu tema dengan teks putih.
     * Nilai terpilih di kotak combo (index -1) tanpa padding dan tanpa latar.
     */
    public static class ItemRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, selected, false);
            setBorder(index < 0 ? new EmptyBorder(0, 0, 0, 0) : new EmptyBorder(7, 10, 7, 10));
            // Renderer ini dipakai bersama oleh kotak combo (index -1, latar transparan) dan item popup.
            // Opaque harus diatur ulang tiap kali, kalau tidak latar item popup tidak pernah tergambar.
            setOpaque(index >= 0);
            if (index >= 0) {
                setBackground(selected ? Theme.PRIMARY : Color.WHITE);
                setForeground(selected ? Color.WHITE : Theme.TEXT);
            }
            return this;
        }
    }

    public static void install(JComboBox<?> c) {
        c.setUI(new StyledComboBoxUI());
        c.setRenderer(new ItemRenderer());
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(0, 10, 0, 0));
        c.setMaximumRowCount(8);
    }
}
