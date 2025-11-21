package controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * SceneManager handles navigation between different scenes/screens
 * Manages: Login → JobSeeker Dashboard or Employer Dashboard
 */
public class SceneManager {
    private static Stage primaryStage;
    private static AuthenticationManager.User currentUser;

    /**
     * Initialize scene manager with primary stage
     */
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    /**
     * Set currently authenticated user
     */
    public static void setCurrentUser(AuthenticationManager.User user) {
        currentUser = user;
    }

    /**
     * Get currently authenticated user
     */
    public static AuthenticationManager.User getCurrentUser() {
        return currentUser;
    }

    /**
     * Show login screen
     */
    public static void showLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Login");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading login screen: " + e.getMessage());
        }
    }

    /**
     * Show job seeker dashboard
     */
    public static void showJobSeekerDashboard(AuthenticationManager.User user) {
        try {
            currentUser = user;
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            if (controller != null) {
                controller.initializeWithUser(user);
            }

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Dashboard");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading job seeker dashboard: " + e.getMessage());
        }
    }

    /**
     * Show employer dashboard
     */
    public static void showEmployerDashboard(AuthenticationManager.User user) {
        try {
            currentUser = user;
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/employer_dashboard.fxml"));
            Parent root = loader.load();

            EmployerDashboardController controller = loader.getController();
            if (controller != null) {
                controller.initializeWithUser(user);
            }

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Employer Dashboard");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading employer dashboard: " + e.getMessage());
        }
    }

    /**
     * Show job search screen
     */
    public static void showJobSearchScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/job_search.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Search Jobs");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading job search screen: " + e.getMessage());
        }
    }

    /**
     * Show profile screen
     */
    public static void showProfileScreen(AuthenticationManager.User user) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/profile.fxml"));
            Parent root = loader.load();

            // Note: profile.fxml needs to be created
            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Profile");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading profile screen: " + e.getMessage());
        }
    }

    /**
     * Show application tracker screen
     */
    public static void showApplicationTracker() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/application_tracker.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Application Tracker");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading application tracker: " + e.getMessage());
        }
    }

    /**
     * Show job details screen
     */
    public static void showJobDetails(Job job) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/views/job_details.fxml"));
            Parent root = loader.load();

            JobDetailsController controller = loader.getController();
            if (controller != null) {
                controller.setJob(job);
            }

            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - " + job.getTitle());
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error loading job details: " + e.getMessage());
        }
    }

    /**
     * Logout and return to login screen
     */
    public static void logout() {
        currentUser = null;
        showLoginScreen();
    }

    /**
     * Get primary stage
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}
