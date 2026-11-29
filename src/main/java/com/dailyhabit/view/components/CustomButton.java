package com.dailyhabit.view.components;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tombol gradasi bersudut membulat dengan efek hover. */
public class CustomButton extends JButton {
    /** Pasangan warna untuk tombol sekunder (netral) dan tombol bahaya (hapus/keluar). */
    public static final Color[] NEUTRAL = {new Color(0x9AA0B4), new Color(0x7F86A0)};
    public static final Color[] DANGER = {new Color(0xF0617A), new Color(0xE03A5E)};
    public static final Color[] ACCENT = {Theme.PURPLE, new Color(0x9B5BE8)};

    private final Color c1;
    private final Color c2;
    private boolean hover;

    public CustomButton(String text) {
        this(text, Theme.PRIMARY, new Color(0x8E7BF7));
    }

    public CustomButton(String text, Color[] scheme) {
        this(text, scheme[0], scheme[1]);
    }

    public CustomButton(String text, Color c1, Color c2) {
        super(text);
        this.c1 = c1;
        this.c2 = c2;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(Theme.font(Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(140, 36));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** Ukuran lebih kecil untuk tombol di toolbar. */
    public CustomButton compact(int width) {
        setPreferredSize(new Dimension(width, 34));
        setFont(Theme.font(Font.BOLD, 12));
        return this;
    }

    /** Ukuran lebih besar untuk tombol utama di layar Login/Registrasi. */
    public CustomButton large() {
        setPreferredSize(new Dimension(120, 48));
        setFont(Theme.font(Font.BOLD, 15));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        if (isEnabled()) {
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), 0, c2));
        } else {
            g2.setColor(new Color(0xC9CDDB));
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        if (hover && isEnabled()) {
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
