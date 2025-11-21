package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;
import java.sql.*;
import java.util.*;

/**
 * ProfileController manages user profile, work experience, and education.
 */
public class ProfileController {
    
    @FXML private Label userNameLabel;
    @FXML private TextField headlineField;
    @FXML private TextArea summaryArea;
    @FXML private TextField locationField;
    @FXML private TextField phoneField;
    @FXML private Button updateProfileButton;
    
    // Work Experience Tab
    @FXML private TableView<WorkExperienceItem> workExpTable;
    @FXML private TableColumn<WorkExperienceItem, String> companyColumn;
    @FXML private TableColumn<WorkExperienceItem, String> jobTitleColumn;
    @FXML private Button addWorkExpButton;
    @FXML private Button editWorkExpButton;
    @FXML private Button deleteWorkExpButton;
    
    // Education Tab
    @FXML private TableView<EducationItem> educationTable;
    @FXML private TableColumn<EducationItem, String> schoolColumn;
    @FXML private TableColumn<EducationItem, String> degreeColumn;
    @FXML private Button addEducationButton;
    @FXML private Button editEducationButton;
    @FXML private Button deleteEducationButton;
    
    // Skills Tab
    @FXML private ListView<String> skillsList;
    @FXML private TextField skillNameField;
    @FXML private ComboBox<String> proficiencyCombo;
    @FXML private Button addSkillButton;
    @FXML private Button deleteSkillButton;
    
    private AuthenticationManager.User currentUser;
    
    /**
     * Initialize the controller
     */
    public void initialize() {
        proficiencyCombo.getItems().addAll("Beginner", "Intermediate", "Advanced", "Expert");
        proficiencyCombo.setValue("Intermediate");
        
        addWorkExpButton.setOnAction(e -> handleAddWorkExperience());
        editWorkExpButton.setOnAction(e -> handleEditWorkExperience());
        deleteWorkExpButton.setOnAction(e -> handleDeleteWorkExperience());
        
        addEducationButton.setOnAction(e -> handleAddEducation());
        editEducationButton.setOnAction(e -> handleEditEducation());
        deleteEducationButton.setOnAction(e -> handleDeleteEducation());
        
        addSkillButton.setOnAction(e -> handleAddSkill());
        deleteSkillButton.setOnAction(e -> handleDeleteSkill());
        
        updateProfileButton.setOnAction(e -> handleUpdateProfile());
    }
    
    /**
     * Initialize with authenticated user
     */
    public void initializeWithUser(AuthenticationManager.User user) {
        this.currentUser = user;
        userNameLabel.setText(user.getFirstName() + " " + user.getLastName());
        loadProfileData();
        loadWorkExperience();
        loadEducation();
        loadSkills();
    }
    
    /**
     * Load profile data
     */
    private void loadProfileData() {
        try {
            String query = "SELECT headline, summary, location, phone FROM users WHERE user_id = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getUserId());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                headlineField.setText(rs.getString("headline") != null ? rs.getString("headline") : "");
                summaryArea.setText(rs.getString("summary") != null ? rs.getString("summary") : "");
                locationField.setText(rs.getString("location") != null ? rs.getString("location") : "");
                phoneField.setText(rs.getString("phone") != null ? rs.getString("phone") : "");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error loading profile: " + e.getMessage());
        }
    }
    
    /**
     * Update profile information
     */
    @FXML
    private void handleUpdateProfile() {
        try {
            String query = "UPDATE users SET headline = ?, summary = ?, location = ?, phone = ? WHERE user_id = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, headlineField.getText());
            stmt.setString(2, summaryArea.getText());
            stmt.setString(3, locationField.getText());
            stmt.setString(4, phoneField.getText());
            stmt.setInt(5, currentUser.getUserId());
            
            stmt.executeUpdate();
            stmt.close();
            
            showAlert("Success", "Profile updated successfully!", Alert.AlertType.INFORMATION);
            
        } catch (SQLException e) {
            showAlert("Error", "Failed to update profile: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Handle add work experience
     */
    @FXML
    private void handleAddWorkExperience() {
        showWorkExperienceDialog(null);
    }
    
    /**
     * Handle edit work experience
     */
    @FXML
    private void handleEditWorkExperience() {
        WorkExperienceItem selected = workExpTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showWorkExperienceDialog(selected);
        } else {
            showAlert("Error", "Please select a work experience to edit", Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Handle delete work experience
     */
    @FXML
    private void handleDeleteWorkExperience() {
        WorkExperienceItem selected = workExpTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                String query = "DELETE FROM work_experience WHERE experience_id = ?";
                Connection conn = DatabaseManager.getConnection();
                if (conn == null) return;
                
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, selected.experienceId);
                stmt.executeUpdate();
                stmt.close();
                
                loadWorkExperience();
                showAlert("Success", "Work experience deleted", Alert.AlertType.INFORMATION);
                
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
    
    /**
     * Show work experience dialog
     */
    private void showWorkExperienceDialog(WorkExperienceItem item) {
        Dialog<WorkExperienceItem> dialog = new Dialog<>();
        dialog.setTitle(item == null ? "Add Work Experience" : "Edit Work Experience");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        
        TextField companyField = new TextField(item != null ? item.companyName : "");
        TextField jobTitleField = new TextField(item != null ? item.jobTitle : "");
        DatePicker startDatePicker = new DatePicker();
        DatePicker endDatePicker = new DatePicker();
        CheckBox isCurrentCheckBox = new CheckBox("Currently working here");
        TextArea descriptionArea = new TextArea(item != null ? item.description : "");
        
        if (item != null) {
            isCurrentCheckBox.setSelected(item.isCurrent);
        }
        
        grid.add(new Label("Company:"), 0, 0);
        grid.add(companyField, 1, 0);
        grid.add(new Label("Job Title:"), 0, 1);
        grid.add(jobTitleField, 1, 1);
        grid.add(new Label("Start Date:"), 0, 2);
        grid.add(startDatePicker, 1, 2);
        grid.add(new Label("End Date:"), 0, 3);
        grid.add(endDatePicker, 1, 3);
        grid.add(isCurrentCheckBox, 1, 4);
        grid.add(new Label("Description:"), 0, 5);
        grid.add(descriptionArea, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                WorkExperienceItem result = new WorkExperienceItem();
                result.companyName = companyField.getText();
                result.jobTitle = jobTitleField.getText();
                result.isCurrent = isCurrentCheckBox.isSelected();
                result.description = descriptionArea.getText();
                return result;
            }
            return null;
        });
        
        Optional<WorkExperienceItem> result = dialog.showAndWait();
        if (result.isPresent()) {
            saveWorkExperience(result.get(), item != null ? item.experienceId : -1);
        }
    }
    
    /**
     * Save work experience to database
     */
    private void saveWorkExperience(WorkExperienceItem item, int experienceId) {
        try {
            String query;
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            if (experienceId > 0) {
                query = "UPDATE work_experience SET company_name = ?, job_title = ?, is_current = ?, description = ? WHERE experience_id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, item.companyName);
                stmt.setString(2, item.jobTitle);
                stmt.setBoolean(3, item.isCurrent);
                stmt.setString(4, item.description);
                stmt.setInt(5, experienceId);
                stmt.executeUpdate();
                stmt.close();
            } else {
                query = "INSERT INTO work_experience (user_id, company_name, job_title, is_current, description) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, currentUser.getUserId());
                stmt.setString(2, item.companyName);
                stmt.setString(3, item.jobTitle);
                stmt.setBoolean(4, item.isCurrent);
                stmt.setString(5, item.description);
                stmt.executeUpdate();
                stmt.close();
            }
            
            loadWorkExperience();
            showAlert("Success", "Work experience saved", Alert.AlertType.INFORMATION);
            
        } catch (SQLException e) {
            showAlert("Error", "Failed to save: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Load work experience
     */
    private void loadWorkExperience() {
        try {
            String query = "SELECT experience_id, company_name, job_title, start_date, end_date, is_current, description FROM work_experience WHERE user_id = ? ORDER BY is_current DESC, start_date DESC";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getUserId());
            
            ResultSet rs = stmt.executeQuery();
            List<WorkExperienceItem> items = new ArrayList<>();
            
            while (rs.next()) {
                WorkExperienceItem item = new WorkExperienceItem();
                item.experienceId = rs.getInt("experience_id");
                item.companyName = rs.getString("company_name");
                item.jobTitle = rs.getString("job_title");
                item.isCurrent = rs.getBoolean("is_current");
                item.description = rs.getString("description");
                items.add(item);
            }
            
            rs.close();
            stmt.close();
            
            // workExpTable.setItems(FXCollections.observableArrayList(items));
            
        } catch (SQLException e) {
            System.err.println("Error loading work experience: " + e.getMessage());
        }
    }
    
    /**
     * Handle add education
     */
    @FXML
    private void handleAddEducation() {
        showEducationDialog(null);
    }
    
    /**
     * Handle edit education
     */
    @FXML
    private void handleEditEducation() {
        EducationItem selected = educationTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showEducationDialog(selected);
        }
    }
    
    /**
     * Handle delete education
     */
    @FXML
    private void handleDeleteEducation() {
        EducationItem selected = educationTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                String query = "DELETE FROM education WHERE education_id = ?";
                Connection conn = DatabaseManager.getConnection();
                if (conn == null) return;
                
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, selected.educationId);
                stmt.executeUpdate();
                stmt.close();
                
                loadEducation();
                showAlert("Success", "Education deleted", Alert.AlertType.INFORMATION);
                
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
    
    /**
     * Show education dialog
     */
    private void showEducationDialog(EducationItem item) {
        Dialog<EducationItem> dialog = new Dialog<>();
        dialog.setTitle(item == null ? "Add Education" : "Edit Education");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        
        TextField schoolField = new TextField(item != null ? item.schoolName : "");
        TextField degreeField = new TextField(item != null ? item.degree : "");
        TextField fieldField = new TextField(item != null ? item.fieldOfStudy : "");
        
        grid.add(new Label("School/University:"), 0, 0);
        grid.add(schoolField, 1, 0);
        grid.add(new Label("Degree:"), 0, 1);
        grid.add(degreeField, 1, 1);
        grid.add(new Label("Field of Study:"), 0, 2);
        grid.add(fieldField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                EducationItem result = new EducationItem();
                result.schoolName = schoolField.getText();
                result.degree = degreeField.getText();
                result.fieldOfStudy = fieldField.getText();
                return result;
            }
            return null;
        });
        
        Optional<EducationItem> result = dialog.showAndWait();
        if (result.isPresent()) {
            saveEducation(result.get(), item != null ? item.educationId : -1);
        }
    }
    
    /**
     * Save education to database
     */
    private void saveEducation(EducationItem item, int educationId) {
        try {
            String query;
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            if (educationId > 0) {
                query = "UPDATE education SET school_name = ?, degree = ?, field_of_study = ? WHERE education_id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, item.schoolName);
                stmt.setString(2, item.degree);
                stmt.setString(3, item.fieldOfStudy);
                stmt.setInt(4, educationId);
                stmt.executeUpdate();
                stmt.close();
            } else {
                query = "INSERT INTO education (user_id, school_name, degree, field_of_study) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, currentUser.getUserId());
                stmt.setString(2, item.schoolName);
                stmt.setString(3, item.degree);
                stmt.setString(4, item.fieldOfStudy);
                stmt.executeUpdate();
                stmt.close();
            }
            
            loadEducation();
            showAlert("Success", "Education saved", Alert.AlertType.INFORMATION);
            
        } catch (SQLException e) {
            showAlert("Error", "Failed to save: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Load education
     */
    private void loadEducation() {
        try {
            String query = "SELECT education_id, school_name, degree, field_of_study FROM education WHERE user_id = ? ORDER BY is_current DESC";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getUserId());
            
            ResultSet rs = stmt.executeQuery();
            List<EducationItem> items = new ArrayList<>();
            
            while (rs.next()) {
                EducationItem item = new EducationItem();
                item.educationId = rs.getInt("education_id");
                item.schoolName = rs.getString("school_name");
                item.degree = rs.getString("degree");
                item.fieldOfStudy = rs.getString("field_of_study");
                items.add(item);
            }
            
            rs.close();
            stmt.close();
            
            // educationTable.setItems(FXCollections.observableArrayList(items));
            
        } catch (SQLException e) {
            System.err.println("Error loading education: " + e.getMessage());
        }
    }
    
    /**
     * Handle add skill
     */
    @FXML
    private void handleAddSkill() {
        String skillName = skillNameField.getText().trim();
        if (skillName.isEmpty()) {
            showAlert("Error", "Please enter a skill name", Alert.AlertType.ERROR);
            return;
        }
        
        try {
            String query = "INSERT INTO user_skills (user_id, skill_name, proficiency_level) VALUES (?, ?, ?)";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getUserId());
            stmt.setString(2, skillName);
            stmt.setString(3, proficiencyCombo.getValue());
            stmt.executeUpdate();
            stmt.close();
            
            skillNameField.clear();
            loadSkills();
            showAlert("Success", "Skill added", Alert.AlertType.INFORMATION);
            
        } catch (SQLException e) {
            showAlert("Error", "Failed to add skill: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Handle delete skill
     */
    @FXML
    private void handleDeleteSkill() {
        String selected = skillsList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                String query = "DELETE FROM user_skills WHERE user_id = ? AND skill_name = ?";
                Connection conn = DatabaseManager.getConnection();
                if (conn == null) return;
                
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, currentUser.getUserId());
                stmt.setString(2, selected);
                stmt.executeUpdate();
                stmt.close();
                
                loadSkills();
                showAlert("Success", "Skill deleted", Alert.AlertType.INFORMATION);
                
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete skill: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
    
    /**
     * Load skills
     */
    private void loadSkills() {
        try {
            String query = "SELECT skill_name, proficiency_level FROM user_skills WHERE user_id = ? ORDER BY skill_name";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUser.getUserId());
            
            ResultSet rs = stmt.executeQuery();
            List<String> skills = new ArrayList<>();
            
            while (rs.next()) {
                String skill = rs.getString("skill_name") + " (" + rs.getString("proficiency_level") + ")";
                skills.add(skill);
            }
            
            rs.close();
            stmt.close();
            
            // skillsList.setItems(FXCollections.observableArrayList(skills));
            
        } catch (SQLException e) {
            System.err.println("Error loading skills: " + e.getMessage());
        }
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Work experience item class
     */
    public static class WorkExperienceItem {
        public int experienceId;
        public String companyName;
        public String jobTitle;
        public boolean isCurrent;
        public String description;
    }
    
    /**
     * Education item class
     */
    public static class EducationItem {
        public int educationId;
        public String schoolName;
        public String degree;
        public String fieldOfStudy;
    }
}
