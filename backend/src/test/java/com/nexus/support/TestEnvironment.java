package com.nexus.support;

import java.sql.DriverManager;

public final class TestEnvironment {

    private TestEnvironment() {
    }

    public static boolean postgresAvailable() {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/nexus");
        String username = System.getenv().getOrDefault("DB_USERNAME", "nexus");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "nexus");
        try (var connection = DriverManager.getConnection(url, username, password)) {
            return connection.isValid(2);
        } catch (Exception ignored) {
            return false;
        }
    }
}
