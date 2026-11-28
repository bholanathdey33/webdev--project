package com.hotel.util;

import java.net.URI;
import java.net.URISyntaxException;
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

    static String toJdbcUrl(String url) throws SQLException {
        if (!url.startsWith("postgresql://") && !url.startsWith("postgres://")) {
            return url;
        }

        try {
            URI uri = new URI(url);
            if (uri.getHost() == null) {
                throw new SQLException("DB_URL must be a valid PostgreSQL connection URI with a host");
            }

            String authority = uri.getRawAuthority();
            int credentialsEnd = authority.lastIndexOf('@');
            if (credentialsEnd >= 0) {
                authority = authority.substring(credentialsEnd + 1);
            }

            StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
                    .append(authority);
            if (uri.getRawPath() != null) {
                jdbcUrl.append(uri.getRawPath());
            }
            if (uri.getRawQuery() != null) {
                jdbcUrl.append('?').append(uri.getRawQuery());
            }
            return jdbcUrl.toString();
        } catch (URISyntaxException exception) {
            throw new SQLException("DB_URL must be a valid PostgreSQL connection URI", exception);
        }
    }

    private static String firstNonBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
