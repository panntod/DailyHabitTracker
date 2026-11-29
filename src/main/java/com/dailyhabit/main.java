package com.dailyhabit;

import com.dailyhabit.view.LoginFrame;

import javax.swing.SwingUtilities;

/** Entry point aplikasi. */
public class main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
