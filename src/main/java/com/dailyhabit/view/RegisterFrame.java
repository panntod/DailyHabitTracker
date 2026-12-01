
package com.dailyhabit.view;

import com.dailyhabit.controller.LoginController;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.AuthBackground;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private final LoginController loginController;

    private final JTextField txtName = new JTextField(20);
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);

    private final JLabel lblStatus =
            Theme.statusLabel("Lengkapi data formulir di atas.");

    private CustomButton btnRegister;

    public RegisterFrame() {
        loginController = new LoginController();
        initUI();
    }

    private void initUI() {
        setTitle("Registrasi - Daily Habit Tracker");
        setSize(1000, 800);
        setMinimumSize(new Dimension(560, 740));
        setResizable(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main card
        RoundedPanel card = new RoundedPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(40, 48, 40, 48));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        // Header
        JLabel title = new JLabel("Buat Akun Baru");
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Mulai bangun kebiasaan positifmu"
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(Theme.MUTED);

        g.gridy = 0;
        g.insets = new Insets(0, 0, 8, 0);
        card.add(title, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 28, 0);
        card.add(subtitle, g);

        // Name
        Theme.styleAuthField(txtName);

        g.gridy = 2;
        g.insets = new Insets(0, 0, 10, 0);
        card.add(fieldLabel("Nama Lengkap"), g);

        g.gridy = 3;
        g.insets = new Insets(0, 0, 20, 0);
        card.add(txtName, g);

        // Username
        Theme.styleAuthField(txtUsername);

        g.gridy = 4;
        g.insets = new Insets(0, 0, 10, 0);
        card.add(fieldLabel("Username"), g);

        g.gridy = 5;
        g.insets = new Insets(0, 0, 20, 0);
        card.add(txtUsername, g);

        // Password
        Theme.styleAuthField(txtPassword);

        g.gridy = 6;
        g.insets = new Insets(0, 0, 10, 0);
        card.add(fieldLabel("Password"), g);

        g.gridy = 7;
        g.insets = new Insets(0, 0, 12, 0);
        card.add(txtPassword, g);

        // Status
        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);

        g.gridy = 8;
        g.insets = new Insets(0, 0, 20, 0);
        card.add(lblStatus, g);

        // Primary button
        btnRegister = new CustomButton("Daftar")
                .large()
                .primary();

        g.gridy = 9;
        g.insets = new Insets(0, 0, 18, 0);
        card.add(btnRegister, g);

        // Login clickable text
        JPanel loginPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 4, 0)
        );
        loginPanel.setOpaque(false);

        JLabel loginText = new JLabel("Sudah punya akun?");
        loginText.setFont(Theme.font(Font.PLAIN, 13));
        loginText.setForeground(Theme.MUTED);

        JLabel loginLink = createAuthLink("Login");

        loginPanel.add(loginText);
        loginPanel.add(loginLink);

        g.gridy = 10;
        g.insets = new Insets(0, 0, 0, 0);
        card.add(loginPanel, g);

        // Actions
        btnRegister.addActionListener(e -> executeRegister());

        getRootPane().setDefaultButton(btnRegister);

        loginLink.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e
                    ) {
                        new LoginFrame().setVisible(true);
                        dispose();
                    }
                }
        );

        setContentPane(new AuthBackground(card));
    }

    /**
     * Clickable authentication link.
     */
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

    /**
     * Register process.
     * Original controller logic is preserved.
     */
    private void executeRegister() {
        String name = txtName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(
                txtPassword.getPassword()
        ).trim();

        if (name.isEmpty()
                || username.isEmpty()
                || password.isEmpty()) {

            setStatus(
                    "Semua kolom harus diisi.",
                    Theme.ERROR
            );
            return;
        }

        setStatus(
                "Mendaftarkan akun baru...",
                Theme.PRIMARY
        );

        btnRegister.setEnabled(false);

        loginController.handleRegister(
                name,
                username,
                password,

                user -> SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            this,
                            "Registrasi berhasil. Silakan masuk.",
                            "Informasi",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    new LoginFrame().setVisible(true);
                    dispose();
                }),

                errorMsg -> SwingUtilities.invokeLater(() -> {
                    setStatus(errorMsg, Theme.ERROR);
                    btnRegister.setEnabled(true);
                })
        );
    }

    private void setStatus(String text, Color color) {
        lblStatus.setText(text);
        lblStatus.setForeground(color);
    }
}
