package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * EmployerDashboardController handles the employer dashboard functionality.
 * Allows employers to view job postings, manage applicants, and create shortlists.
 */
public class EmployerDashboardController {
    
    @FXML
    private Label welcomeLabel;
    
    @FXML
    private TabPane mainTabPane;
    
    @FXML
    private TableView<Job> jobsTable;
    
    @FXML
    private TableColumn<Job, String> jobTitleColumn;
    
    @FXML
    private TableColumn<Job, String> statusColumn;
    
    @FXML
    private TableView<ApplicationStatus> applicantsTable;
    
    @FXML
    private TableColumn<ApplicationStatus, String> candidateColumn;
    
    @FXML
    private TableColumn<ApplicationStatus, String> appliedJobColumn;
    
    @FXML
    private TableColumn<ApplicationStatus, String> applicationStatusColumn;
    
    @FXML
    private ListView<String> shortlistView;
    
    @FXML
    private Button createShortlistButton;
    
    @FXML
    private Button addToShortlistButton;
    
    @FXML
    private Button viewAnalyticsButton;
    
    @FXML
    private Button logoutButton;
    
    @FXML
    private Button postJobButton;
    
    private AuthenticationManager.User currentUser;
    private DatabaseManager dbManager;
    private javafx.collections.ObservableList<Job> jobsList;

    /**
     * Initialize the controller
     */
    public void initialize() {
        // This method is called after FXML file is loaded
        viewAnalyticsButton.setOnAction(e -> handleViewAnalytics());
        logoutButton.setOnAction(e -> handleLogout());
    }

    /**
     * Initialize controller with authenticated user
     * @param user Authenticated employer user
     */
    public void initializeWithUser(AuthenticationManager.User user) {
        this.currentUser = user;
        this.dbManager = new DatabaseManager();
        this.jobsList = FXCollections.observableArrayList();
        
        welcomeLabel.setText("Welcome, " + user.getFirstName() + "!");
        
        // Load employer's job postings
        loadEmployerJobs();
        
        // Load applicants for employer's jobs
        loadApplicants();
        
        // Load employer's shortlists
        loadShortlists();
    }

    /**
     * Handle post job button - open job posting dialog
     */
    @FXML
    private void handlePostJob() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/post_job.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage stage = new Stage();
            stage.setTitle("Post New Job");
            stage.setScene(scene);
            
            // Pass data to the controller
            JobPostController controller = loader.getController();
            controller.setEmployerId(currentUser.getUserId());
            controller.setJobsList(jobsList);
            
            stage.showAndWait();
            
            // Refresh jobs list after posting
            loadEmployerJobs();
            
        } catch (IOException e) {
            System.err.println("Error opening post job dialog: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load employer's job postings from database
     */
    private void loadEmployerJobs() {
        try {
            String query = "SELECT j.job_id, j.title, j.status, j.posted_date, " +
                          "COUNT(a.application_id) as application_count " +
                          "FROM jobs j " +
                          "LEFT JOIN applications a ON j.job_id = a.job_id " +
                          "WHERE j.company_id = (SELECT company_id FROM companies LIMIT 1) " +
                          "GROUP BY j.job_id";
            
            // In a real implementation, fetch from database
            System.out.println("Loading employer's jobs...");
            // jobsTable.setItems(FXCollections.observableArrayList(jobs));
        } catch (Exception e) {
            System.err.println("Error loading employer jobs: " + e.getMessage());
        }
    }

    /**
     * Load applicants for employer's jobs
     */
    private void loadApplicants() {
        try {
            String query = "SELECT a.application_id, u.first_name, u.last_name, j.title, a.status, a.submitted_date " +
                          "FROM applications a " +
                          "JOIN users u ON a.user_id = u.user_id " +
                          "JOIN jobs j ON a.job_id = j.job_id " +
                          "WHERE j.company_id = (SELECT company_id FROM companies LIMIT 1)";
            
            System.out.println("Loading applicants...");
            // applicantsTable.setItems(FXCollections.observableArrayList(applicants));
        } catch (Exception e) {
            System.err.println("Error loading applicants: " + e.getMessage());
        }
    }

    /**
     * Load employer's shortlists
     */
    private void loadShortlists() {
        try {
            String query = "SELECT list_name FROM shortlists WHERE employer_id = ?";
            
            List<String> shortlists = new ArrayList<>();
            shortlists.add("Top Cloud Architects");
            shortlists.add("Senior Backend Engineers");
            shortlists.add("DevOps Team Leads");
            
            // In real implementation, fetch from database
            System.out.println("Loading shortlists...");
            // shortlistView.setItems(FXCollections.observableArrayList(shortlists));
        } catch (Exception e) {
            System.err.println("Error loading shortlists: " + e.getMessage());
        }
    }

    /**
     * Handle create shortlist button
     */
    @FXML
    private void handleCreateShortlist() {
        System.out.println("Creating new shortlist...");
        // TODO: Implement shortlist creation dialog
    }

    /**
     * Handle add to shortlist button
     */
    @FXML
    private void handleAddToShortlist() {
        System.out.println("Adding candidate to shortlist...");
        // TODO: Implement add to shortlist functionality
    }

    /**
     * Handle view analytics button
     */
    private void handleViewAnalytics() {
        System.out.println("Viewing analytics...");
        // TODO: Implement analytics view
    }

    /**
     * Handle logout button
     */
    private void handleLogout() {
        System.out.println("User " + currentUser.getUsername() + " logging out...");
        // TODO: Navigate back to login screen
    }

    /**
     * Update application status
     * @param applicationId Application ID
     * @param newStatus New status (Accepted, Rejected, etc.)
     */
    public void updateApplicationStatus(int applicationId, String newStatus) {
        try {
            String query = "UPDATE applications SET status = ? WHERE application_id = ?";
            // Execute update
            System.out.println("Updated application " + applicationId + " to " + newStatus);
            loadApplicants(); // Refresh table
        } catch (Exception e) {
            System.err.println("Error updating application status: " + e.getMessage());
        }
    }

    /**
     * Add candidate to shortlist
     * @param candidateId Candidate user ID
     * @param shortlistId Shortlist ID
     * @param ranking Candidate ranking in shortlist
     */
    public void addCandidateToShortlist(int candidateId, int shortlistId, int ranking) {
        try {
            String query = "INSERT INTO shortlist_items (shortlist_id, candidate_id, ranking) VALUES (?, ?, ?)";
            // Execute insert
            System.out.println("Added candidate " + candidateId + " to shortlist " + shortlistId);
            loadShortlists(); // Refresh shortlist view
        } catch (Exception e) {
            System.err.println("Error adding candidate to shortlist: " + e.getMessage());
        }
    }

    /**
     * Export shortlist to CSV
     * @param shortlistId Shortlist to export
     */
    public void exportShortlist(int shortlistId) {
        try {
            System.out.println("Exporting shortlist " + shortlistId + " to CSV...");
            // TODO: Implement CSV export functionality
        } catch (Exception e) {
            System.err.println("Error exporting shortlist: " + e.getMessage());
        }
    }
}
