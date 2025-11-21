package controllers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Job {
    private final String title;
    private final String location;
    private final String category;
    private final String company;
    private final String description;
    private final String requirements;
    private final LocalDateTime postedDate;
    private final LocalDateTime deadline;
    private final List<String> requiredSkills;

    public Job(String title, String location, String category, String company, 
            String description, String requirements, LocalDateTime deadline, String... skills) {
        this.title = title;
        this.location = location;
        this.category = category;
        this.company = company;
        this.description = description;
        this.requirements = requirements;
        this.postedDate = LocalDateTime.now();
        this.deadline = deadline != null ? deadline : LocalDateTime.now().plusDays(30);
        this.requiredSkills = new ArrayList<>(Arrays.asList(skills));
    }

    public Job(String title, String location, String category) {
        this(title, location, category, "", "", "", null);
    }

    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
    public LocalDateTime getDeadline() { return deadline; }
    public List<String> getRequiredSkills() { return new ArrayList<>(requiredSkills); }
    public boolean isExpired() { return LocalDateTime.now().isAfter(deadline); }
    
    public String getCompany() { return company; }
    public String getDescription() { return description; }
    public String getRequirements() { return requirements; }
    public LocalDateTime getPostedDate() { return postedDate; }
    
    @Override
    public String toString() {
        return title + " at " + company + " (" + location + ")";
    }
}