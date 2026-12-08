
package com.dailyhabit.view;

import com.dailyhabit.controller.LoginController;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.AuthBackground;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final LoginController loginController;

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);

    private final JLabel lblStatus =
            Theme.statusLabel("Silakan masukkan username dan password.");

    private CustomButton btnLogin;

    public LoginFrame() {
        loginController = new LoginController();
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
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(42, 48, 42, 48));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 0);

        // Header
        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Masuk untuk melanjutkan aktivitasmu"
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(Theme.MUTED);

        g.gridy = 0;
        g.insets = new Insets(0, 0, 8, 0);
        card.add(title, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 32, 0);
        card.add(subtitle, g);

        // Username
        Theme.styleAuthField(txtUsername);

        g.gridy = 2;
        g.insets = new Insets(0, 0, 10, 0);
        card.add(fieldLabel("Username"), g);

        g.gridy = 3;
        g.insets = new Insets(0, 0, 22, 0);
        card.add(txtUsername, g);

        // Password
        Theme.styleAuthField(txtPassword);

        g.gridy = 4;
        g.insets = new Insets(0, 0, 10, 0);
        card.add(fieldLabel("Password"), g);

        g.gridy = 5;
        g.insets = new Insets(0, 0, 12, 0);
        card.add(txtPassword, g);

        // Status
        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);

        g.gridy = 6;
        g.insets = new Insets(0, 0, 20, 0);
        card.add(lblStatus, g);

        // Primary button
        btnLogin = new CustomButton("Login").large().primary();

        g.gridy = 7;
        g.insets = new Insets(0, 0, 18, 0);
        card.add(btnLogin, g);

        // Register clickable text
        JLabel registerLink = createAuthLink("Daftar");

        JPanel registerPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 4, 0)
        );
        registerPanel.setOpaque(false);

        JLabel registerText = new JLabel("Belum punya akun?");
        registerText.setFont(Theme.font(Font.PLAIN, 13));
        registerText.setForeground(Theme.MUTED);

        registerPanel.add(registerText);
        registerPanel.add(registerLink);

        g.gridy = 8;
        g.insets = new Insets(0, 0, 0, 0);
        card.add(registerPanel, g);

        // Actions
        btnLogin.addActionListener(e -> executeLogin());

        txtUsername.addActionListener(e ->
                txtPassword.requestFocusInWindow()
        );

        txtPassword.addActionListener(e -> executeLogin());

        getRootPane().setDefaultButton(btnLogin);

        registerLink.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e
                    ) {
                        new RegisterFrame().setVisible(true);
                        dispose();
                    }
                }
        );

        setContentPane(new AuthBackground(card));
    }

    private JLabel createAuthLink(String text) {
        JLabel link = new JLabel(text);

        link.setFont(Theme.font(Font.BOLD, 13));
        link.setForeground(Theme.PURPLE);
        link.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        link.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e
                    ) {
                        link.setForeground(
                                Theme.PURPLE.darker()
                        );
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e
                    ) {
                        link.setForeground(Theme.PURPLE);
                    }
                }
        );

        return link;
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = Theme.fieldLabel(text);
        label.setFont(Theme.font(Font.BOLD, 13));
        return label;
    }

    private void executeLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(
                txtPassword.getPassword()
        ).trim();

        if (username.isEmpty() || password.isEmpty()) {
            setStatus(
                    "Username dan password tidak boleh kosong.",
                    Theme.ERROR
            );
            return;
        }

        setStatus("Memeriksa kredensial...", Theme.PRIMARY);
        btnLogin.setEnabled(false);

        loginController.handleLogin(
                username,
                password,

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

    private void setStatus(String text, Color color) {
        lblStatus.setText(text);
        lblStatus.setForeground(color);
    }
}
