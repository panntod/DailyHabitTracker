package com.dailyhabit.view;

import com.dailyhabit.controller.LoginController;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.AuthBackground;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Theme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private final LoginController loginController;
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JLabel lblStatus = Theme.statusLabel("Silakan masukkan username dan password.");
    private CustomButton btnLogin;

    public LoginFrame() {
        this.loginController = new LoginController();
        initUI();
    }

    private void initUI() {
        setTitle("Login - Daily Habit Tracker");
        setSize(1000, 720);
        setMinimumSize(new Dimension(560, 640));
        setResizable(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        RoundedPanel card = new RoundedPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(40, 48, 44, 48));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 0, 3, 0);

        JLabel title = new JLabel("Daily Habit Tracker");
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Masuk untuk melanjutkan");
        subtitle.setFont(Theme.font(Font.PLAIN, 16));
        subtitle.setForeground(Theme.MUTED);

        Theme.styleAuthField(txtUsername);
        Theme.styleAuthField(txtPassword);

        g.gridy = 0; card.add(title, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); card.add(subtitle, g);
        g.insets = new Insets(3, 0, 3, 0);
        g.gridy = 2; card.add(fieldLabel("Username"), g);
        g.gridy = 3; card.add(txtUsername, g);
        g.gridy = 4; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Password"), g);
        g.gridy = 5; g.insets = new Insets(3, 0, 3, 0); card.add(txtPassword, g);

        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);
        g.gridy = 6; g.insets = new Insets(12, 0, 0, 0); card.add(lblStatus, g);

        btnLogin = new CustomButton("Login").large();
        CustomButton btnRegister = new CustomButton("Daftar", CustomButton.ACCENT).large();
        CustomButton btnExit = new CustomButton("Keluar", CustomButton.NEUTRAL).large();
        JPanel buttons = new JPanel(new GridLayout(1, 3, 12, 0));
        buttons.setOpaque(false);
        buttons.add(btnLogin);
        buttons.add(btnRegister);
        buttons.add(btnExit);
        g.gridy = 7; g.insets = new Insets(20, 0, 0, 0); card.add(buttons, g);

        btnLogin.addActionListener(e -> executeLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> executeLogin());
        getRootPane().setDefaultButton(btnLogin);
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        btnExit.addActionListener(e -> System.exit(0));

        setContentPane(new AuthBackground(card));
    }

    private void executeLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            setStatus("Username dan password tidak boleh kosong.", Theme.ERROR);
            return;
        }

        setStatus("Memeriksa kredensial...", Theme.PRIMARY);
        btnLogin.setEnabled(false);

        loginController.handleLogin(username, password,
                user -> SwingUtilities.invokeLater(() -> {
                    new DashboardFrame().setVisible(true);
                    dispose();
                }),
                errorMsg -> SwingUtilities.invokeLater(() -> {
                    setStatus(errorMsg, Theme.ERROR);
                    btnLogin.setEnabled(true);
                })
        );
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = Theme.fieldLabel(text);
        l.setFont(Theme.font(Font.BOLD, 14));
        return l;
    }

    private void setStatus(String text, Color color) {
        lblStatus.setText(text);
        lblStatus.setForeground(color);
    }
}
