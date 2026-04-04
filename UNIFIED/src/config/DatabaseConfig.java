package config;

import java.io.InputStream;
import java.util.Properties;

/**
 * Database Configuration Manager
 * Reads database connection settings from config/database.properties
 * Provides centralized configuration management for scalability
 */
public class DatabaseConfig {

    private static final Properties properties = new Properties();
    private static boolean loaded = false;

    // Default fallback values
    private static final String DEFAULT_DRIVER = "oracle.jdbc.OracleDriver";
    private static final String DEFAULT_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String DEFAULT_USERNAME = "ticket_admin";
    private static final String DEFAULT_PASSWORD = "ticket";

    /**
     * Load configuration from properties file
     */
    private static void loadConfig() {
        if (loaded) return;

        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("../config/database.properties")) {

            if (input != null) {
                properties.load(input);
                System.out.println("✓ Database configuration loaded from properties file");
            } else {
                System.out.println("⚠ Properties file not found, using default configuration");
            }

        } catch (Exception e) {
            System.out.println("⚠ Error loading config file: " + e.getMessage());
            System.out.println("  Using default configuration");
        }

        loaded = true;
    }

    /**
     * Get database driver class name
     */
    public static String getDriver() {
        loadConfig();
        return properties.getProperty("db.driver", DEFAULT_DRIVER);
    }

    /**
     * Get database connection URL
     */
    public static String getUrl() {
        loadConfig();
        return properties.getProperty("db.url", DEFAULT_URL);
    }

    /**
     * Get database username
     */
    public static String getUsername() {
        loadConfig();
        return properties.getProperty("db.username", DEFAULT_USERNAME);
    }

    /**
     * Get database password
     */
    public static String getPassword() {
        loadConfig();
        return properties.getProperty("db.password", DEFAULT_PASSWORD);
    }

    /**
     * Get connection timeout in milliseconds
     */
    public static int getConnectionTimeout() {
        loadConfig();
        return Integer.parseInt(properties.getProperty("db.connection.timeout", "30000"));
    }

    /**
     * Get query timeout in seconds
     */
    public static int getQueryTimeout() {
        loadConfig();
        return Integer.parseInt(properties.getProperty("db.query.timeout", "30"));
    }

    /**
     * Print current configuration (for debugging)
     */
    public static void printConfig() {
        loadConfig();
        System.out.println("\n=== Database Configuration ===");
        System.out.println("Driver:   " + getDriver());
        System.out.println("URL:      " + getUrl());
        System.out.println("Username: " + getUsername());
        System.out.println("Password: " + maskPassword(getPassword()));
        System.out.println("Timeout:  " + getConnectionTimeout() + "ms");
        System.out.println("==============================\n");
    }

    /**
     * Mask password for display
     */
    private static String maskPassword(String password) {
        if (password == null || password.isEmpty()) return "****";
        return password.charAt(0) + "****" + password.charAt(password.length() - 1);
    }
}
