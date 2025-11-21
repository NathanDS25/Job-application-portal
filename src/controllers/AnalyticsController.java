package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;

public class AnalyticsController {
    @FXML private Label totalApplicationsLabel;
    @FXML private Label successRateLabel;
    @FXML private Label resumeExportsLabel;
    @FXML private VBox chartContainer;
    
    // Simulated data
    private static int totalApplications = 45;
    private static int successfulApplications = 8;
    private static int resumeExports = 32;
    
    @FXML
    public void initialize() {
        loadAnalyticsFromDatabase();
        updateMetrics();
        createCharts();
    }
    
    private void loadAnalyticsFromDatabase() {
        try {
            // Get total applications count
            String query1 = "SELECT COUNT(*) as count FROM applications";
            java.sql.ResultSet rs1 = DatabaseManager.executeQuery(query1);
            if (rs1 != null && rs1.next()) {
                totalApplications = rs1.getInt("count");
                rs1.close();
            }
            
            // Get successful applications count
            String query2 = "SELECT COUNT(*) as count FROM applications WHERE status = 'Interviewing'";
            java.sql.ResultSet rs2 = DatabaseManager.executeQuery(query2);
            if (rs2 != null && rs2.next()) {
                successfulApplications = rs2.getInt("count");
                rs2.close();
            }
            
            // Get resume exports count (estimated from analytics)
            String query3 = "SELECT COUNT(*) as count FROM analytics WHERE event_type = 'resume_download'";
            java.sql.ResultSet rs3 = DatabaseManager.executeQuery(query3);
            if (rs3 != null && rs3.next()) {
                resumeExports = rs3.getInt("count");
                rs3.close();
            }
        } catch (java.sql.SQLException e) {
            System.err.println("Error loading analytics from database: " + e.getMessage());
        }
    }
    
    private void createCharts() {
        // Create bar chart for job categories
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> categoryChart = new BarChart<>(xAxis, yAxis);
        
        categoryChart.setTitle("Applications by Job Category");
        xAxis.setLabel("Category");
        yAxis.setLabel("Number of Applications");
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Engineering", 18));
        series.getData().add(new XYChart.Data<>("Data Science", 12));
        series.getData().add(new XYChart.Data<>("Design", 8));
        series.getData().add(new XYChart.Data<>("Management", 7));
        
        categoryChart.getData().add(series);
        categoryChart.setLegendVisible(false);
        categoryChart.setPrefHeight(300);
        
        // Create pie chart for application status
        PieChart statusChart = new PieChart();
        statusChart.setTitle("Application Status Distribution");
        
        PieChart.Data pending = new PieChart.Data("Pending Review", totalApplications - successfulApplications);
        PieChart.Data successful = new PieChart.Data("Successful", successfulApplications);
        PieChart.Data viewed = new PieChart.Data("In Review", 15);
        PieChart.Data rejected = new PieChart.Data("Rejected", 12);
        
        statusChart.getData().addAll(pending, successful, viewed, rejected);
        statusChart.setPrefHeight(300);
        
        VBox.setVgrow(categoryChart, Priority.ALWAYS);
        VBox.setVgrow(statusChart, Priority.ALWAYS);
        
        chartContainer.setAlignment(Pos.CENTER);
        chartContainer.getChildren().addAll(categoryChart, statusChart);
    }
    
    public static void incrementApplications() {
        totalApplications++;
    }
    
    public static void incrementSuccessfulApplications() {
        successfulApplications++;
    }
    
    public static void incrementResumeExports() {
        resumeExports++;
    }
    
    public void updateMetrics() {
        totalApplicationsLabel.setText(String.format("Total Applications\n%d", totalApplications));
        
        double successRate = totalApplications > 0 
            ? (double) successfulApplications / totalApplications * 100 
            : 0.0;
        successRateLabel.setText(String.format("Success Rate\n%.1f%%", successRate));
        
        resumeExportsLabel.setText(String.format("Resume Downloads\n%d", resumeExports));
    }
}