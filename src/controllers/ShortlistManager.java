package controllers;

import java.sql.*;
import java.util.*;

/**
 * ShortlistManager handles all shortlist operations for employers.
 * Provides CRUD operations for shortlists and shortlist items.
 */
public class ShortlistManager {
    
    /**
     * Create a new shortlist
     * @param employerId Employer user ID
     * @param jobId Job ID for the shortlist
     * @param listName Name of the shortlist
     * @param description Description
     * @return shortlist_id if successful, -1 if failed
     */
    public static int createShortlist(int employerId, int jobId, String listName, String description) {
        try {
            String query = "INSERT INTO shortlists (employer_id, job_id, list_name, description) VALUES (?, ?, ?, ?)";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return -1;
            
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, employerId);
            stmt.setInt(2, jobId);
            stmt.setString(3, listName);
            stmt.setString(4, description);
            
            int rowsInserted = stmt.executeUpdate();
            
            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int shortlistId = generatedKeys.getInt(1);
                    System.out.println("Shortlist created: " + listName + " (ID: " + shortlistId + ")");
                    return shortlistId;
                }
            }
            stmt.close();
            return -1;
            
        } catch (SQLException e) {
            System.err.println("Error creating shortlist: " + e.getMessage());
            return -1;
        }
    }
    
    /**
     * Add a candidate to a shortlist
     * @param shortlistId Shortlist ID
     * @param candidateId Candidate user ID
     * @param applicationId Application ID (optional)
     * @param ranking Ranking/priority
     * @param notes Notes about candidate
     * @return true if successful
     */
    public static boolean addCandidateToShortlist(int shortlistId, int candidateId, 
                                                   int applicationId, int ranking, String notes) {
        try {
            String query = "INSERT INTO shortlist_items (shortlist_id, candidate_id, application_id, ranking, notes, status) " +
                          "VALUES (?, ?, ?, ?, ?, 'active')";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, shortlistId);
            stmt.setInt(2, candidateId);
            stmt.setInt(3, applicationId > 0 ? applicationId : 0);
            stmt.setInt(4, ranking);
            stmt.setString(5, notes);
            
            int rowsInserted = stmt.executeUpdate();
            stmt.close();
            
            if (rowsInserted > 0) {
                System.out.println("Candidate " + candidateId + " added to shortlist");
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error adding candidate to shortlist: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Remove a candidate from a shortlist
     * @param shortlistItemId Shortlist item ID
     * @return true if successful
     */
    public static boolean removeCandidateFromShortlist(int shortlistItemId) {
        try {
            String query = "DELETE FROM shortlist_items WHERE shortlist_item_id = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, shortlistItemId);
            
            int rowsDeleted = stmt.executeUpdate();
            stmt.close();
            
            return rowsDeleted > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing candidate from shortlist: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update candidate ranking in shortlist
     * @param shortlistItemId Shortlist item ID
     * @param newRanking New ranking
     * @return true if successful
     */
    public static boolean updateCandidateRanking(int shortlistItemId, int newRanking) {
        try {
            String query = "UPDATE shortlist_items SET ranking = ? WHERE shortlist_item_id = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, newRanking);
            stmt.setInt(2, shortlistItemId);
            
            int rowsUpdated = stmt.executeUpdate();
            stmt.close();
            
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating ranking: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update candidate status in shortlist
     * @param shortlistItemId Shortlist item ID
     * @param newStatus New status (active, rejected, offered)
     * @return true if successful
     */
    public static boolean updateCandidateStatus(int shortlistItemId, String newStatus) {
        try {
            String query = "UPDATE shortlist_items SET status = ? WHERE shortlist_item_id = ?";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, newStatus);
            stmt.setInt(2, shortlistItemId);
            
            int rowsUpdated = stmt.executeUpdate();
            stmt.close();
            
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating candidate status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all shortlists for an employer
     * @param employerId Employer user ID
     * @return List of shortlist information
     */
    public static List<ShortlistInfo> getEmployerShortlists(int employerId) {
        List<ShortlistInfo> shortlists = new ArrayList<>();
        
        try {
            String query = "SELECT shortlist_id, job_id, list_name, description, created_date FROM shortlists WHERE employer_id = ? ORDER BY created_date DESC";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return shortlists;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, employerId);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ShortlistInfo info = new ShortlistInfo();
                info.shortlistId = rs.getInt("shortlist_id");
                info.jobId = rs.getInt("job_id");
                info.listName = rs.getString("list_name");
                info.description = rs.getString("description");
                info.createdDate = rs.getTimestamp("created_date").toString();
                
                shortlists.add(info);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error retrieving shortlists: " + e.getMessage());
        }
        
        return shortlists;
    }
    
    /**
     * Get candidates in a shortlist
     * @param shortlistId Shortlist ID
     * @return List of candidates with ranking and notes
     */
    public static List<CandidateInfo> getShortlistCandidates(int shortlistId) {
        List<CandidateInfo> candidates = new ArrayList<>();
        
        try {
            String query = "SELECT si.shortlist_item_id, si.candidate_id, u.first_name, u.last_name, u.headline, " +
                          "si.ranking, si.notes, si.status FROM shortlist_items si " +
                          "JOIN users u ON si.candidate_id = u.user_id " +
                          "WHERE si.shortlist_id = ? ORDER BY si.ranking";
            
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return candidates;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, shortlistId);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                CandidateInfo info = new CandidateInfo();
                info.shortlistItemId = rs.getInt("shortlist_item_id");
                info.candidateId = rs.getInt("candidate_id");
                info.firstName = rs.getString("first_name");
                info.lastName = rs.getString("last_name");
                info.headline = rs.getString("headline");
                info.ranking = rs.getInt("ranking");
                info.notes = rs.getString("notes");
                info.status = rs.getString("status");
                
                candidates.add(info);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error retrieving shortlist candidates: " + e.getMessage());
        }
        
        return candidates;
    }
    
    /**
     * Export shortlist to CSV format
     * @param shortlistId Shortlist ID
     * @return CSV string
     */
    public static String exportShortlistToCSV(int shortlistId) {
        StringBuilder csv = new StringBuilder();
        csv.append("Rank,Candidate Name,Headline,Status,Notes\n");
        
        List<CandidateInfo> candidates = getShortlistCandidates(shortlistId);
        
        for (CandidateInfo candidate : candidates) {
            csv.append(candidate.ranking).append(",");
            csv.append(candidate.firstName).append(" ").append(candidate.lastName).append(",");
            csv.append(candidate.headline != null ? candidate.headline : "").append(",");
            csv.append(candidate.status).append(",");
            csv.append(candidate.notes != null ? candidate.notes : "").append("\n");
        }
        
        return csv.toString();
    }
    
    /**
     * Delete a shortlist
     * @param shortlistId Shortlist ID
     * @return true if successful
     */
    public static boolean deleteShortlist(int shortlistId) {
        try {
            // First delete all items
            String deleteItemsQuery = "DELETE FROM shortlist_items WHERE shortlist_id = ?";
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return false;
            
            PreparedStatement stmt = conn.prepareStatement(deleteItemsQuery);
            stmt.setInt(1, shortlistId);
            stmt.executeUpdate();
            stmt.close();
            
            // Then delete shortlist
            String deleteShortlistQuery = "DELETE FROM shortlists WHERE shortlist_id = ?";
            stmt = conn.prepareStatement(deleteShortlistQuery);
            stmt.setInt(1, shortlistId);
            int rowsDeleted = stmt.executeUpdate();
            stmt.close();
            
            return rowsDeleted > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting shortlist: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Inner class for shortlist information
     */
    public static class ShortlistInfo {
        public int shortlistId;
        public int jobId;
        public String listName;
        public String description;
        public String createdDate;
    }
    
    /**
     * Inner class for candidate information in shortlist
     */
    public static class CandidateInfo {
        public int shortlistItemId;
        public int candidateId;
        public String firstName;
        public String lastName;
        public String headline;
        public int ranking;
        public String notes;
        public String status;
    }
}
