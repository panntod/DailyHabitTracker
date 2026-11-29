package com.dailyhabit.view.components;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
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

/**
 * Kartu metrik gradasi (judul + nilai + keterangan) dengan lingkaran dekoratif.
 * Bila showProgress = true, ditambah bar progres putih tipis di bagian bawah.
 */
public class ProgressCard extends JPanel {
    private final JLabel valueLabel;
    private final JLabel subLabel;
    private final PercentBar bar;
    private final Color c1;
    private final Color c2;

    public ProgressCard(String title, String value, String subtitle, Color[] scheme) {
        this(title, value, subtitle, scheme, false);
    }

    public ProgressCard(String title, String value, String subtitle, Color[] scheme, boolean showProgress) {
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

        subLabel = new JLabel(subtitle);
        subLabel.setFont(Theme.font(Font.PLAIN, 12));
        subLabel.setForeground(new Color(255, 255, 255, 225));

        add(titleLabel);
        add(Box.createVerticalStrut(8));
        add(valueLabel);
        add(Box.createVerticalGlue());
        add(subLabel);

        if (showProgress) {
            bar = new PercentBar();
            add(Box.createVerticalStrut(8));
            add(bar);
        } else {
            bar = null;
        }
    }

    public void setValue(String value) { valueLabel.setText(value); }

    /** Perbarui nilai, keterangan, dan (jika ada) bar progres. */
    public void updateData(String value, String subtitle, int progressPercent) {
        valueLabel.setText(value);
        if (subtitle != null) subLabel.setText(subtitle);
        if (bar != null) bar.setPercent(progressPercent);
    }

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

    /** Bar progres putih di atas latar gradasi kartu. */
    private static class PercentBar extends JComponent {
        private int percent;

        PercentBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 8));
            setMinimumSize(new Dimension(0, 8));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        void setPercent(int p) {
            percent = Math.max(0, Math.min(100, p));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.aa(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillRoundRect(0, 0, w, h, h, h);
            int fw = w * percent / 100;
            if (fw > 0) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, Math.max(fw, h), h, h, h);
            }
            g2.dispose();
        }
    }
}
