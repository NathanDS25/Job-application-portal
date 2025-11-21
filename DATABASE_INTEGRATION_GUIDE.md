# Database Integration Summary - Job Portal Application

## What Has Been Created

### 1. **Database Schema** (`database/job_portal_schema.sql`)
   - 10 Tables with proper relationships
   - Indexes for optimization
   - Constraints and foreign keys
   - AUTO_INCREMENT primary keys

### 2. **Sample Data** (`database/sample_data.sql`)
   - 5 sample companies
   - 5 sample users
   - 8 job listings
   - 23 job skills entries
   - 8 courses
   - 15 user skills
   - 10 course enrollments
   - 7 applications
   - 7 saved jobs
   - 7 analytics events

### 3. **Database Manager Class** (`src/controllers/DatabaseManager.java`)
   - Connection management
   - Query execution methods
   - Prepared statement support
   - Error handling

### 4. **Updated Module Configuration**
   - Added `requires java.sql;` to module-info.java

### 5. **Documentation**
   - DATABASE_SETUP.md - Complete setup guide
   - Connection instructions
   - Troubleshooting tips

## Quick Start Instructions

### Step 1: Install MySQL
- Download from: https://dev.mysql.com/downloads/mysql/
- Install and start the MySQL service

### Step 2: Create Database
```bash
mysql -u root -p
```
Then in MySQL:
```sql
CREATE DATABASE job_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE job_portal;
SOURCE database/job_portal_schema.sql;
SOURCE database/sample_data.sql;
```

### Step 3: Download MySQL JDBC Driver
- Download from: https://dev.mysql.com/downloads/connector/j/
- Save the JAR file

### Step 4: Update Configuration
Edit `src/controllers/DatabaseManager.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/job_portal";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

### Step 5: Update Build Script
Add MySQL JDBC JAR to classpath in `run.ps1`

### Step 6: Update Run Script
Modify run.ps1 to include MySQL driver in classpath:
```powershell
$mysqlJarPath = "C:\path\to\mysql-connector-java-8.0.33.jar"
```

## Database Tables Overview

| Table Name | Purpose | Key Fields |
|------------|---------|-----------|
| users | User accounts and profiles | user_id, username, email |
| companies | Company information | company_id, company_name |
| jobs | Job listings | job_id, title, company_id |
| job_skills | Skills required for jobs | job_skill_id, job_id, skill_name |
| applications | User job applications | application_id, user_id, job_id |
| courses | Skill development courses | course_id, title |
| user_courses | Course enrollments | enrollment_id, user_id, course_id |
| user_skills | User skills | user_skill_id, user_id, skill_name |
| saved_jobs | Bookmarked jobs | saved_job_id, user_id, job_id |
| analytics | User activity tracking | analytics_id, user_id, event_type |

## How to Use DatabaseManager in Controllers

### Example 1: Load Jobs
```java
import controllers.DatabaseManager;
import java.sql.*;

String query = "SELECT * FROM jobs WHERE status = 'Active'";
ResultSet rs = DatabaseManager.executeQuery(query);

while (rs.next()) {
    String title = rs.getString("title");
    String company = rs.getString("company_id");
    // Process results
}
```

### Example 2: Insert Application
```java
String query = "INSERT INTO applications (user_id, job_id, cover_letter, status, submitted_date) VALUES (?, ?, ?, 'Submitted', NOW())";
PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
pstmt.setInt(1, userId);
pstmt.setInt(2, jobId);
pstmt.setString(3, coverLetter);
int result = pstmt.executeUpdate();
```

### Example 3: Search Jobs
```java
String query = "SELECT * FROM jobs WHERE title LIKE '%" + searchTerm + "%' AND status = 'Active'";
ResultSet rs = DatabaseManager.executeQuery(query);
```

## Next Steps for Controller Integration

1. **JobSearchController**
   - Replace hardcoded job data with database queries
   - Load jobs from `jobs` table
   - Filter by category, location, salary

2. **JobDetailsController**
   - Load job details and required skills from database
   - Save applications to `applications` table
   - Track application status

3. **ApplicationTrackerController**
   - Load user's applications from `applications` table
   - Display application status and timeline

4. **DashboardController**
   - Load analytics from `analytics` table
   - Display application statistics

5. **ResumeBuilderController**
   - Load user's saved resume path from `users` table
   - Update user profile and skills in `user_skills` table

6. **CoursesController**
   - Load courses from `courses` table
   - Track user enrollments in `user_courses` table

## Important Notes

⚠️ **Security Considerations:**
- Passwords should be hashed before storing in database
- Never commit actual database credentials to version control
- Use environment variables for sensitive configuration
- Implement prepared statements to prevent SQL injection
- Add proper authentication and authorization checks

## Troubleshooting Common Issues

### Issue: "No suitable driver found"
**Solution:** Ensure MySQL JDBC driver is in classpath

### Issue: "Access denied for user"
**Solution:** Verify MySQL credentials in DatabaseManager.java

### Issue: "Unknown database"
**Solution:** Create database first with provided SQL schema

### Issue: Module visibility errors
**Solution:** Ensure java.sql is added to module-info.java

## Files Structure
```
JobPortalApp/
├── database/
│   ├── job_portal_schema.sql
│   └── sample_data.sql
├── src/
│   ├── controllers/
│   │   ├── DatabaseManager.java (NEW)
│   │   └── [other controllers]
│   └── module-info.java (UPDATED)
├── DATABASE_SETUP.md (NEW)
└── run.ps1 (TO BE UPDATED)
```

Good luck with your database integration! 🚀
