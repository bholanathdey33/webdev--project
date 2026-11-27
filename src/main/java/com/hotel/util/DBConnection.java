package com.hotel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String configuredUrl = firstNonBlank(System.getenv("DB_URL"),
                "jdbc:postgresql://localhost:5432/hotel_booking_db");
        String url = toJdbcUrl(configuredUrl);
        String user = firstNonBlank(System.getenv("DB_USER"), "postgres");
        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            password = "";
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("PostgreSQL JDBC driver not found", exception);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String toJdbcUrl(String url) {
        if (url.startsWith("postgresql://")) {
            return "jdbc:" + url;
        }
        if (url.startsWith("postgres://")) {
            return "jdbc:postgresql://" + url.substring("postgres://".length());
        }
        return url;
    }

    private static String firstNonBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
