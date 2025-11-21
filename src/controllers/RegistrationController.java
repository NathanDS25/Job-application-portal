package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * RegistrationController handles new user registration workflow.
 */
public class RegistrationController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private TextField firstNameField;
    
    @FXML
    private TextField lastNameField;
    
    @FXML
    private ComboBox<String> userTypeCombo;
    
    @FXML
    private Button registerButton;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Label messageLabel;
    
    private AuthenticationManager authManager;

    /**
     * Initialize the controller
     */
    public void initialize() {
        authManager = new AuthenticationManager();
        messageLabel.setText("");
        
        // Populate user type combo box
        userTypeCombo.getItems().addAll("job_seeker", "employer");
        userTypeCombo.setValue("job_seeker");
    }

    /**
     * Handle register button click
     */
    @FXML
    private void handleRegister() {
        // Get form inputs
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String userType = userTypeCombo.getValue();

        // Validate inputs
        if (!validateInputs(username, email, password, confirmPassword, firstName, lastName)) {
            return;
        }

        // Register user
        if (authManager.registerUser(username, email, password, firstName, lastName, userType)) {
            showMessage("✅ Registration successful! You can now login.", "success");
            clearForm();
            
            // Close after successful registration - user needs to login with new credentials
            new java.util.Timer().schedule(
                new java.util.TimerTask() {
                    @Override
                    public void run() {
                        try {
                            Stage stage = (Stage) registerButton.getScene().getWindow();
                            stage.close();
                        } catch (Exception e) {
                            System.err.println("Error closing window: " + e.getMessage());
                        }
                    }
                },
                2000 // Close after 2 seconds
            );
        } else {
            showMessage("❌ Registration failed. Please try again.", "error");
        }
    }

    /**
     * Handle cancel button click
     */
    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Validate registration form inputs
     * @return true if all inputs are valid
     */
    private boolean validateInputs(String username, String email, String password,
                                   String confirmPassword, String firstName, String lastName) {
        
        // Check if fields are empty
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() ||
            confirmPassword.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            showMessage("All fields are required", "error");
            return false;
        }

        // Check username length
        if (username.length() < 3 || username.length() > 50) {
            showMessage("Username must be between 3 and 50 characters", "error");
            return false;
        }

        // Check email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showMessage("Please enter a valid email address", "error");
            return false;
        }

        // Check password length
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters", "error");
            return false;
        }

        // Check password match
        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match", "error");
            confirmPasswordField.clear();
            return false;
        }

        // Check name length
        if (firstName.length() > 100 || lastName.length() > 100) {
            showMessage("Names must be less than 100 characters", "error");
            return false;
        }

        return true;
    }

    /**
     * Display message to user
     * @param message Message to display
     * @param type Message type ("success" or "error")
     */
    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        if ("success".equals(type)) {
            messageLabel.setStyle("-fx-text-fill: green;");
        } else {
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Clear all form fields
     */
    private void clearForm() {
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        firstNameField.clear();
        lastNameField.clear();
        userTypeCombo.setValue("job_seeker");
    }
}
