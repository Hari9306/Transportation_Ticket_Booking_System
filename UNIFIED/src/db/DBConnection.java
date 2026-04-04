package db;

import config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Manager
 * Provides centralized database connection handling for all modules
 * Uses DatabaseConfig for configuration management
 */
public class DBConnection {

    private static Connection testConnection = null;

    /**
     * Get a new database connection
     * @return Connection object or null if connection fails
     */
    public static Connection getConnection() {
        try {
            // Load Oracle JDBC driver
            Class.forName(DatabaseConfig.getDriver());

            // Create connection using configuration
            Connection conn = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword()
            );

            return conn;

        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: Oracle JDBC Driver not found");
            System.err.println("   Ensure ojdbc11.jar is in the lib folder");
            e.printStackTrace();
            return null;

        } catch (SQLException e) {
            System.err.println("ERROR: Database Connection Failed");
            System.err.println("   URL: " + DatabaseConfig.getUrl());
            System.err.println("   User: " + DatabaseConfig.getUsername());
            System.err.println("   Ensure Oracle Database is running");
            e.printStackTrace();
            return null;

        } catch (Exception e) {
            System.err.println("ERROR: Unexpected error during database connection");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Test database connectivity
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            testConnection = getConnection();
            if (testConnection != null && !testConnection.isClosed()) {
                System.out.println("✓ Database connection test: SUCCESS");
                testConnection.close();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Database connection test: FAILED");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Close a database connection safely
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("⚠ Error closing connection: " + e.getMessage());
            }
        }
    }
}
