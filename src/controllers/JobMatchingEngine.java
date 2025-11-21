package controllers;

import java.sql.*;
import java.util.*;

/**
 * JobMatchingEngine provides intelligent job-candidate matching capabilities.
 * Calculates match scores based on skills, experience, and location preferences.
 */
public class JobMatchingEngine {
    private static final float SKILL_WEIGHT = 0.5f;
    private static final float LOCATION_WEIGHT = 0.2f;
    private static final float EXPERIENCE_WEIGHT = 0.2f;
    private static final float EDUCATION_WEIGHT = 0.1f;

    /**
     * Calculate match score between a candidate and a job (0-100)
     * @param candidateId User ID of candidate
     * @param jobId Job ID to match with
     * @return Match score (0-100)
     */
    public float calculateMatchScore(int candidateId, int jobId) {
        try {
            float skillScore = calculateSkillMatch(candidateId, jobId);
            float locationScore = calculateLocationMatch(candidateId, jobId);
            float experienceScore = calculateExperienceMatch(candidateId, jobId);
            float educationScore = calculateEducationMatch(candidateId);

            float totalScore = (skillScore * SKILL_WEIGHT) +
                              (locationScore * LOCATION_WEIGHT) +
                              (experienceScore * EXPERIENCE_WEIGHT) +
                              (educationScore * EDUCATION_WEIGHT);

            return Math.min(100, Math.max(0, totalScore));

        } catch (Exception e) {
            System.err.println("Error calculating match score: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Calculate skill match percentage (0-100)
     * Compares candidate's skills with job requirements
     */
    private float calculateSkillMatch(int candidateId, int jobId) {
        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return 0;

            // Get candidate skills
            String candidateSkillsQuery = "SELECT skill_name FROM user_skills WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(candidateSkillsQuery);
            stmt.setInt(1, candidateId);
            ResultSet rs = stmt.executeQuery();

            Set<String> candidateSkills = new HashSet<>();
            while (rs.next()) {
                candidateSkills.add(rs.getString("skill_name").toLowerCase());
            }
            rs.close();
            stmt.close();

            if (candidateSkills.isEmpty()) {
                return 0;
            }

            // Get job required skills
            String jobSkillsQuery = "SELECT skill_name FROM job_skills WHERE job_id = ?";
            stmt = conn.prepareStatement(jobSkillsQuery);
            stmt.setInt(1, jobId);
            rs = stmt.executeQuery();

            Set<String> jobSkills = new HashSet<>();
            while (rs.next()) {
                jobSkills.add(rs.getString("skill_name").toLowerCase());
            }
            rs.close();
            stmt.close();

            if (jobSkills.isEmpty()) {
                return 50; // Partial match if no specific skills required
            }

            // Calculate percentage of required skills the candidate has
            int matchedSkills = 0;
            for (String skill : jobSkills) {
                if (candidateSkills.contains(skill)) {
                    matchedSkills++;
                }
            }

            return (matchedSkills * 100f) / jobSkills.size();

        } catch (SQLException e) {
            System.err.println("Error calculating skill match: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Calculate location match percentage (0-100)
     */
    private float calculateLocationMatch(int candidateId, int jobId) {
        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return 0;

            // Get candidate location
            String candidateLocationQuery = "SELECT location FROM users WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(candidateLocationQuery);
            stmt.setInt(1, candidateId);
            ResultSet rs = stmt.executeQuery();

            String candidateLocation = null;
            if (rs.next()) {
                candidateLocation = rs.getString("location");
            }
            rs.close();
            stmt.close();

            // Get job location
            String jobLocationQuery = "SELECT location FROM jobs WHERE job_id = ?";
            stmt = conn.prepareStatement(jobLocationQuery);
            stmt.setInt(1, jobId);
            rs = stmt.executeQuery();

            String jobLocation = null;
            if (rs.next()) {
                jobLocation = rs.getString("location");
            }
            rs.close();
            stmt.close();

            if (candidateLocation == null || jobLocation == null) {
                return 50; // Partial match if location missing
            }

            // Exact match
            if (candidateLocation.equalsIgnoreCase(jobLocation)) {
                return 100;
            }

            // Same state/region
            String[] candidateParts = candidateLocation.split(",");
            String[] jobParts = jobLocation.split(",");

            if (candidateParts.length > 0 && jobParts.length > 0) {
                String candidateState = candidateParts[candidateParts.length - 1].trim();
                String jobState = jobParts[jobParts.length - 1].trim();

                if (candidateState.equalsIgnoreCase(jobState)) {
                    return 60; // Same state, partial match
                }
            }

            return 20; // Different locations, low match

        } catch (SQLException e) {
            System.err.println("Error calculating location match: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Calculate experience match based on work experience years
     */
    private float calculateExperienceMatch(int candidateId, int jobId) {
        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return 0;

            // Get job title for keyword matching
            String jobTitleQuery = "SELECT title FROM jobs WHERE job_id = ?";
            PreparedStatement stmt = conn.prepareStatement(jobTitleQuery);
            stmt.setInt(1, jobId);
            ResultSet rs = stmt.executeQuery();

            String jobTitle = null;
            if (rs.next()) {
                jobTitle = rs.getString("title").toLowerCase();
            }
            rs.close();
            stmt.close();

            if (jobTitle == null) {
                return 50;
            }

            // Count matching work experience
            String experienceQuery = "SELECT COUNT(*) FROM work_experience WHERE user_id = ? AND job_title LIKE ?";
            stmt = conn.prepareStatement(experienceQuery);
            stmt.setInt(1, candidateId);
            stmt.setString(2, "%" + jobTitle.split(" ")[0] + "%");
            rs = stmt.executeQuery();

            int matches = 0;
            if (rs.next()) {
                matches = rs.getInt(1);
            }
            rs.close();
            stmt.close();

            // Get total work experience
            String totalExpQuery = "SELECT COUNT(*) FROM work_experience WHERE user_id = ?";
            stmt = conn.prepareStatement(totalExpQuery);
            stmt.setInt(1, candidateId);
            rs = stmt.executeQuery();

            int totalExp = 0;
            if (rs.next()) {
                totalExp = rs.getInt(1);
            }
            rs.close();
            stmt.close();

            if (totalExp == 0) {
                return 30; // No experience, low match
            }

            return Math.min(100, (matches * 100f) / totalExp);

        } catch (SQLException e) {
            System.err.println("Error calculating experience match: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Calculate education match
     */
    private float calculateEducationMatch(int candidateId) {
        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return 0;

            String query = "SELECT COUNT(*) FROM education WHERE user_id = ? AND degree IN ('Bachelor', 'Master', 'Ph.D.')";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, candidateId);
            ResultSet rs = stmt.executeQuery();

            int degreeCount = 0;
            if (rs.next()) {
                degreeCount = rs.getInt(1);
            }
            rs.close();
            stmt.close();

            // Scale education score: 0 degrees = 20, 1+ degrees = 100
            return degreeCount > 0 ? 100 : 20;

        } catch (SQLException e) {
            System.err.println("Error calculating education match: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Get top recommended jobs for a candidate
     * @param candidateId Candidate user ID
     * @param limit Number of jobs to return
     * @return List of JobMatch objects sorted by score
     */
    public List<JobMatch> getRecommendedJobs(int candidateId, int limit) {
        List<JobMatch> recommendedJobs = new ArrayList<>();

        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return recommendedJobs;

            // Get all active jobs
            String query = "SELECT job_id, title, company_id FROM jobs WHERE status = 'Active'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            List<Integer> jobIds = new ArrayList<>();
            while (rs.next()) {
                jobIds.add(rs.getInt("job_id"));
            }
            rs.close();
            stmt.close();

            // Calculate match scores for each job
            for (Integer jobId : jobIds) {
                float score = calculateMatchScore(candidateId, jobId);
                if (score > 30) { // Only include jobs with decent match
                    recommendedJobs.add(new JobMatch(jobId, score));
                }
            }

            // Sort by score descending
            recommendedJobs.sort((a, b) -> Float.compare(b.score, a.score));

            // Return top N
            return recommendedJobs.subList(0, Math.min(limit, recommendedJobs.size()));

        } catch (SQLException e) {
            System.err.println("Error getting recommended jobs: " + e.getMessage());
        }

        return recommendedJobs;
    }

    /**
     * Get top matched candidates for a job
     * @param jobId Job ID
     * @param limit Number of candidates to return
     * @return List of CandidateMatch objects sorted by score
     */
    public List<CandidateMatch> getMatchedCandidates(int jobId, int limit) {
        List<CandidateMatch> matchedCandidates = new ArrayList<>();

        try {
            Connection conn = DatabaseManager.getConnection();
            if (conn == null) return matchedCandidates;

            // Get all active job seekers
            String query = "SELECT user_id FROM users WHERE user_type = 'job_seeker'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            List<Integer> candidateIds = new ArrayList<>();
            while (rs.next()) {
                candidateIds.add(rs.getInt("user_id"));
            }
            rs.close();
            stmt.close();

            // Calculate match scores
            for (Integer candidateId : candidateIds) {
                float score = calculateMatchScore(candidateId, jobId);
                if (score > 30) { // Only include candidates with decent match
                    matchedCandidates.add(new CandidateMatch(candidateId, score));
                }
            }

            // Sort by score descending
            matchedCandidates.sort((a, b) -> Float.compare(b.score, a.score));

            // Return top N
            return matchedCandidates.subList(0, Math.min(limit, matchedCandidates.size()));

        } catch (SQLException e) {
            System.err.println("Error getting matched candidates: " + e.getMessage());
        }

        return matchedCandidates;
    }

    /**
     * Inner class representing a job match result
     */
    public static class JobMatch {
        public int jobId;
        public float score;

        public JobMatch(int jobId, float score) {
            this.jobId = jobId;
            this.score = score;
        }
    }

    /**
     * Inner class representing a candidate match result
     */
    public static class CandidateMatch {
        public int candidateId;
        public float score;

        public CandidateMatch(int candidateId, float score) {
            this.candidateId = candidateId;
            this.score = score;
        }
    }
}
