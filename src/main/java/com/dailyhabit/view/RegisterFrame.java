package com.dailyhabit.view;

import com.dailyhabit.controller.LoginController;
import com.dailyhabit.view.components.CustomButton;
import com.dailyhabit.view.components.AuthBackground;
import com.dailyhabit.view.components.RoundedPanel;
import com.dailyhabit.view.components.Theme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class RegisterFrame extends JFrame {
    private final LoginController loginController;
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JLabel lblStatus = Theme.statusLabel("Lengkapi data formulir di atas.");
    private CustomButton btnRegister;

    public RegisterFrame() {
        this.loginController = new LoginController();
        initUI();
    }

    private void initUI() {
        setTitle("Registrasi - Daily Habit Tracker");
        setSize(1000, 800);
        setMinimumSize(new Dimension(560, 740));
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

        JLabel title = new JLabel("Buat Akun Baru");
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Mulai bangun kebiasaan positifmu");
        subtitle.setFont(Theme.font(Font.PLAIN, 16));
        subtitle.setForeground(Theme.MUTED);

        Theme.styleAuthField(txtName);
        Theme.styleAuthField(txtUsername);
        Theme.styleAuthField(txtPassword);

        g.gridy = 0; card.add(title, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); card.add(subtitle, g);
        g.insets = new Insets(3, 0, 3, 0);
        g.gridy = 2; card.add(fieldLabel("Nama Lengkap"), g);
        g.gridy = 3; card.add(txtName, g);
        g.gridy = 4; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Username"), g);
        g.gridy = 5; g.insets = new Insets(3, 0, 3, 0); card.add(txtUsername, g);
        g.gridy = 6; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Password"), g);
        g.gridy = 7; g.insets = new Insets(3, 0, 3, 0); card.add(txtPassword, g);

        g.gridy = 8; g.insets = new Insets(12, 0, 0, 0); card.add(lblStatus, g);

        btnRegister = new CustomButton("Daftar").large();
        CustomButton btnBack = new CustomButton("Kembali", CustomButton.ACCENT).large();
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(btnRegister);
        buttons.add(btnBack);
        g.gridy = 9; g.insets = new Insets(20, 0, 0, 0); card.add(buttons, g);

        btnRegister.addActionListener(e -> executeRegister());
        getRootPane().setDefaultButton(btnRegister);
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        setContentPane(new AuthBackground(card));
    }

    private void executeRegister() {
        String name = txtName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            setStatus("Semua kolom harus diisi.", Theme.ERROR);
            return;
        }

        setStatus("Mendaftarkan akun baru...", Theme.PRIMARY);
        btnRegister.setEnabled(false);

        loginController.handleRegister(name, username, password,
                user -> SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Registrasi berhasil. Silakan masuk.",
                            "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    new LoginFrame().setVisible(true);
                    dispose();
                }),
                errorMsg -> SwingUtilities.invokeLater(() -> {
                    setStatus(errorMsg, Theme.ERROR);
                    btnRegister.setEnabled(true);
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
