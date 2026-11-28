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
        String url = toJdbcUrl(requiredEnvironmentVariable("DB_URL"));
        String user = requiredEnvironmentVariable("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            throw new SQLException("Required database environment variable is not configured: DB_PASSWORD");
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("PostgreSQL JDBC driver not found", exception);
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException exception) {
            throw new SQLException(
                    "Unable to connect to PostgreSQL. Verify DB_URL, DB_USER, and DB_PASSWORD.", exception);
        }
    }

    static String toJdbcUrl(String url) throws SQLException {
        if (!url.startsWith("postgresql://") && !url.startsWith("postgres://")) {
            if (!url.startsWith("jdbc:postgresql:")) {
                throw new SQLException("DB_URL must be a PostgreSQL connection URI or JDBC URL");
            }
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

    private static String requiredEnvironmentVariable(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Required database environment variable is not configured: " + name);
        }
        return value.trim();
    }
}
