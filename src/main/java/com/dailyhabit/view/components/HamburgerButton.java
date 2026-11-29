package com.dailyhabit.view.components;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tombol ikon hamburger (tiga garis) untuk membuka/menutup sidebar. */
public class HamburgerButton extends JButton {
    private static final int SIZE = 34;
    private boolean hover;

    public HamburgerButton() {
        setPreferredSize(new Dimension(SIZE, SIZE));
        setMinimumSize(new Dimension(SIZE, SIZE));
        setMaximumSize(new Dimension(SIZE, SIZE));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Buka/tutup menu");
        getAccessibleContext().setAccessibleName("Buka atau tutup menu samping");
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        int w = getWidth(), h = getHeight();

        if (hover || getModel().isPressed()) {
            g2.setColor(getModel().isPressed() ? new Color(0xE0E3F0) : new Color(0xEEF0F8));
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        }

        g2.setColor(Theme.TEXT);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int lineW = 18, x1 = (w - lineW) / 2, x2 = x1 + lineW, cy = h / 2;
        g2.drawLine(x1, cy - 6, x2, cy - 6);
        g2.drawLine(x1, cy,     x2, cy);
        g2.drawLine(x1, cy + 6, x2, cy + 6);
        g2.dispose();
    }
}
