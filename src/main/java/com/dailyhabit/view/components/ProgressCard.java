package com.dailyhabit.view.components;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/** Kartu metrik gradasi (judul + nilai + keterangan) dengan lingkaran dekoratif. */
public class ProgressCard extends JPanel {
    private final JLabel valueLabel;
    private final Color c1;
    private final Color c2;

    public ProgressCard(String title, String value) {
        this(title, value, "", Theme.CARD_SCHEMES[0]);
    }

    public ProgressCard(String title, String value, String subtitle, Color[] scheme) {
        this.c1 = scheme[0];
        this.c2 = scheme[1];
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(20, 22, 18, 22));
        setPreferredSize(new Dimension(220, 140));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.font(Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);

        JLabel sub = new JLabel(subtitle);
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(new Color(255, 255, 255, 225));

        add(titleLabel);
        add(javax.swing.Box.createVerticalStrut(8));
        add(valueLabel);
        add(javax.swing.Box.createVerticalGlue());
        add(sub);
    }

    public void setValue(String value) { valueLabel.setText(value); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        int w = getWidth(), h = getHeight();
        Shape card = new RoundRectangle2D.Float(0, 0, w, h, 18, 18);
        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fill(card);
        g2.setClip(card);
        g2.setColor(new Color(255, 255, 255, 42));
        g2.fillOval(w - 120, -50, 200, 200);
        g2.setColor(new Color(255, 255, 255, 32));
        g2.fillOval(w - 80, h - 70, 160, 160);
        g2.dispose();
        super.paintComponent(g);
    }
}
