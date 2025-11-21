package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplicationTrackerController {
    @FXML private ListView<String> applicationList;
    @FXML private ProgressBar progressBar;
    
    private static List<ApplicationStatus> applications = new ArrayList<>();
    private static ApplicationTrackerController instance;

    @FXML
    public void initialize() {
        instance = this;
        loadApplicationsFromDatabase();
        updateList();
    }
    
    private void loadApplicationsFromDatabase() {
        applications.clear();
        try {
            String query = "SELECT a.application_id, a.user_id, a.job_id, a.cover_letter, " +
                          "a.resume_path, a.status, a.submitted_date, " +
                          "j.title, c.company_name " +
                          "FROM applications a " +
                          "JOIN jobs j ON a.job_id = j.job_id " +
                          "JOIN companies c ON j.company_id = c.company_id " +
                          "ORDER BY a.submitted_date DESC";
            
            ResultSet rs = DatabaseManager.executeQuery(query);
            
            if (rs != null) {
                while (rs.next()) {
                    // Create a temporary job object with basic info
                    Job job = new Job(
                        rs.getString("title"),
                        "",
                        "",
                        rs.getString("company_name"),
                        "",
                        "",
                        null
                    );
                    
                    ApplicationStatus status = new ApplicationStatus(
                        job,
                        rs.getTimestamp("submitted_date").toLocalDateTime(),
                        rs.getString("cover_letter"),
                        rs.getString("resume_path"),
                        rs.getString("status")
                    );
                    applications.add(status);
                }
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("Error loading applications from database: " + e.getMessage());
        }
    }
    
    public static void addApplication(ApplicationStatus status) {
        applications.add(status);
        
        // Save to database
        try {
            String query = "INSERT INTO applications (user_id, job_id, cover_letter, resume_path, status, submitted_date) " +
                          "VALUES (?, ?, ?, ?, 'Submitted', NOW())";
            
            java.sql.PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            if (pstmt != null) {
                pstmt.setInt(1, 1); // Default user ID - should be passed from login
                pstmt.setInt(2, 1); // Default job ID - should be passed from job selection
                pstmt.setString(3, status.getCoverLetter());
                pstmt.setString(4, status.getResumePath());
                pstmt.executeUpdate();
                pstmt.close();
            }
        } catch (SQLException e) {
            System.err.println("Error saving application to database: " + e.getMessage());
        }
        
        if (instance != null) {
            instance.updateList();
        }
    }
    
    /**
     * Update application status in database
     */
    public static void updateApplicationStatus(int applicationId, String newStatus) {
        try {
            String query = "UPDATE applications SET status = ?, updated_date = CURRENT_TIMESTAMP WHERE application_id = ?";
            
            java.sql.PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            if (pstmt != null) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, applicationId);
                pstmt.executeUpdate();
                pstmt.close();
                
                // Log to analytics
                logStatusChange(applicationId, newStatus);
            }
        } catch (SQLException e) {
            System.err.println("Error updating application status: " + e.getMessage());
        }
    }
    
    /**
     * Log status change to analytics table
     */
    private static void logStatusChange(int applicationId, String newStatus) {
        try {
            String query = "INSERT INTO analytics (user_id, event_type, event_data) " +
                          "VALUES (?, ?, JSON_OBJECT('application_id', ?, 'new_status', ?, 'changed_date', NOW()))";
            
            java.sql.PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            if (pstmt != null) {
                pstmt.setInt(1, 1); // Current user - should be from auth
                pstmt.setString(2, "application_status_changed");
                pstmt.setInt(3, applicationId);
                pstmt.setString(4, newStatus);
                pstmt.executeUpdate();
                pstmt.close();
            }
        } catch (SQLException e) {
            System.err.println("Error logging status change: " + e.getMessage());
        }
    }
    
    private void updateList() {
        applicationList.getItems().clear();
        for (ApplicationStatus status : applications) {
            Job job = status.getJob();
            String entry = String.format("%s at %s - %s (Submitted: %s)", 
                job.getTitle(), job.getCompany(), status.getStatus(), 
                status.getSubmittedDate().toLocalDate());
            applicationList.getItems().add(entry);
        }
        
        updateProgress();
    }
    
    private void updateProgress() {
        long submitted = applications.stream()
            .filter(app -> "Submitted".equals(app.getStatus()))
            .count();
        progressBar.setProgress(applications.isEmpty() ? 0 : (double) submitted / applications.size());
    }
}
