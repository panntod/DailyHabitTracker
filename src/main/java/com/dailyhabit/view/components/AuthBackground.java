
package com.dailyhabit.view.components;

import javax.swing.*;
import java.awt.*;

public class AuthBackground extends JPanel {
    private final JComponent content;

    public AuthBackground(JComponent content) {
        this.content = content;

        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.weighty = 1;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;

        content.setPreferredSize(new Dimension(440, 560));

        add(content, g);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = Theme.aa(g);

        // Subtle purple accent
        g2.setColor(new Color(139, 92, 246, 18));
        g2.fillOval(
                getWidth() - 300,
                -150,
                400,
                400
        );

        g2.setColor(new Color(124, 58, 237, 12));
        g2.fillOval(
                -200,
                getHeight() - 250,
                400,
                400
        );

        g2.dispose();
    }
}
