package com.dailyhabit.view.components;

import javax.swing.JButton;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class CustomButton extends JButton {

    public enum Style {
        SOLID,
        OUTLINE,
        COMPLETED
    }

    public static final Color[] PRIMARY = {
            Theme.PURPLE,
            Theme.PRIMARY
    };

    public static final Color[] NEUTRAL = {
            new Color(0x64748B),
            new Color(0x475569)
    };

    public static final Color[] DANGER = {
            new Color(0xEF4444),
            new Color(0xDC2626)
    };

    public static final Color[] ACCENT = {
            Theme.PURPLE,
            new Color(0x7C3AED)
    };

    private static final Color COMPLETED_BG = new Color(0x9AA0B4);
    private static final Color DISABLED_BG = new Color(0xE5E7EF);
    private static final Color DISABLED_FG = new Color(0xA3A7B5);
    private static final Color OUTLINE_NEUTRAL_BORDER = new Color(0xCBD5E1);
    private static final Color OUTLINE_NEUTRAL_FG = new Color(0x475569);

    private Color c1;
    private Color c2;

    private boolean hover;
    private Style style = Style.SOLID;

    public CustomButton(String text) {
        this(text, PRIMARY[0], PRIMARY[1]);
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
        });
    }

    public CustomButton compact(int width) {
        setPreferredSize(new Dimension(width, 36));
        setFont(Theme.font(Font.BOLD, 12));
        return this;
    }

    public CustomButton large() {
        setPreferredSize(new Dimension(120, 48));
        setFont(Theme.font(Font.BOLD, 14));
        return this;
    }

    /**
     * Primary button: solid purple.
     */
    public CustomButton primary() {
        this.c1 = PRIMARY[0];
        this.c2 = PRIMARY[1];
        this.style = Style.SOLID;
        updateForeground(Color.WHITE);
        repaint();
        return this;
    }

    /**
     * Danger button: solid red (untuk aksi hapus/destruktif).
     */
    public CustomButton danger() {
        this.c1 = DANGER[0];
        this.c2 = DANGER[1];
        this.style = Style.SOLID;
        updateForeground(Color.WHITE);
        repaint();
        return this;
    }

    /**
     * Completed button: solid gray, penanda aktivitas sudah selesai (tanpa efek hover).
     */
    public CustomButton completed() {
        this.style = Style.COMPLETED;
        updateForeground(Color.WHITE);
        repaint();
        return this;
    }

    /**
     * Outliner button: latar putih dengan garis tepi dan teks mengikuti skema warna tombol.
     * Gunakan skema {@link #NEUTRAL} untuk tombol sekunder seperti Batal/Tidak/Reset.
     */
    public CustomButton outline() {
        this.style = Style.OUTLINE;
        updateForeground(isNeutralScheme() ? OUTLINE_NEUTRAL_FG : c1);
        repaint();
        return this;
    }

    /**
     * Alias dari {@link #outline()} untuk kompatibilitas pemanggil yang sudah ada.
     */
    public CustomButton ghost() {
        return outline();
    }

    private boolean isNeutralScheme() {
        return NEUTRAL[0].equals(c1) && NEUTRAL[1].equals(c2);
    }

    private void updateForeground(Color fg) {
        if (!fg.equals(getForeground())) {
            setForeground(fg);
        }
    }

    private static Color blend(Color a, Color b, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(a.getRed() * inv + b.getRed() * ratio);
        int g = Math.round(a.getGreen() * inv + b.getGreen() * ratio);
        int bl = Math.round(a.getBlue() * inv + b.getBlue() * ratio);
        return new Color(r, g, bl);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);

        int width = getWidth();
        int height = getHeight();
        int arc = 14;

        if (!isEnabled()) {
            if (style == Style.OUTLINE) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, width, height, arc, arc);
                g2.setColor(new Color(0xE2E8F0));
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, width - 1.5f, height - 1.5f, arc, arc));
                updateForeground(DISABLED_FG);
            } else {
                g2.setColor(DISABLED_BG);
                g2.fillRoundRect(0, 0, width, height, arc, arc);
                updateForeground(DISABLED_FG);
            }
        } else if (style == Style.COMPLETED) {
            g2.setColor(COMPLETED_BG);
            g2.fillRoundRect(0, 0, width, height, arc, arc);
            updateForeground(Color.WHITE);
        } else if (style == Style.OUTLINE) {
            boolean neutral = isNeutralScheme();
            Color bg = hover ? blend(Color.WHITE, c1, 0.08f) : Color.WHITE;
            Color borderColor = neutral
                    ? (hover ? c1 : OUTLINE_NEUTRAL_BORDER)
                    : (hover ? c2 : c1);
            Color fg = neutral
                    ? (hover ? Theme.TEXT : OUTLINE_NEUTRAL_FG)
                    : (hover ? c2 : c1);

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, width, height, arc, arc);

            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, width - 1.5f, height - 1.5f, arc, arc));

            updateForeground(fg);
        } else {
            g2.setColor(hover ? c2 : c1);
            g2.fillRoundRect(0, 0, width, height, arc, arc);
            updateForeground(Color.WHITE);
        }

        g2.dispose();

        super.paintComponent(g);
    }
}
