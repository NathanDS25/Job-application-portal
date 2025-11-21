package controllers;

import java.time.LocalDateTime;

public class ApplicationStatus {
    private final Job job;
    private final LocalDateTime appliedDate;
    private final String coverLetter;
    private final String resumePath;
    private String status;
    
    public ApplicationStatus(Job job, LocalDateTime appliedDate, String coverLetter, String resumePath, String status) {
        this.job = job;
        this.appliedDate = appliedDate;
        this.coverLetter = coverLetter;
        this.resumePath = resumePath;
        this.status = status;
    }
    
    public Job getJob() { return job; }
    public LocalDateTime getAppliedDate() { return appliedDate; }
    public LocalDateTime getSubmittedDate() { return appliedDate; }
    public String getCoverLetter() { return coverLetter; }
    public String getResumePath() { return resumePath; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}