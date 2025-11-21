package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

public class CoursesController {
    @FXML private ListView<Course> courseList;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private Label enrollmentStatus;

    private ObservableList<Course> allCourses;
    private ObservableList<Course> enrolledCourses;

    public static class Course {
        private final String title;
        private final String description;
        private final String category;
        private final String duration;
        private boolean enrolled;
        private double progress;

        public Course(String title, String description, String category, String duration) {
            this.title = title;
            this.description = description;
            this.category = category;
            this.duration = duration;
            this.enrolled = false;
            this.progress = 0.0;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getDuration() { return duration; }
        public boolean isEnrolled() { return enrolled; }
        public void setEnrolled(boolean enrolled) { this.enrolled = enrolled; }
        public double getProgress() { return progress; }
        public void setProgress(double progress) { this.progress = progress; }

        @Override
        public String toString() {
            return title;
        }
    }

    @FXML
    public void initialize() {
        // Initialize lists
        allCourses = FXCollections.observableArrayList();
        enrolledCourses = FXCollections.observableArrayList();

        // Load courses from database
        loadCoursesFromDatabase();

        // Set up category filter
        setupCategoryFilter();

        // Setup course list view with custom cell factory
        setupCourseListView();
    }

    private void loadCoursesFromDatabase() {
        try {
            String query = "SELECT course_id, title, description, category, duration_hours FROM courses ORDER BY title";
            
            java.sql.ResultSet rs = DatabaseManager.executeQuery(query);
            
            if (rs != null) {
                int count = 0;
                while (rs.next()) {
                    String title = rs.getString("title");
                    String description = rs.getString("description");
                    String category = rs.getString("category");
                    int durationHours = rs.getInt("duration_hours");
                    String duration = durationHours + " hours";
                    
                    allCourses.add(new Course(title, description, category, duration));
                    count++;
                }
                rs.close();
                System.out.println("✓ Loaded " + count + " courses from database");
            } else {
                // If database returns null (demo mode or no connection), load sample courses
                System.out.println("Database unavailable, loading sample courses...");
                loadSampleCourses();
            }
        } catch (Exception e) {
            System.err.println("Error loading courses from database: " + e.getMessage());
            System.out.println("Loading sample courses as fallback...");
            loadSampleCourses();
        }
    }

    private void loadSampleCourses() {
        // Fallback to sample courses if database connection fails
        allCourses.addAll(
            // Programming Courses
            new Course("Java Programming", "Learn object-oriented coding and Java fundamentals", "Programming", "12 weeks"),
            new Course("Python Basics", "Start coding with Python - the easiest programming language", "Programming", "8 weeks"),
            new Course("Advanced JavaScript", "Master JavaScript ES6+, async programming, and frameworks", "Programming", "10 weeks"),
            new Course("C++ for Beginners", "Learn system-level programming with C++", "Programming", "14 weeks"),
            new Course("Go Programming", "Build fast and scalable applications with Go", "Programming", "6 weeks"),
            
            // Data Science & AI
            new Course("Python for Data Science", "Analyze and visualize data using Python", "Data Science", "8 weeks"),
            new Course("Machine Learning", "AI and ML fundamentals with practical applications", "Data Science", "14 weeks"),
            new Course("Data Analysis with Pandas", "Master data manipulation and analysis", "Data Science", "6 weeks"),
            new Course("Deep Learning Fundamentals", "Neural networks and deep learning frameworks", "Data Science", "12 weeks"),
            new Course("Statistics for Data Scientists", "Statistical methods and hypothesis testing", "Data Science", "8 weeks"),
            
            // Web Development
            new Course("Web Development", "HTML, CSS, JavaScript basics and modern frameworks", "Web Development", "16 weeks"),
            new Course("React.js Mastery", "Build interactive UIs with React", "Web Development", "10 weeks"),
            new Course("Vue.js Complete Course", "Learn Vue.js from basics to advanced", "Web Development", "9 weeks"),
            new Course("Full Stack Development", "MERN stack - MongoDB, Express, React, Node.js", "Web Development", "20 weeks"),
            new Course("API Development with Node.js", "Build robust REST APIs and backend services", "Web Development", "10 weeks"),
            
            // Design
            new Course("UI/UX Design", "Principles of user-centered design and prototyping", "Design", "10 weeks"),
            new Course("Figma for Designers", "Professional UI/UX design with Figma tool", "Design", "6 weeks"),
            new Course("Web Design Principles", "Color theory, typography, and layout design", "Design", "8 weeks"),
            new Course("Mobile App Design", "Design beautiful mobile applications", "Design", "8 weeks"),
            
            // Cloud & DevOps
            new Course("Cloud Computing", "AWS, Azure, and cloud architecture basics", "Cloud", "8 weeks"),
            new Course("AWS Solutions Architect", "Design scalable solutions on AWS", "Cloud", "12 weeks"),
            new Course("Docker & Kubernetes", "Containerization and orchestration", "Cloud", "10 weeks"),
            new Course("DevOps Fundamentals", "CI/CD pipelines, monitoring, and deployment", "Cloud", "10 weeks"),
            
            // Marketing & Business
            new Course("Digital Marketing", "SEO, social media, and analytics strategies", "Marketing", "6 weeks"),
            new Course("Social Media Marketing", "Master social platforms and content strategy", "Marketing", "5 weeks"),
            new Course("Content Marketing Strategy", "Create compelling content that converts", "Marketing", "6 weeks"),
            new Course("Email Marketing Mastery", "Build effective email campaigns", "Marketing", "4 weeks"),
            
            // Database
            new Course("SQL Database Fundamentals", "Learn SQL and database design", "Database", "8 weeks"),
            new Course("MongoDB Mastery", "NoSQL databases with MongoDB", "Database", "7 weeks"),
            new Course("Advanced SQL Queries", "Complex queries, optimization, and tuning", "Database", "6 weeks"),
            
            // Cybersecurity
            new Course("Cybersecurity Basics", "Introduction to security principles and threats", "Cybersecurity", "8 weeks"),
            new Course("Network Security", "Secure networking and firewall configuration", "Cybersecurity", "10 weeks"),
            new Course("Ethical Hacking", "Learn penetration testing and security auditing", "Cybersecurity", "12 weeks")
        );
    }

    private void setupCategoryFilter() {
        // Get unique categories
        ObservableList<String> categories = FXCollections.observableArrayList("All Categories");
        categories.addAll(allCourses.stream()
                .map(Course::getCategory)
                .distinct()
                .sorted()
                .toList());
        
        categoryFilter.setItems(categories);
        categoryFilter.setValue("All Categories");
        
        // Add listener for filtering
        categoryFilter.setOnAction(e -> filterCourses());
    }

    private void setupCourseListView() {
        courseList.setItems(allCourses);
        courseList.setCellFactory(lv -> new ListCell<Course>() {
            private final Button enrollButton = new Button();
            private final Label progressLabel = new Label();
            private final ProgressBar progressBar = new ProgressBar();
            
            {
                enrollButton.setStyle("-fx-background-color: purple; -fx-text-fill: white;");
                progressBar.setMaxWidth(100);
            }

            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                if (empty || course == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    // Create layout
                    VBox container = new VBox(5);
                    Label titleLabel = new Label(course.getTitle());
                    titleLabel.setStyle("-fx-font-weight: bold;");
                    Label descLabel = new Label(course.getDescription());
                    Label detailsLabel = new Label(
                        String.format("Category: %s | Duration: %s", 
                        course.getCategory(), course.getDuration())
                    );
                    detailsLabel.setStyle("-fx-text-fill: #666;");

                    HBox controls = new HBox(10);
                    controls.setAlignment(Pos.CENTER_LEFT);

                    if (course.isEnrolled()) {
                        enrollButton.setText("Enrolled");
                        enrollButton.setDisable(true);
                        progressBar.setProgress(course.getProgress());
                        progressLabel.setText(String.format("%.0f%%", course.getProgress() * 100));
                        controls.getChildren().addAll(enrollButton, progressBar, progressLabel);
                    } else {
                        enrollButton.setText("Enroll");
                        enrollButton.setOnAction(e -> enrollInCourse(course));
                        controls.getChildren().add(enrollButton);
                    }

                    container.getChildren().addAll(titleLabel, descLabel, detailsLabel, controls);
                    setGraphic(container);
                    setText(null);
                }
            }
        });

        // Add click listener for course details
        courseList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Course selectedCourse = courseList.getSelectionModel().getSelectedItem();
                if (selectedCourse != null) {
                    showCourseDetails(selectedCourse);
                }
            }
        });
    }

    private void filterCourses() {
        String category = categoryFilter.getValue();
        if (category == null || category.equals("All Categories")) {
            courseList.setItems(allCourses);
        } else {
            FilteredList<Course> filteredCourses = new FilteredList<>(allCourses, 
                course -> course.getCategory().equals(category));
            courseList.setItems(filteredCourses);
        }
    }

    private void enrollInCourse(Course course) {
        course.setEnrolled(true);
        course.setProgress(0.0);
        enrolledCourses.add(course);
        
        // Force the list to refresh
        courseList.refresh();
        
        // Show enrollment confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Enrollment Successful");
        alert.setHeaderText(null);
        alert.setContentText("You have successfully enrolled in: " + course.getTitle());
        alert.showAndWait();
    }

    private void showCourseDetails(Course course) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Course Details");
        dialog.setHeaderText(course.getTitle());

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        content.getChildren().addAll(
            new Label("Description: " + course.getDescription()),
            new Label("Category: " + course.getCategory()),
            new Label("Duration: " + course.getDuration()),
            new Label("Status: " + (course.isEnrolled() ? "Enrolled" : "Not Enrolled"))
        );

        if (course.isEnrolled()) {
            ProgressBar progressBar = new ProgressBar(course.getProgress());
            progressBar.setMaxWidth(Double.MAX_VALUE);
            content.getChildren().addAll(
                new Label("Progress:"),
                progressBar,
                new Label(String.format("%.0f%% Complete", course.getProgress() * 100))
            );
        }

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
}