package controllers;

import java.io.File;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

public class ResumeBuilderController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextArea educationArea;
    @FXML private TextArea experienceArea;
    @FXML private TextArea previewArea;

    @FXML
    public void updatePreview() {
        if (!validateForm()) return;
        
        StringBuilder resume = new StringBuilder();
        resume.append("RESUME\n");
        resume.append("======\n\n");
        
        resume.append("Personal Information:\n");
        resume.append("-------------------\n");
        resume.append("Name: ").append(nameField.getText()).append("\n");
        resume.append("Email: ").append(emailField.getText()).append("\n\n");
        
        resume.append("Education:\n");
        resume.append("----------\n");
        resume.append(educationArea.getText()).append("\n\n");
        
        resume.append("Experience:\n");
        resume.append("-----------\n");
        resume.append(experienceArea.getText());
        
        previewArea.setText(resume.toString());
    }

    @FXML
    public void exportResume() {
        if (!validateForm()) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Resume");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        
        File file = fileChooser.showSaveDialog(previewArea.getScene().getWindow());
        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(previewArea.getText());
                showAlert("Success", "Resume saved successfully!");
            } catch (IOException e) {
                showAlert("Error", "Failed to save resume: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation Error");
            alert.setHeaderText("Missing Required Fields");
            alert.setContentText("Please enter both your name and email.");
            alert.showAndWait();
            return false;
        }
        return true;
    }
}

