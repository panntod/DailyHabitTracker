package com.dailyhabit.view.components;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Header putih berisi tombol hamburger, sapaan personal, tanggal hari ini, dan tombol muat ulang data. */
public class HeaderPanel extends JPanel {

    public HeaderPanel(String userName, Runnable onRefresh) {
        this(userName, onRefresh, null);
    }

    /** onToggleMenu: dipanggil saat hamburger diklik (null = tombol hamburger tidak ditampilkan). */
    public HeaderPanel(String userName, Runnable onRefresh, Runnable onToggleMenu) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                new EmptyBorder(11, 24, 11, 24)));

        JLabel greeting = new JLabel("Halo, " + userName);
        greeting.setFont(Theme.font(Font.BOLD, 18));
        greeting.setForeground(Theme.TEXT);

        String dateStr = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel date = new JLabel(dateStr);
        date.setFont(Theme.font(Font.PLAIN, 13));
        date.setForeground(Theme.MUTED);

        // kanan: tanggal (+ tombol refresh bila disediakan), rata tengah secara vertikal
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.CENTER;
        right.add(date, gc);
        if (onRefresh != null) {
            CustomButton refresh = new CustomButton("Refresh Data").compact(120);
            refresh.addActionListener(e -> onRefresh.run());
            gc.insets = new Insets(0, 14, 0, 0);
            right.add(refresh, gc);
        }

        // kiri: hamburger + sapaan
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        if (onToggleMenu != null) {
            HamburgerButton burger = new HamburgerButton();
            burger.addActionListener(e -> onToggleMenu.run());
            left.add(burger);
        }
        left.add(greeting);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }
}
