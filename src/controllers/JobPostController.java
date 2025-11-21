package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;
import java.time.LocalDateTime;

public class JobPostController {
    @FXML private TextField titleField;
    @FXML private TextField companyField;
    @FXML private TextField locationField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private TextArea descriptionArea;
    @FXML private TextArea requirementsArea;
    @FXML private TextField salaryMinField;
    @FXML private TextField salaryMaxField;

    private ObservableList<Job> jobsList;
    private int employerId;

    @FXML
    public void initialize() {
        // Initialize category options
        categoryBox.setItems(FXCollections.observableArrayList(
            "Engineering", "Data Science", "Design", "Operations",
            "Marketing", "Sales", "Human Resources", "Finance",
            "Product Management", "Customer Support", "Cloud", "AI", "Web", "DevOps"
        ));
    }

    public void setJobsList(ObservableList<Job> jobsList) {
        this.jobsList = jobsList;
    }
    
    public void setEmployerId(int employerId) {
        this.employerId = employerId;
    }

    @FXML
    private void handlePostJob() {
        if (validateInputs()) {
            try {
                // Get company ID from employer
                int companyId = getOrCreateCompany(companyField.getText());
                if (companyId <= 0) {
                    showError("Error", "Could not create/find company");
                    return;
                }
                
                // Insert job into database
                String query = "INSERT INTO jobs (company_id, title, category, description, requirements, " +
                              "location, salary_min, salary_max, deadline, status) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Active')";
                
                Connection conn = DatabaseManager.getConnection();
                if (conn == null) {
                    showError("Error", "Database connection failed");
                    return;
                }
                
                PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                stmt.setInt(1, companyId);
                stmt.setString(2, titleField.getText());
                stmt.setString(3, categoryBox.getValue());
                stmt.setString(4, descriptionArea.getText());
                stmt.setString(5, requirementsArea.getText());
                stmt.setString(6, locationField.getText());
                
                try {
                    stmt.setBigDecimal(7, new java.math.BigDecimal(salaryMinField.getText().isEmpty() ? "0" : salaryMinField.getText()));
                    stmt.setBigDecimal(8, new java.math.BigDecimal(salaryMaxField.getText().isEmpty() ? "0" : salaryMaxField.getText()));
                } catch (NumberFormatException e) {
                    stmt.setBigDecimal(7, java.math.BigDecimal.ZERO);
                    stmt.setBigDecimal(8, java.math.BigDecimal.ZERO);
                }
                
                stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now().plusDays(30)));
                
                stmt.executeUpdate();
                
                // Get generated job ID
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    int jobId = rs.getInt(1);
                    
                    // Create and add job to list
                    Job newJob = new Job(
                        titleField.getText(),
                        locationField.getText(),
                        categoryBox.getValue(),
                        companyField.getText(),
                        descriptionArea.getText(),
                        requirementsArea.getText(),
                        LocalDateTime.now().plusDays(30)
                    );
                    
                    jobsList.add(newJob);
                    showSuccess("Job Posted Successfully", "Job ID: " + jobId);
                }
                
                rs.close();
                stmt.close();
                closeWindow();
                
            } catch (SQLException e) {
                System.err.println("Error posting job: " + e.getMessage());
                showError("Database Error", e.getMessage());
            }
        }
    }
    
    /**
     * Get company ID or create new company if not exists
     */
    private int getOrCreateCompany(String companyName) {
        try {
            // Check if company exists
            String selectQuery = "SELECT company_id FROM companies WHERE company_name = ?";
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return -1;
            
            PreparedStatement selectStmt = conn.prepareStatement(selectQuery);
            selectStmt.setString(1, companyName);
            
            ResultSet rs = selectStmt.executeQuery();
            if (rs.next()) {
                int companyId = rs.getInt("company_id");
                rs.close();
                selectStmt.close();
                return companyId;
            }
            rs.close();
            selectStmt.close();
            
            // Company not found, create new one
            String insertQuery = "INSERT INTO companies (company_name) VALUES (?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, companyName);
            
            insertStmt.executeUpdate();
            
            ResultSet generatedKeys = insertStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int companyId = generatedKeys.getInt(1);
                generatedKeys.close();
                insertStmt.close();
                return companyId;
            }
            
            insertStmt.close();
            return -1;
            
        } catch (SQLException e) {
            System.err.println("Error managing company: " + e.getMessage());
            return -1;
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInputs() {
        StringBuilder errors = new StringBuilder();

        if (titleField.getText().trim().isEmpty()) {
            errors.append("Job title is required\n");
        }
        if (companyField.getText().trim().isEmpty()) {
            errors.append("Company name is required\n");
        }
        if (locationField.getText().trim().isEmpty()) {
            errors.append("Location is required\n");
        }
        if (categoryBox.getValue() == null) {
            errors.append("Category must be selected\n");
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            errors.append("Job description is required\n");
        }

        if (errors.length() > 0) {
            showError("Validation Error", "Please correct the following errors: " + errors.toString());
            return false;
        }

        return true;
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }
}