package com.dailyhabit;

import com.dailyhabit.config.DatabaseConnection;
import com.dailyhabit.view.LoginFrame;

import javax.swing.*;

public class main {
    public static void main(String[] args) {
        // Tampilan memakai komponen kustom (Theme, gradasi, kartu membulat), sehingga
        // Look and Feel sistem tidak dipakai agar hasilnya sama di semua OS.

        // Cek koneksi basis data saat startup
        boolean dbConnected = DatabaseConnection.getInstance().testConnection();
        if (!dbConnected) {
            System.err.println("Peringatan: Tidak dapat terhubung ke PostgreSQL database!");
        } else {
            System.out.println("Koneksi ke PostgreSQL database berhasil terhubung.");
        }

        // Tampilkan LoginFrame di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            if (!dbConnected) {
                JOptionPane.showMessageDialog(loginFrame,
                        "Peringatan: Gagal terhubung ke database PostgreSQL.\n" +
                        "Pastikan PostgreSQL aktif dan database 'daily_habit_tracker' telah dibuat.\n" +
                        "Cek file application.properties atau environment variable.",
                        "Koneksi Database Gagal",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
