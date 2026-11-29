package com.dailyhabit.view.components;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/** Kartu putih bersudut membulat dengan bayangan halus. */
public class RoundedPanel extends JPanel {
    private static final int ARC = 18;

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(0, 0, 0, 10));
        g2.fillRoundRect(1, 3, w - 2, h - 3, ARC, ARC);
        g2.setColor(new Color(0, 0, 0, 14));
        g2.fillRoundRect(2, 2, w - 4, h - 4, ARC, ARC);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 2, h - 4, ARC, ARC);
        g2.dispose();
        super.paintComponent(g);
    }
}
