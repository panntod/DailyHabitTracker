package com.dailyhabit.view.components;

import com.dailyhabit.util.DateUtils;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;

/** Header putih berisi sapaan personal dan tanggal hari ini. */
public class HeaderPanel extends JPanel {

    public HeaderPanel(String userName) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                new EmptyBorder(15, 24, 15, 24)));
        JLabel greeting = new JLabel("Halo, " + userName);
        greeting.setFont(Theme.font(Font.BOLD, 18));
        greeting.setForeground(Theme.TEXT);
        JLabel date = new JLabel(DateUtils.formatLong(LocalDate.now()));
        date.setFont(Theme.font(Font.PLAIN, 13));
        date.setForeground(Theme.MUTED);
        add(greeting, BorderLayout.WEST);
        add(date, BorderLayout.EAST);
    }
}
