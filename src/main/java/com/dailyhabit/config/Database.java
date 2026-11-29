package com.dailyhabit.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengaturan koneksi PostgreSQL. Pemakaian: {@code try (Connection c = Database.connect()) { ... }}
 *
 * Nilai dibaca dengan urutan prioritas:
 *   1. environment variable (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD)
 *   2. file application.properties
 *   3. nilai default di bawah
 */
public final class Database {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties file = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/application.properties")) {
            if (in != null) file.load(in);
        } catch (Exception ignored) {
            // file tidak ada / tidak terbaca: pakai env atau default
        }
        String host = setting("DB_HOST", file.getProperty("db.host"), "localhost");
        String port = setting("DB_PORT", file.getProperty("db.port"), "5432");
        String name = setting("DB_NAME", file.getProperty("db.name"), "daily_habit_tracker");
        USER = setting("DB_USER", file.getProperty("db.user"), "postgres");
        PASSWORD = setting("DB_PASSWORD", file.getProperty("db.password"), "");
        URL = "jdbc:postgresql://" + host + ":" + port + "/" + name;
    }

    private Database() {}

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (pakai try-with-resources). */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Ambil dari environment variable, kalau kosong dari file, kalau kosong lagi pakai default. */
    private static String setting(String envName, String fileValue, String defaultValue) {
        String env = System.getenv(envName);
        if (env != null && !env.isBlank()) return env;
        if (fileValue != null && !fileValue.isBlank()) return fileValue;
        return defaultValue;
    }
}
