package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.awt.Desktop;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import javafx.application.Platform;
import java.util.List;
import java.util.Collections;

public class JobDetailsController {
    @FXML private Label titleLabel;
    @FXML private Label companyLocationLabel;
    @FXML private Label categoryLabel;
    @FXML private TextArea descriptionArea;
    @FXML private TextArea requirementsArea;
    @FXML private TextArea coverLetterArea;
    @FXML private Label resumeLabel;
    @FXML private Label charCountLabel;
    @FXML private Label wordCountLabel;
    @FXML private Label deadlineLabel;
    @FXML private Label skillsMatchLabel;
    @FXML private Button previewButton;
    @FXML private Button saveDraftButton;
    @FXML private Label applicationStatusLabel;
    
    private Job job;
    private File selectedResume;
    private final int MAX_COVER_LETTER_LENGTH = 4000;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    private final String DRAFT_FILE = "cover_letter_draft.txt";
    
    public void setJob(Job job) {
        this.job = job;
        updateJobDetails();
    }
    
    private void updateJobDetails() {
        titleLabel.setText(job.getTitle());
        companyLocationLabel.setText(job.getCompany() + " - " + job.getLocation());
        categoryLabel.setText("Category: " + job.getCategory() + " • Posted: " + job.getPostedDate().format(dateFormatter));
        descriptionArea.setText(job.getDescription());
        requirementsArea.setText(job.getRequirements());
        
        // Set deadline info
        String deadlineText = job.isExpired() ? "EXPIRED" : "Closes: " + job.getDeadline().format(dateFormatter);
        deadlineLabel.setText(deadlineText);
        deadlineLabel.setStyle(job.isExpired() ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        
        // Initialize counters
        charCountLabel.setText("0/" + MAX_COVER_LETTER_LENGTH + " characters");
        wordCountLabel.setText("0 words");
        
        // Skills matching
        analyzeSkillsMatch();
        
        // Setup controls
        setupCoverLetterCounter();
        setupPreviewButton();
        setupSaveDraftButton();
        loadSavedDraft();
        
        // Update status
        String status = job.isExpired() ? "Status: Job posting has expired" : "Status: Ready to Apply";
        applicationStatusLabel.setText(status);
    }

    private void setupCoverLetterCounter() {
        coverLetterArea.textProperty().addListener((observable, oldValue, newValue) -> {
            int length = newValue.length();
            charCountLabel.setText(length + "/" + MAX_COVER_LETTER_LENGTH + " characters");
            
            if (length > MAX_COVER_LETTER_LENGTH) {
                coverLetterArea.setText(oldValue);
                return;
            }
            
            // Count words
            String[] words = newValue.trim().split("\\s+");
            int wordCount = newValue.trim().isEmpty() ? 0 : words.length;
            wordCountLabel.setText(wordCount + " words");
            
            // Auto-save draft
            saveDraft(newValue);
        });
    }
    
    private void setupSaveDraftButton() {
        saveDraftButton.setOnAction(e -> saveDraft(coverLetterArea.getText()));
    }
    
    private void saveDraft(String content) {
        try {
            File draftFile = new File(DRAFT_FILE);
            java.nio.file.Files.writeString(draftFile.toPath(), content);
            saveDraftButton.setText("Draft Saved");
            Platform.runLater(() -> {
                try {
                    Thread.sleep(2000);
                    saveDraftButton.setText("Save Draft");
                } catch (InterruptedException ex) {
                    // Ignore
                }
            });
        } catch (IOException e) {
            saveDraftButton.setText("Save Failed");
        }
    }
    
    private void loadSavedDraft() {
        try {
            File draftFile = new File(DRAFT_FILE);
            if (draftFile.exists()) {
                String content = java.nio.file.Files.readString(draftFile.toPath());
                coverLetterArea.setText(content);
                saveDraftButton.setText("Draft Loaded");
            }
        } catch (IOException e) {
            // Ignore if draft cannot be loaded
        }
    }
    
    private void analyzeSkillsMatch() {
        List<String> requiredSkills = job.getRequiredSkills();
        if (requiredSkills.isEmpty()) {
            skillsMatchLabel.setVisible(false);
            return;
        }
        
        String requirements = job.getRequirements().toLowerCase();
        int matchCount = 0;
        
        for (String skill : requiredSkills) {
            if (requirements.contains(skill.toLowerCase())) {
                matchCount++;
            }
        }
        
        double matchPercentage = (double) matchCount / requiredSkills.size() * 100;
        String matchText = String.format("Skills Match: %.0f%% (%d/%d)", 
            matchPercentage, matchCount, requiredSkills.size());
        
        skillsMatchLabel.setText(matchText);
        skillsMatchLabel.setStyle(matchPercentage >= 70 ? "-fx-text-fill: green;" : "-fx-text-fill: orange;");
        skillsMatchLabel.setVisible(true);
    }

    private void setupPreviewButton() {
        previewButton.setDisable(true);
        previewButton.setOnAction(e -> previewResume());
    }
    
    @FXML
    private void handleAttachResume() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
            new FileChooser.ExtensionFilter("Word Documents", "*.doc", "*.docx"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(titleLabel.getScene().getWindow());
        if (file != null) {
            selectedResume = file;
            resumeLabel.setText("Selected: " + file.getName());
        }
    }
    
    @FXML
    private void handleApply() {
        if (!validateApplication()) {
            return;
        }
        
        // Save application details
        applicationStatusLabel.setText("Status: Submitting...");
        saveApplication();
        
        // Here you would typically send the application to a server
        // For now, just show a success message and increment analytics
        AnalyticsController.incrementApplications();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("Application Submitted");
        alert.setContentText("Your application for " + job.getTitle() + " at " + job.getCompany() + 
                           " has been submitted successfully!\n\nYou can track your application status in the Application Tracker.");
        alert.showAndWait();
        
        closeWindow();
    }

    private void saveApplication() {
        // Create an application record
        ApplicationStatus status = new ApplicationStatus(
            job,
            LocalDateTime.now(),
            coverLetterArea.getText(),
            selectedResume.getPath(),
            "Submitted"
        );
        
        // Add to application tracker
        ApplicationTrackerController.addApplication(status);
    }

    private void previewResume() {
        if (selectedResume != null) {
            try {
                Desktop.getDesktop().open(selectedResume);
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Could not preview resume");
                alert.setContentText("Unable to open the file: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
    
    private boolean validateApplication() {
        StringBuilder errors = new StringBuilder();
        
        if (coverLetterArea.getText().trim().isEmpty()) {
            errors.append("Please write a cover letter\n");
        }
        if (selectedResume == null) {
            errors.append("Please attach your resume\n");
        }
        
        if (errors.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validation Error");
            alert.setHeaderText("Please correct the following errors:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }
        
        return true;
    }
    
    private void closeWindow() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}