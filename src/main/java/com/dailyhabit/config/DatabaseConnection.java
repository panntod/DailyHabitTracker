package com.dailyhabit.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton database connection manager supporting environment variables
 * with fallback to application.properties.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load application.properties: " + e.getMessage());
        }

        String host = getEnvOrProp("DB_HOST", props.getProperty("db.host", "localhost"));
        String port = getEnvOrProp("DB_PORT", props.getProperty("db.port", "5432"));
        String dbName = getEnvOrProp("DB_NAME", props.getProperty("db.name", "daily_habit_tracker"));
        this.user = getEnvOrProp("DB_USER", props.getProperty("db.user", System.getProperty("user.name", "postgres")));
        this.password = getEnvOrProp("DB_PASSWORD", props.getProperty("db.password", "postgres"));

        this.url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);

        // Load Driver
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found!", e);
        }
    }

    private String getEnvOrProp(String envKey, String fallback) {
        String val = System.getenv(envKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        return fallback != null ? fallback.trim() : "";
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (password.isEmpty()) {
            return DriverManager.getConnection(url, user, null);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }
}
