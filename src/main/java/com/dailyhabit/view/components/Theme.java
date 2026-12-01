package com.dailyhabit.view.components;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Palet warna, font, dan helper gaya untuk seluruh tampilan (hanya urusan
 * visual).
 */
public final class Theme {
    private Theme() {
    }

    public static final Color SIDEBAR_TOP = new Color(0x21B5E6);
    public static final Color SIDEBAR_BOTTOM = new Color(0x00063F);

    public static final Color SIDEBAR_DARK_TOP = new Color(0x202022);
    public static final Color SIDEBAR_DARK_BOTTOM = new Color(0x141416);
    public static final Color ACCENT_BLUE = new Color(0x0F7BFF);

    public static final Color BG = new Color(0xF7F6FA);
    public static final Color TEXT = new Color(0x292638);
    public static final Color MUTED = new Color(0x898596);
    public static final Color LINE = new Color(0xEAE7F0);
    public static final Color PRIMARY = new Color(0x7C3AED);
    public static final Color PURPLE = new Color(0x8B5CF6);
    public static final Color YELLOW = new Color(0xE6C530);
    public static final Color ERROR = new Color(0xDC4565);
    public static final Color FIELD_LINE = new Color(0xD5D9E6);

    /** Pasangan warna gradasi kartu: biru-ungu, ungu, kuning, biru langit. */
    public static final Color[][] CARD_SCHEMES = {
            { new Color(0x7B7FF5), new Color(0x9195F7) },
            { new Color(0xB86CF3), new Color(0x9E58EA) },
            { new Color(0xEBCB3C), new Color(0xDDBE30) },
            { new Color(0x27B6E0), new Color(0x1795CB) }
    };

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, 12).deriveFont(size);
    }

    /** Graphics2D dengan antialiasing. Caller wajib dispose(). */
    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 13));
        f.setForeground(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xD5D9E6), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    /** Kolom input versi besar untuk layar Login/Registrasi. */
    public static void styleAuthField(JTextField f) {
        f.setFont(font(Font.PLAIN, 15));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PRIMARY);

        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xE4E0EB), 1, true),
                BorderFactory.createEmptyBorder(13, 15, 13, 15)));
    }

    /** Label judul field pada form. */
    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(TEXT);
        return l;
    }

    /**
     * Label status satu baris (pesan info / error di bawah form atau di atas
     * tabel).
     */
    public static JLabel statusLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(MUTED);
        return l;
    }

    /** Combo-box satu kotak (lihat StyledComboBoxUI). Dipakai semua dropdown di aplikasi. */
    public static void styleCombo(JComboBox<?> c) {
        c.setFont(font(Font.PLAIN, 13));
        c.setForeground(TEXT);
        StyledComboBoxUI.install(c);
    }

    public static void styleSpinner(JSpinner s) {
        s.setFont(font(Font.PLAIN, 13));
        s.setBorder(new LineBorder(FIELD_LINE, 1, true));
        s.setPreferredSize(new java.awt.Dimension(s.getPreferredSize().width, 38));
        if (s.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
            tf.setFont(font(Font.PLAIN, 13));
            tf.setForeground(TEXT);
            tf.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            tf.setHorizontalAlignment(JTextField.LEFT);
        }
    }
}
