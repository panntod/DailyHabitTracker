package com.dailyhabit.view;

import com.dailyhabit.controller.AuthController;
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
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class RegisterFrame extends JFrame {
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final AuthController auth = new AuthController();
    private CustomButton btnRegister;

    public RegisterFrame() {
        setTitle("Daily Habit Tracker - Registrasi");
        setSize(480, 560);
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

        JLabel title = new JLabel("Buat Akun Baru");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Mulai bangun kebiasaan positifmu");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);

        Theme.styleField(txtName);
        Theme.styleField(txtUsername);
        Theme.styleField(txtPassword);

        g.gridy = 0; card.add(title, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); card.add(subtitle, g);
        g.insets = new Insets(3, 0, 3, 0);
        g.gridy = 2; card.add(fieldLabel("Nama"), g);
        g.gridy = 3; card.add(txtName, g);
        g.gridy = 4; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Username"), g);
        g.gridy = 5; g.insets = new Insets(3, 0, 3, 0); card.add(txtUsername, g);
        g.gridy = 6; g.insets = new Insets(10, 0, 3, 0); card.add(fieldLabel("Password"), g);
        g.gridy = 7; g.insets = new Insets(3, 0, 3, 0); card.add(txtPassword, g);

        btnRegister = new CustomButton("Daftar");
        CustomButton btnBack = new CustomButton("Kembali", Theme.PURPLE, new Color(0x9B5BE8));
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(btnRegister);
        buttons.add(btnBack);
        g.gridy = 8; g.insets = new Insets(22, 0, 0, 0); card.add(buttons, g);

        btnRegister.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(btnRegister);
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        background.add(card);
        add(background);
    }

    private void doRegister() {
        final String name = txtName.getText();
        final String username = txtUsername.getText();
        final String password = new String(txtPassword.getPassword());
        btnRegister.setEnabled(false);

        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                auth.register(name, username, password);
                return null;
            }
            @Override protected void done() {
                btnRegister.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(RegisterFrame.this,
                            "Registrasi berhasil. Silakan login.", "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);
                    new LoginFrame().setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    boolean userError = cause instanceof IllegalArgumentException;
                    JOptionPane.showMessageDialog(RegisterFrame.this, cause.getMessage(),
                            userError ? "Registrasi gagal" : "Kesalahan sistem",
                            userError ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.TEXT);
        return l;
    }
}
