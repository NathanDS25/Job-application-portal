package controllers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Initialize SceneManager with primary stage
            SceneManager.setPrimaryStage(primaryStage);
            
            // Show login screen first
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            
            LoginController controller = loader.getController();
            
            Scene scene = new Scene(root);
            primaryStage.setTitle("Job Portal - Login");
            primaryStage.setScene(scene);
            primaryStage.show();
            
        } catch (Exception e) {
            System.err.println("Error loading login screen: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback to dashboard if login.fxml not found
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root);
                primaryStage.setTitle("Job Portal");
                primaryStage.setScene(scene);
                primaryStage.show();
            } catch (Exception e2) {
                System.err.println("Fallback failed: " + e2.getMessage());
                throw e;
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}