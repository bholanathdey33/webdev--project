package com.hotel.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        try (Connection connection = DBConnection.getConnection()) {
            executeScript(connection, "/database/schema.sql");
            executeScript(connection, "/database/seed.sql");
            event.getServletContext().log("Database schema and default room data are ready.");
        } catch (IOException | SQLException exception) {
            event.getServletContext().log(
                    "Database initialization failed. Verify DB_URL, DB_USER, and DB_PASSWORD.", exception);
        }
    }

    private void executeScript(Connection connection, String resourcePath)
            throws IOException, SQLException {
        try (InputStream input = DatabaseInitializer.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IOException("Database script is missing from the application: " + resourcePath);
            }

            String script = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement statement = connection.createStatement()) {
                for (String command : script.split(";")) {
                    if (!command.isBlank()) {
                        statement.execute(command);
                    }
                }
            }
        }
    }
}
