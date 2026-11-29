package com.dailyhabit.view;

import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.GradientPanel;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Theme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Daily Habit Tracker - Login");
        setSize(480, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel background = new GradientPanel(Theme.SIDEBAR_TOP, Theme.SIDEBAR_BOTTOM);
        background.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(28, 34, 34, 34));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 0, 3, 0);

        JLabel title = new JLabel("Daily Habit Tracker");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Masuk untuk melanjutkan");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);

        Theme.styleField(txtUsername);
        Theme.styleField(txtPassword);

        g.gridy = 0; card.add(title, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); card.add(subtitle, g);
        g.insets = new Insets(3, 0, 3, 0);
        g.gridy = 2; card.add(fieldLabel("Username"), g);
        g.gridy = 3; card.add(txtUsername, g);
        g.gridy = 4; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Password"), g);
        g.gridy = 5; g.insets = new Insets(3, 0, 3, 0); card.add(txtPassword, g);

        CustomButton btnLogin = new CustomButton("Login");
        CustomButton btnRegister = new CustomButton("Daftar", Theme.PURPLE, new Color(0x9B5BE8));
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(btnLogin);
        buttons.add(btnRegister);
        g.gridy = 6; g.insets = new Insets(22, 0, 0, 0); card.add(buttons, g);

        // TODO: panggil LoginController.login(...), lalu buka DashboardFrame
        btnLogin.addActionListener(e -> JOptionPane.showMessageDialog(this, "TODO: login"));
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        background.add(card);
        add(background);
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.TEXT);
        return l;
    }
}
