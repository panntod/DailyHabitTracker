
package com.dailyhabit.view.components;

import javax.swing.JButton;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CustomButton extends JButton {

    public static final Color[] NEUTRAL = {
            new Color(0x9AA0B4),
            new Color(0x7F86A0)
    };

    public static final Color[] DANGER = {
            new Color(0xF0617A),
            new Color(0xE03A5E)
    };

    public static final Color[] ACCENT = {
            Theme.PURPLE,
            new Color(0x9B5BE8)
    };

    private final Color c1;
    private final Color c2;

    private boolean hover;
    private boolean ghostStyle;
    private boolean completedStyle;

    public CustomButton(String text) {
        this(text, Theme.PRIMARY, Theme.PRIMARY);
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
        ghostStyle = false;

        setForeground(Color.WHITE);
        setBorderPainted(false);

        repaint();
        return this;
    }

    /**
     * Completed button: solid gray (NEUTRAL), penanda aktivitas sudah selesai (tanpa efek hover).
     */
    public CustomButton completed() {
        completedStyle = true;
        repaint();
        return this;
    }

    /**
     * Ghost button: white background, purple border and text.
     */
    public CustomButton ghost() {
        ghostStyle = true;

        setForeground(Theme.PURPLE);
        setBorderPainted(false);

        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);

        int width = getWidth();
        int height = getHeight();
        int arc = 14;

        if (!isEnabled()) {
            g2.setColor(new Color(0xE5E7EF));
            g2.fillRoundRect(0, 0, width, height, arc, arc);

            setForeground(new Color(0xA3A7B5));
        } else if (completedStyle) {
            g2.setColor(NEUTRAL[0]);
            g2.fillRoundRect(0, 0, width, height, arc, arc);

            setForeground(Color.WHITE);
        } else if (ghostStyle) {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, width, height, arc, arc);

            g2.setColor(hover
                    ? Theme.PURPLE
                    : new Color(0xD8C4F3));

            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(
                    0, 0,
                    width - 1, height - 1,
                    arc, arc
            );

            setForeground(hover
                    ? Theme.PURPLE.darker()
                    : Theme.PURPLE);

        } else {
            g2.setColor(hover
                    ? new Color(0x9255D8)
                    : Theme.PURPLE);

            g2.fillRoundRect(0, 0, width, height, arc, arc);

            setForeground(Color.WHITE);
        }

        g2.dispose();

        super.paintComponent(g);
    }
}
