package controllers;

import java.sql.*;

/**
 * EmailNotificationManager handles sending email notifications.
 * Supports application status updates, job matches, and messages.
 */
public class EmailNotificationManager {
    
    // Email configuration (would use real SMTP in production)
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 587;
    private static final String FROM_EMAIL = "jobportal@example.com";
    private static final String FROM_PASSWORD = "app_password";
    
    /**
     * Send application status changed notification
     * @param candidateId Candidate user ID
     * @param jobTitle Job title
     * @param status New status (Accepted, Rejected, Interviewing)
     * @param companyName Company name
     */
    public static void sendApplicationStatusNotification(int candidateId, String jobTitle, 
                                                        String status, String companyName) {
        try {
            String candidateEmail = getUserEmail(candidateId);
            if (candidateEmail == null) return;
            
            String subject = "Application Status Update: " + jobTitle;
            String body = buildStatusEmailBody(candidateId, jobTitle, status, companyName);
            
            // Log notification to database
            logNotification(candidateId, "application_status_changed", subject, body, candidateEmail);
            
            // In production, send actual email here
            System.out.println("Notification would be sent to: " + candidateEmail);
            System.out.println("Subject: " + subject);
            System.out.println("Body: " + body);
            
        } catch (Exception e) {
            System.err.println("Error sending notification: " + e.getMessage());
        }
    }
    
    /**
     * Send job match notification
     * @param candidateId Candidate user ID
     * @param jobTitle Job title
     * @param matchScore Match score (0-100)
     * @param companyName Company name
     */
    public static void sendJobMatchNotification(int candidateId, String jobTitle, 
                                               float matchScore, String companyName) {
        try {
            String candidateEmail = getUserEmail(candidateId);
            if (candidateEmail == null) return;
            
            String subject = "New Job Match: " + jobTitle + " (" + (int)matchScore + "% match)";
            String body = buildJobMatchEmailBody(jobTitle, matchScore, companyName);
            
            logNotification(candidateId, "job_match", subject, body, candidateEmail);
            
            System.out.println("Job match notification would be sent to: " + candidateEmail);
            System.out.println("Subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Error sending job match notification: " + e.getMessage());
        }
    }
    
    /**
     * Send new application received notification to employer
     * @param employerId Employer user ID
     * @param candidateName Candidate name
     * @param jobTitle Job title
     * @param candidateEmail Candidate email
     */
    public static void sendNewApplicationNotification(int employerId, String candidateName, 
                                                      String jobTitle, String candidateEmail) {
        try {
            String employerEmail = getUserEmail(employerId);
            if (employerEmail == null) return;
            
            String subject = "New Application: " + candidateName + " for " + jobTitle;
            String body = buildNewApplicationEmailBody(candidateName, jobTitle, candidateEmail);
            
            logNotification(employerId, "new_application", subject, body, employerEmail);
            
            System.out.println("New application notification would be sent to: " + employerEmail);
            System.out.println("Subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Error sending new application notification: " + e.getMessage());
        }
    }
    
    /**
     * Send interview scheduled notification
     * @param candidateId Candidate user ID
     * @param jobTitle Job title
     * @param interviewDate Interview date
     * @param interviewTime Interview time
     * @param companyName Company name
     */
    public static void sendInterviewNotification(int candidateId, String jobTitle, 
                                                 String interviewDate, String interviewTime, 
                                                 String companyName) {
        try {
            String candidateEmail = getUserEmail(candidateId);
            if (candidateEmail == null) return;
            
            String subject = "Interview Scheduled: " + jobTitle + " at " + companyName;
            String body = buildInterviewEmailBody(jobTitle, interviewDate, interviewTime, companyName);
            
            logNotification(candidateId, "interview_scheduled", subject, body, candidateEmail);
            
            System.out.println("Interview notification would be sent to: " + candidateEmail);
            System.out.println("Subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Error sending interview notification: " + e.getMessage());
        }
    }
    
    /**
     * Send job offer notification
     * @param candidateId Candidate user ID
     * @param jobTitle Job title
     * @param companyName Company name
     * @param offerDetails Job offer details
     */
    public static void sendJobOfferNotification(int candidateId, String jobTitle, 
                                               String companyName, String offerDetails) {
        try {
            String candidateEmail = getUserEmail(candidateId);
            if (candidateEmail == null) return;
            
            String subject = "Congratulations! Job Offer: " + jobTitle + " at " + companyName;
            String body = buildOfferEmailBody(jobTitle, companyName, offerDetails);
            
            logNotification(candidateId, "job_offer", subject, body, candidateEmail);
            
            System.out.println("Job offer notification would be sent to: " + candidateEmail);
            System.out.println("Subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Error sending job offer notification: " + e.getMessage());
        }
    }
    
    /**
     * Send shortlist notification to candidate
     * @param candidateId Candidate user ID
     * @param jobTitle Job title
     * @param companyName Company name
     */
    public static void sendShortlistNotification(int candidateId, String jobTitle, String companyName) {
        try {
            String candidateEmail = getUserEmail(candidateId);
            if (candidateEmail == null) return;
            
            String subject = "Great News! You've been shortlisted for " + jobTitle;
            String body = buildShortlistEmailBody(jobTitle, companyName);
            
            logNotification(candidateId, "shortlisted", subject, body, candidateEmail);
            
            System.out.println("Shortlist notification would be sent to: " + candidateEmail);
            System.out.println("Subject: " + subject);
            
        } catch (Exception e) {
            System.err.println("Error sending shortlist notification: " + e.getMessage());
        }
    }
    
    /**
     * Get user email from database
     */
    private static String getUserEmail(int userId) {
        try {
            String query = "SELECT email FROM users WHERE user_id = ?";
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return null;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            String email = null;
            
            if (rs.next()) {
                email = rs.getString("email");
            }
            
            rs.close();
            stmt.close();
            return email;
            
        } catch (SQLException e) {
            System.err.println("Error getting user email: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Log notification in database
     */
    private static void logNotification(int userId, String eventType, String subject, 
                                       String body, String email) {
        try {
            String query = "INSERT INTO analytics (user_id, event_type, event_data) " +
                          "VALUES (?, ?, JSON_OBJECT('subject', ?, 'body', ?, 'email', ?, 'sent_date', NOW()))";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setString(2, "notification_" + eventType);
            stmt.setString(3, subject);
            stmt.setString(4, body);
            stmt.setString(5, email);
            
            stmt.executeUpdate();
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error logging notification: " + e.getMessage());
        }
    }
    
    /**
     * Build application status email body
     */
    private static String buildStatusEmailBody(int candidateId, String jobTitle, String status, String companyName) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Candidate,\n\n");
        body.append("We have an update regarding your application for the ").append(jobTitle)
            .append(" position at ").append(companyName).append(".\n\n");
        body.append("Application Status: ").append(status).append("\n\n");
        
        if ("Accepted".equalsIgnoreCase(status)) {
            body.append("Congratulations! Your application has been accepted. ");
            body.append("We look forward to hearing from you soon.\n");
        } else if ("Rejected".equalsIgnoreCase(status)) {
            body.append("Thank you for your interest. Unfortunately, we have decided to ");
            body.append("proceed with other candidates at this time.\n");
        } else if ("Interviewing".equalsIgnoreCase(status)) {
            body.append("Great news! We would like to invite you for an interview. ");
            body.append("Our HR team will contact you shortly with interview details.\n");
        }
        
        body.append("\nBest regards,\nJob Portal Team");
        return body.toString();
    }
    
    /**
     * Build job match email body
     */
    private static String buildJobMatchEmailBody(String jobTitle, float matchScore, String companyName) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Job Seeker,\n\n");
        body.append("We found a job that matches your profile!\n\n");
        body.append("Job Title: ").append(jobTitle).append("\n");
        body.append("Company: ").append(companyName).append("\n");
        body.append("Match Score: ").append((int)matchScore).append("%\n\n");
        body.append("Click the link below to view the job and apply:\n");
        body.append("https://jobportal.com/jobs/view\n\n");
        body.append("Best regards,\nJob Portal Team");
        return body.toString();
    }
    
    /**
     * Build new application email body
     */
    private static String buildNewApplicationEmailBody(String candidateName, String jobTitle, String candidateEmail) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Employer,\n\n");
        body.append("You have received a new application!\n\n");
        body.append("Candidate: ").append(candidateName).append("\n");
        body.append("Email: ").append(candidateEmail).append("\n");
        body.append("Position: ").append(jobTitle).append("\n\n");
        body.append("Please login to your dashboard to review the application.\n\n");
        body.append("Best regards,\nJob Portal Team");
        return body.toString();
    }
    
    /**
     * Build interview notification email body
     */
    private static String buildInterviewEmailBody(String jobTitle, String date, String time, String companyName) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Candidate,\n\n");
        body.append("Great news! You have been selected for an interview.\n\n");
        body.append("Interview Details:\n");
        body.append("Position: ").append(jobTitle).append("\n");
        body.append("Company: ").append(companyName).append("\n");
        body.append("Date: ").append(date).append("\n");
        body.append("Time: ").append(time).append("\n\n");
        body.append("Please confirm your attendance by replying to this email.\n\n");
        body.append("Best regards,\nJob Portal Team");
        return body.toString();
    }
    
    /**
     * Build job offer email body
     */
    private static String buildOfferEmailBody(String jobTitle, String companyName, String offerDetails) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Candidate,\n\n");
        body.append("Congratulations! We are pleased to offer you the position of ").append(jobTitle)
            .append(" at ").append(companyName).append(".\n\n");
        body.append("Offer Details:\n").append(offerDetails).append("\n\n");
        body.append("Please confirm your acceptance within 5 business days.\n\n");
        body.append("Best regards,\nJob Portal Team");
        return body.toString();
    }
    
    /**
     * Build shortlist notification email body
     */
    private static String buildShortlistEmailBody(String jobTitle, String companyName) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Candidate,\n\n");
        body.append("Excellent news! You have been shortlisted for the ").append(jobTitle)
            .append(" position at ").append(companyName).append(".\n\n");
        body.append("Your application is progressing to the next round. ");
        body.append("The employer will contact you soon with further details.\n\n");
        body.append("Best regards,\nJob Portal Team");
        return body.toString();
    }
}
