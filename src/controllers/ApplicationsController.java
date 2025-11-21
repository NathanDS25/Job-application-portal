package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.util.Callback;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ApplicationsController {
    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    
    @FXML private TableView<JobApplication> applicationsTable;
    @FXML private TableColumn<JobApplication, LocalDate> dateColumn;
    @FXML private TableColumn<JobApplication, String> companyColumn;
    @FXML private TableColumn<JobApplication, String> positionColumn;
    @FXML private TableColumn<JobApplication, String> statusColumn;
    @FXML private TableColumn<JobApplication, Button> actionsColumn;
    
    @FXML private Button addApplicationBtn;
    @FXML private Button exportBtn;

    private ObservableList<JobApplication> applications;

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        setupButtons();
        loadSampleData();
    }

    private void setupButtons() {
        // Add Application Button
        addApplicationBtn.setOnAction(e -> addNewApplication());
        
        // Export Button (you can implement this later)
        exportBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export");
            alert.setHeaderText(null);
            alert.setContentText("Export functionality will be implemented soon!");
            alert.showAndWait();
        });
    }

    private void addNewApplication() {
        Dialog<JobApplication> dialog = new Dialog<>();
        dialog.setTitle("Add New Application");
        dialog.setHeaderText("Enter job application details");

        // Set the button types
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // Create the form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField companyField = new TextField();
        companyField.setPromptText("Enter company name");
        TextField positionField = new TextField();
        positionField.setPromptText("Enter position");
        TextArea coverLetterArea = new TextArea();
        coverLetterArea.setPromptText("Enter cover letter");
        coverLetterArea.setWrapText(true);
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Submitted", "Interviewing", "Accepted", "Rejected");
        statusBox.setValue("Submitted");

        grid.add(new Label("Company:"), 0, 0);
        grid.add(companyField, 1, 0);
        grid.add(new Label("Position:"), 0, 1);
        grid.add(positionField, 1, 1);
        grid.add(new Label("Cover Letter:"), 0, 2);
        grid.add(coverLetterArea, 1, 2);
        grid.add(new Label("Status:"), 0, 3);
        grid.add(statusBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Enable/Disable save button depending on whether fields are empty
        javafx.scene.Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // Add listeners to enable save button when both fields have content
        companyField.textProperty().addListener((observable, oldValue, newValue) -> 
            saveButton.setDisable(newValue.trim().isEmpty() || positionField.getText().trim().isEmpty()));
        positionField.textProperty().addListener((observable, oldValue, newValue) -> 
            saveButton.setDisable(newValue.trim().isEmpty() || companyField.getText().trim().isEmpty()));

        // Convert the result to a job application when the save button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new JobApplication(
                    LocalDate.now(),
                    companyField.getText().trim(),
                    positionField.getText().trim(),
                    statusBox.getValue()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newApp -> {
            // Save to database
            saveApplicationToDatabase(newApp);
            applications.add(newApp);
            filterApplications(); // Refresh the table view
        });
    }
    
    /**
     * Save application to database
     */
    private void saveApplicationToDatabase(JobApplication app) {
        try {
            int userId = 1; // This should come from authenticated user
            int jobId = getJobIdByPosition(app.getPosition(), app.getCompany());
            
            if (jobId <= 0) {
                System.err.println("Could not find job ID");
                return;
            }
            
            String query = "INSERT INTO applications (user_id, job_id, cover_letter, status) " +
                          "VALUES (?, ?, ?, ?)";
            
            java.sql.Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            java.sql.PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, jobId);
            stmt.setString(3, "Cover letter placeholder");
            stmt.setString(4, app.getStatus());
            
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("Application saved to database");
            
        } catch (java.sql.SQLException e) {
            System.err.println("Error saving application: " + e.getMessage());
        }
    }
    
    /**
     * Get job ID by position and company
     */
    private int getJobIdByPosition(String jobTitle, String company) {
        try {
            String query = "SELECT j.job_id FROM jobs j JOIN companies c ON j.company_id = c.company_id " +
                          "WHERE j.title = ? AND c.company_name = ?";
            
            java.sql.Connection conn = DatabaseManager.getConnection();
            if (conn == null) return -1;
            
            java.sql.PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, jobTitle);
            stmt.setString(2, company);
            
            java.sql.ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int jobId = rs.getInt("job_id");
                rs.close();
                stmt.close();
                return jobId;
            }
            
            rs.close();
            stmt.close();
            return -1;
            
        } catch (java.sql.SQLException e) {
            System.err.println("Error getting job ID: " + e.getMessage());
            return -1;
        }
    }

    private void setupTable() {
        // Set up column cell factories
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("dateApplied"));
        dateColumn.setCellFactory(column -> new TableCell<JobApplication, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
            
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                }
            }
        });

        companyColumn.setCellValueFactory(new PropertyValueFactory<>("company"));
        positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Setup actions column with edit and delete buttons
        actionsColumn.setCellFactory(column -> new TableCell<JobApplication, Button>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox buttonBox = new HBox(5);

            {
                // Initialize buttons
                editButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                buttonBox.setAlignment(Pos.CENTER);
                buttonBox.getChildren().addAll(editButton, deleteButton);

                // Add button actions
                editButton.setOnAction(e -> {
                    JobApplication app = getTableRow().getItem();
                    if (app != null) {
                        editApplication(app);
                    }
                });

                deleteButton.setOnAction(e -> {
                    JobApplication app = getTableRow().getItem();
                    if (app != null) {
                        deleteApplication(app);
                    }
                });
            }

            @Override
            protected void updateItem(Button item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonBox);
                }
            }
        });
        
        // Initialize the observable list and set it to the table
        applications = FXCollections.observableArrayList();
        applicationsTable.setItems(applications);
    }

    private void editApplication(JobApplication application) {
        Dialog<JobApplication> dialog = new Dialog<>();
        dialog.setTitle("Edit Application");
        dialog.setHeaderText("Edit job application details");

        // Set the button types
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // Create the form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField companyField = new TextField(application.getCompany());
        TextField positionField = new TextField(application.getPosition());
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Submitted", "Interviewing", "Accepted", "Rejected");
        statusBox.setValue(application.getStatus());

        grid.add(new Label("Company:"), 0, 0);
        grid.add(companyField, 1, 0);
        grid.add(new Label("Position:"), 0, 1);
        grid.add(positionField, 1, 1);
        grid.add(new Label("Status:"), 0, 2);
        grid.add(statusBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Convert the result to a job application when the save button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new JobApplication(
                    application.getDateApplied(),
                    companyField.getText(),
                    positionField.getText(),
                    statusBox.getValue()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updatedApp -> {
            // Update in database
            updateApplicationInDatabase(updatedApp, application.getCompany(), application.getPosition());
            int index = applications.indexOf(application);
            applications.set(index, updatedApp);
            filterApplications(); // Refresh the table view
        });
    }
    
    /**
     * Update application in database
     */
    private void updateApplicationInDatabase(JobApplication app, String oldCompany, String oldPosition) {
        try {
            int jobId = getJobIdByPosition(app.getPosition(), app.getCompany());
            if (jobId <= 0) return;
            
            String query = "UPDATE applications SET status = ?, updated_date = CURRENT_TIMESTAMP WHERE " +
                          "job_id = ? AND user_id = ?";
            
            java.sql.Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            java.sql.PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, app.getStatus());
            stmt.setInt(2, jobId);
            stmt.setInt(3, 1); // This should be current user ID
            
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("Application updated in database");
            
        } catch (java.sql.SQLException e) {
            System.err.println("Error updating application: " + e.getMessage());
        }
    }

    private void deleteApplication(JobApplication application) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Application");
        alert.setHeaderText("Delete Job Application");
        alert.setContentText("Are you sure you want to delete this application?");

        alert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                applications.remove(application);
            }
        });
    }

    private void setupFilters() {
        // Initialize status filter with options
        statusFilter.getItems().addAll("All", "Applied", "Interview Scheduled", "Rejected", "Accepted");
        statusFilter.setValue("All"); // Set default value

        statusFilter.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filterApplications();
            }
        });

        searchButton.setOnAction(e -> filterApplications());
        searchField.setOnAction(e -> filterApplications());
    }

    private void filterApplications() {
        String searchText = searchField.getText().toLowerCase();
        String status = statusFilter.getValue();

        ObservableList<JobApplication> filteredList = applications.filtered(app ->
            (status == null || status.equals("All") || app.getStatus().equals(status)) &&
            (searchText.isEmpty() || 
             app.getCompany().toLowerCase().contains(searchText) ||
             app.getPosition().toLowerCase().contains(searchText))
        );

        applicationsTable.setItems(filteredList);
    }

    private void loadSampleData() {
        applications.addAll(
            new JobApplication(LocalDate.now(), "Google", "Software Engineer", "Applied"),
            new JobApplication(LocalDate.now().minusDays(2), "Microsoft", "Senior Developer", "Interview Scheduled"),
            new JobApplication(LocalDate.now().minusDays(5), "Amazon", "Full Stack Developer", "Rejected"),
            new JobApplication(LocalDate.now().minusDays(7), "Apple", "iOS Developer", "Accepted")
        );
    }

    // Inner class to represent a job application
    public static class JobApplication {
        private final LocalDate dateApplied;
        private final String company;
        private final String position;
        private final String status;

        public JobApplication(LocalDate dateApplied, String company, String position, String status) {
            this.dateApplied = dateApplied;
            this.company = company;
            this.position = position;
            this.status = status;
        }

        // Getters
        public LocalDate getDateApplied() { return dateApplied; }
        public String getCompany() { return company; }
        public String getPosition() { return position; }
        public String getStatus() { return status; }
    }
}
