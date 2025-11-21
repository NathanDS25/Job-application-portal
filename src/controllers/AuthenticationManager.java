package controllers;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * AuthenticationManager handles user login, registration, and authentication logic.
 * Provides secure password hashing and user verification against the database.
 */
public class AuthenticationManager {
    
    // Static map to store demo users registered during session
    private static Map<String, DemoUser> demoUsers = new HashMap<>();
    private static int nextUserId = 10; // Start demo user IDs from 10
    
    // Static initializer to add default demo users
    static {
        demoUsers.put("john_doe", new DemoUser(1, "john_doe", "john@example.com", "John", "Doe", "job_seeker", "password123"));
        demoUsers.put("employer_tech", new DemoUser(2, "employer_tech", "employer@techcorp.com", "Tech", "Corp", "employer", "password123"));
        demoUsers.put("admin", new DemoUser(3, "admin", "admin@jobportal.com", "Admin", "User", "admin", "admin123"));
    }

    public AuthenticationManager() {
        // No-arg constructor for static database access
    }

    /**
     * Hash password using SHA-256 algorithm
     * @param password Plain text password
     * @return Hashed password
     */
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }

    /**
     * Authenticate user with username and password
     * @param username User's username
     * @param password User's plain text password
     * @return User object if authentication successful, null otherwise
     */
    public User authenticateUser(String username, String password) {
        // DEMO MODE: Check hardcoded credentials
        if (DatabaseManager.isDemoMode()) {
            return authenticateDemoUser(username, password);
        }

        try {
            String hashedPassword = hashPassword(password);
            if (hashedPassword == null) return null;

            String query = "SELECT user_id, username, email, first_name, last_name, user_type, " +
                          "profile_complete, location FROM users WHERE username = ? AND password_hash = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) {
                System.err.println("Failed to get database connection");
                return authenticateDemoUser(username, password);
            }

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);

            ResultSet rs = stmt.executeQuery();
            User user = null;

            if (rs.next()) {
                user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setUserType(rs.getString("user_type"));
                user.setProfileComplete(rs.getBoolean("profile_complete"));
                user.setLocation(rs.getString("location"));
            }

            rs.close();
            stmt.close();
            return user;

        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            return authenticateDemoUser(username, password);
        }
    }

    /**
     * Demo mode authentication - check in-memory demo users
     */
    private User authenticateDemoUser(String username, String password) {
        // Check if user exists in demo users map
        if (demoUsers.containsKey(username)) {
            DemoUser demoUser = demoUsers.get(username);
            
            // Verify password
            if (demoUser.password.equals(password)) {
                User user = new User();
                user.setUserId(demoUser.userId);
                user.setUsername(demoUser.username);
                user.setEmail(demoUser.email);
                user.setFirstName(demoUser.firstName);
                user.setLastName(demoUser.lastName);
                user.setUserType(demoUser.userType);
                user.setProfileComplete(true);
                user.setLocation("Demo Location");
                System.out.println("✅ DEMO LOGIN: " + demoUser.userType);
                return user;
            }
        }

        System.err.println("❌ Invalid username or password");
        return null;
    }

    /**
     * Register a new user
     * @param username Username
     * @param email Email address
     * @param password Plain text password
     * @param firstName First name
     * @param lastName Last name
     * @param userType User type (job_seeker or employer)
     * @return true if registration successful, false otherwise
     */
    public boolean registerUser(String username, String email, String password, 
                               String firstName, String lastName, String userType) {
        // DEMO MODE: Accept any new user registration and store in memory
        if (DatabaseManager.isDemoMode()) {
            // Check if user already exists
            if (demoUsers.containsKey(username)) {
                System.err.println("❌ Username already exists in demo mode");
                return false;
            }
            
            // Create new demo user
            DemoUser newUser = new DemoUser(nextUserId++, username, email, firstName, lastName, userType, password);
            demoUsers.put(username, newUser);
            
            System.out.println("✅ DEMO MODE: User registered successfully: " + username + " (" + userType + ")");
            return true;
        }

        try {
            // Check if username or email already exists
            if (userExists(username, email)) {
                System.err.println("Username or email already exists");
                return false;
            }

            String hashedPassword = hashPassword(password);
            if (hashedPassword == null) return false;

            String query = "INSERT INTO users (username, email, password_hash, first_name, " +
                          "last_name, user_type, profile_complete) VALUES (?, ?, ?, ?, ?, ?, ?)";

            Connection conn = DatabaseManager.getConnection();
            if (conn == null) {
                System.err.println("Failed to get database connection");
                return false;
            }

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, hashedPassword);
            stmt.setString(4, firstName);
            stmt.setString(5, lastName);
            stmt.setString(6, userType);
            stmt.setBoolean(7, false);

            int rowsInserted = stmt.executeUpdate();
            stmt.close();

            if (rowsInserted > 0) {
                System.out.println("User registered successfully: " + username);
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if username or email already exists
     * @param username Username to check
     * @param email Email to check
     * @return true if user exists, false otherwise
     */
    private boolean userExists(String username, String email) {
        try {
            String query = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, email);

            ResultSet rs = stmt.executeQuery();
            boolean exists = false;

            if (rs.next() && rs.getInt(1) > 0) {
                exists = true;
            }

            rs.close();
            stmt.close();
            return exists;

        } catch (SQLException e) {
            System.err.println("Error checking user existence: " + e.getMessage());
            return true; // Assume exists on error for safety
        }
    }

    /**
     * Change user password
     * @param userId User ID
     * @param oldPassword Current password
     * @param newPassword New password
     * @return true if password changed successfully
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            // First verify old password
            String getOldHashQuery = "SELECT password_hash FROM users WHERE user_id = ?";
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;

            PreparedStatement stmt = conn.prepareStatement(getOldHashQuery);
            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            String storedHash = null;

            if (rs.next()) {
                storedHash = rs.getString("password_hash");
            }
            rs.close();
            stmt.close();

            if (storedHash == null || !storedHash.equals(hashPassword(oldPassword))) {
                System.err.println("Old password is incorrect");
                return false;
            }

            // Update to new password
            String updateQuery = "UPDATE users SET password_hash = ? WHERE user_id = ?";
            stmt = conn.prepareStatement(updateQuery);
            stmt.setString(1, hashPassword(newPassword));
            stmt.setInt(2, userId);

            int rowsUpdated = stmt.executeUpdate();
            stmt.close();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            System.err.println("Password change error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Inner class representing a Demo User for in-memory storage
     */
    public static class DemoUser {
        public int userId;
        public String username;
        public String email;
        public String firstName;
        public String lastName;
        public String userType;
        public String password;

        public DemoUser(int userId, String username, String email, String firstName, 
                       String lastName, String userType, String password) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.userType = userType;
            this.password = password;
        }
    }

    /**
     * Inner class representing a User
     */
    public static class User {
        private int userId;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String userType;
        private boolean profileComplete;
        private String location;

        // Getters and Setters
        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getUserType() { return userType; }
        public void setUserType(String userType) { this.userType = userType; }

        public boolean isProfileComplete() { return profileComplete; }
        public void setProfileComplete(boolean profileComplete) { this.profileComplete = profileComplete; }

        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }

        @Override
        public String toString() {
            return "User{" +
                    "userId=" + userId +
                    ", username='" + username + '\'' +
                    ", email='" + email + '\'' +
                    ", userType='" + userType + '\'' +
                    '}';
        }
    }
}
