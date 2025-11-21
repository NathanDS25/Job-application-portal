package controllers;

import java.sql.*;

/**
 * Database Connection Manager for Job Portal Application
 * Handles connection pooling and database operations
 */
public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/job_portal";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 
    private static final boolean USE_DEMO_MODE = true; // Force demo mode
    private static boolean demoMode = USE_DEMO_MODE;
    
    private static Connection connection;
    
    /**
     * Get database connection
     */
    public static Connection getConnection() {
        if (USE_DEMO_MODE) {
            demoMode = true;
            return null;
        }
        
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connected successfully!");
                demoMode = false;
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
            enableDemoMode();
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            enableDemoMode();
        }
        return connection;
    }
    
    private static void enableDemoMode() {
        demoMode = true;
    }
    
    public static boolean isDemoMode() {
        return demoMode;
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Execute a query
     */
    public static ResultSet executeQuery(String query) {
        if (isDemoMode() || getConnection() == null) {
            System.out.println("⚠️  DEMO MODE: Query blocked - " + query.substring(0, Math.min(50, query.length())));
            return null;
        }
        try {
            Statement statement = getConnection().createStatement();
            return statement.executeQuery(query);
        } catch (SQLException e) {
            System.err.println("Query execution error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Execute an update query (INSERT, UPDATE, DELETE)
     */
    public static int executeUpdate(String query) {
        if (isDemoMode() || getConnection() == null) {
            System.out.println("⚠️  DEMO MODE: Update blocked - " + query.substring(0, Math.min(50, query.length())));
            return 0;
        }
        try {
            Statement statement = getConnection().createStatement();
            return statement.executeUpdate(query);
        } catch (SQLException e) {
            System.err.println("Update execution error: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Execute a prepared statement
     */
    public static PreparedStatement prepareStatement(String query) {
        if (isDemoMode() || getConnection() == null) {
            System.out.println("⚠️  DEMO MODE: PreparedStatement blocked");
            return null;
        }
        try {
            return getConnection().prepareStatement(query);
        } catch (SQLException e) {
            System.err.println("Prepared statement error: " + e.getMessage());
            return null;
        }
    }
}
