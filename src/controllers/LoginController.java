package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * LoginController handles user authentication and login workflow.
 * Routes authenticated users to appropriate dashboard based on user type.
 */
public class LoginController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    @FXML
    private Button registerButton;
    
    @FXML
    private Label errorLabel;
    
    private AuthenticationManager authManager;

    /**
     * Initialize the controller
     */
    public void initialize() {
        authManager = new AuthenticationManager();
        errorLabel.setText("");
    }

    /**
     * Handle login button click
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        // Authenticate user
        AuthenticationManager.User user = authManager.authenticateUser(username, password);

        if (user != null) {
            System.out.println("Login successful for user: " + username);
            navigateToUserDashboard(user);
        } else {
            showError("Invalid username or password");
            passwordField.clear();
        }
    }

    /**
     * Handle register button click
     */
    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/registration.fxml"));
            Parent registrationScene = loader.load();
            Stage registrationStage = new Stage();
            registrationStage.setTitle("Register");
            registrationStage.setScene(new Scene(registrationScene));
            registrationStage.show();
        } catch (Exception e) {
            showError("Error loading registration form: " + e.getMessage());
        }
    }

    /**
     * Navigate to appropriate dashboard based on user type
     * @param user Authenticated user
     */
    private void navigateToUserDashboard(AuthenticationManager.User user) {
        try {
            Parent dashboardScene;
            String title;

            if ("employer".equals(user.getUserType())) {
                // Load employer dashboard
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/employer_dashboard.fxml"));
                dashboardScene = loader.load();
                EmployerDashboardController controller = loader.getController();
                controller.initializeWithUser(user);
                title = "Employer Dashboard - " + user.getFirstName();
            } else {
                // Load job seeker dashboard
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard.fxml"));
                dashboardScene = loader.load();
                DashboardController controller = loader.getController();
                controller.initializeWithUser(user);
                title = "Job Portal - " + user.getFirstName();
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(dashboardScene));
            stage.show();

        } catch (Exception e) {
            showError("Error loading dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Display error message
     * @param message Error message to display
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: red;");
    }
}
