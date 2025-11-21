package controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;
import java.net.URL;
import java.util.logging.Logger;
import java.util.logging.Level;

public class DashboardController {
    private AuthenticationManager.User currentUser;
    @FXML
    public void openCourses(ActionEvent event) {
        openModule("courses.fxml", "Courses");
    }
    
    public void initializeWithUser(AuthenticationManager.User user) {
        this.currentUser = user;
    }

    @FXML
    public void openResumeBuilder() {
        openModule("resume_builder.fxml", "Resume Builder");
    }

    @FXML
    public void openJobSearch() {
        openModule("job_search.fxml", "Job Search");
    }

    @FXML
    public void openApplications() {
        openModule("applications.fxml", "My Applications");
    }

    @FXML
    public void openAnalytics() {
        openModule("analytics.fxml", "Analytics Dashboard");
    }

    private static final Logger LOGGER = Logger.getLogger(DashboardController.class.getName());
    
    private void openModule(String fxmlFile, String title) {
        try {
            LOGGER.info("Attempting to open: " + fxmlFile);
            URL resource = getClass().getResource("/views/" + fxmlFile);
            
            if (resource == null) {
                throw new IOException("Cannot find resource: /views/" + fxmlFile);
            }
            
            LOGGER.info("Loading FXML from: " + resource.toString());
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            
            Platform.runLater(() -> {
                try {
                    Stage stage = new Stage();
                    stage.setTitle(title);
                    stage.setScene(new Scene(root, 800, 600));
                    stage.show();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Error creating stage for " + fxmlFile, e);
                }
            });
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error loading " + fxmlFile, e);
        }
    }
}