package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

public class JobSearchController {
    @FXML private TextField searchField;
    @FXML private TableView<Job> jobTable;
    @FXML private TableColumn<Job, String> titleColumn;
    @FXML private TableColumn<Job, String> locationColumn;
    @FXML private TableColumn<Job, String> categoryColumn;
    @FXML private TableColumn<Job, String> companyColumn;
    @FXML private ComboBox<String> categoryBox;
    @FXML private Button postJobButton;
    
    private ObservableList<Job> jobs = FXCollections.observableArrayList();
    private ObservableList<Job> allJobs = FXCollections.observableArrayList();
    @FXML
    public void initialize() {
        // Setup table columns
        titleColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTitle()));
        locationColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getLocation()));
        categoryColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCategory()));
        companyColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCompany()));
        
        // Load jobs from database
        loadJobsFromDatabase();
        
        // Initialize the jobs list and table
        jobs.addAll(allJobs);
        jobTable.setItems(jobs);

        // Setup category filter
        updateCategoryFilter();
        
        // Setup double-click handler for job details
        jobTable.setRowFactory(tv -> {
            TableRow<Job> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showJobDetails(row.getItem());
                }
            });
            return row;
        });
    }
    
    private void loadJobsFromDatabase() {
        loadJobsFromDatabase(null, null);
    }
    
    /**
     * Load jobs from database with optional category and location filters
     */
    private void loadJobsFromDatabase(String category, String location) {
        // DEMO MODE: Use hardcoded demo jobs
        if (DatabaseManager.isDemoMode()) {
            loadDemoJobs();
            return;
        }
        
        try {
            StringBuilder query = new StringBuilder(
                "SELECT j.job_id, j.title, j.location, j.category, j.company_id, c.company_name, " +
                "j.description, j.requirements, j.deadline FROM jobs j " +
                "JOIN companies c ON j.company_id = c.company_id WHERE j.status = 'Active'"
            );
            
            // Add category filter if specified
            if (category != null && !category.isEmpty() && !"All Categories".equals(category)) {
                query.append(" AND j.category = '").append(category).append("'");
            }
            
            // Add location filter if specified
            if (location != null && !location.isEmpty() && !"All Locations".equals(location)) {
                query.append(" AND j.location = '").append(location).append("'");
            }
            
            ResultSet rs = DatabaseManager.executeQuery(query.toString());
            
            if (rs != null) {
                while (rs.next()) {
                    String title = rs.getString("title");
                    String loc = rs.getString("location");
                    String cat = rs.getString("category");
                    String company = rs.getString("company_name");
                    String description = rs.getString("description");
                    String requirements = rs.getString("requirements");
                    
                    // Create job and add to list
                    Job job = new Job(title, loc, cat, company, description, requirements, 
                                     rs.getTimestamp("deadline").toLocalDateTime());
                    allJobs.add(job);
                }
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("Error loading jobs from database: " + e.getMessage());
            loadSampleJobs();
        }
    }
    
    private void loadSampleJobs() {
        // Fallback to sample data if database connection fails
        allJobs.addAll(
            new Job("Software Engineer", "San Francisco, CA", "Engineering", "TechCorp", 
                "Join our team to build next-gen software solutions", 
                "- 3+ years of experience\n- Strong Java skills\n- Team player",
                LocalDateTime.now().plusDays(30),
                "Java", "Spring", "SQL"),
            new Job("Data Scientist", "Seattle, WA", "Data Science", "DataCo",
                "Help us unlock insights from our vast data collections",
                "- MS/PhD in related field\n- Python, R expertise\n- ML experience",
                LocalDateTime.now().plusDays(45),
                "Python", "R", "Machine Learning", "Statistics"),
            new Job("Full Stack Developer", "New York, NY", "Engineering", "WebTech",
                "Build modern web applications from front to back",
                "- JavaScript/TypeScript\n- Node.js\n- React expertise",
                LocalDateTime.now().plusDays(15),
                "JavaScript", "TypeScript", "React", "Node.js")
        );
    }
    
    @FXML
    public void filterJobs() {
        applyFilters();
    }

    @FXML
    public void filterByCategory() {
        applyFilters();
    }

    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase();
        String selectedCategory = categoryBox.getValue();
        String selectedLocation = "All Locations"; // Add location filter support later
        
        // Clear and reload from database with filters
        allJobs.clear();
        loadJobsFromDatabase(selectedCategory, selectedLocation);
        
        // Additional in-memory search filtering by title/company
        ObservableList<Job> filteredJobs = FXCollections.observableArrayList();
        for (Job job : allJobs) {
            boolean matchesSearch = searchText.isEmpty() || 
                job.getTitle().toLowerCase().contains(searchText) ||
                job.getCompany().toLowerCase().contains(searchText);
                
            if (matchesSearch) {
                filteredJobs.add(job);
            }
        }
        
        jobs.clear();
        jobs.addAll(filteredJobs);
    }
    
    private void updateCategoryFilter() {
        Set<String> categories = allJobs.stream()
            .map(Job::getCategory)
            .collect(Collectors.toSet());
        categoryBox.getItems().clear();
        categoryBox.getItems().add("All Categories");
        categoryBox.getItems().addAll(categories);
        categoryBox.setValue("All Categories");
    }
    
    @FXML
    private void handlePostJob() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/post_job.fxml"));
            Parent root = loader.load();
            
            JobPostController controller = loader.getController();
            controller.setJobsList(allJobs);
            
            Stage stage = new Stage();
            stage.setTitle("Post New Job");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
            updateCategoryFilter();
        } catch (IOException e) {
            showError("Error", "Could not open post job form", e.getMessage());
        }
    }
    
    private void showJobDetails(Job job) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/job_details.fxml"));
            Parent root = loader.load();
            
            JobDetailsController controller = loader.getController();
            controller.setJob(job);
            
            Stage stage = new Stage();
            stage.setTitle(job.getTitle() + " at " + job.getCompany());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            showError("Error", "Could not open job details", e.getMessage());
        }
    }
    
    private void showError(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Load demo jobs for demo mode
     */
    private void loadDemoJobs() {
        if (jobs == null) {
            jobs = FXCollections.observableArrayList();
        }
        jobs.clear();
        
        LocalDateTime deadline = LocalDateTime.now().plusDays(30);
        jobs.add(new Job("Senior Java Developer", "New York", "IT", "Tech Corp", "Experienced Java developer needed", "5+ years", deadline));
        jobs.add(new Job("Full Stack Developer", "San Francisco", "IT", "Innovation Labs", "Frontend + Backend developer", "3+ years", deadline));
        jobs.add(new Job("Product Manager", "New York", "Management", "StartUp Inc", "Lead product strategy", "2+ years", deadline));
        jobs.add(new Job("Data Scientist", "Boston", "IT", "Data Insights", "Machine learning expert", "4+ years", deadline));
        jobs.add(new Job("UI/UX Designer", "San Francisco", "Design", "Design Studio", "Creative design expert", "2+ years", deadline));
        jobs.add(new Job("DevOps Engineer", "Chicago", "IT", "Cloud Systems", "Infrastructure specialist", "3+ years", deadline));
        jobs.add(new Job("Business Analyst", "New York", "Management", "Finance Corp", "Business process analyst", "2+ years", deadline));
        jobs.add(new Job("QA Engineer", "Boston", "IT", "Quality Assurance", "Testing specialist", "2+ years", deadline));
        System.out.println("✅ Loaded demo jobs");
    }
}