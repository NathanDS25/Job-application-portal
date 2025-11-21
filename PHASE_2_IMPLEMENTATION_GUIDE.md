# Phase 2 Implementation Guide

## Quick Reference

### Authentication Flow

```
User Opens App
    ↓
LoginController displays login.fxml
    ↓
User enters username & password
    ↓
AuthenticationManager.authenticateUser()
    ├── Hash password with SHA-256
    ├── Query database for user
    └── Return User object if match
    ↓
LoginController.navigateToUserDashboard()
    ├── Check user_type
    ├── If "employer" → Load employer_dashboard.fxml
    └── If "job_seeker" → Load dashboard.fxml (existing)
    ↓
User logged in and routed to appropriate dashboard
```

### Registration Flow

```
User clicks "Register" on login screen
    ↓
RegistrationController opens in new Stage
    ↓
User fills form:
    - Username (3-50 chars)
    - Email (valid format)
    - First Name, Last Name
    - User Type (dropdown)
    - Password (min 6 chars)
    - Confirm Password
    ↓
Form validation
    ├── Check for empty fields
    ├── Validate email format
    ├── Match passwords
    └── Check username/email uniqueness
    ↓
AuthenticationManager.registerUser()
    ├── Hash password
    ├── Insert into users table
    └── Return success/failure
    ↓
Show success message
Auto-close after 2 seconds
Return to login screen
```

### Job Matching Algorithm

```
calculateMatchScore(candidateId, jobId) → 0-100

Components:
├── Skill Match (50% weight) 
│   └── Matched skills / Total required skills * 100
├── Location Match (20% weight)
│   ├── Exact match = 100
│   ├── Same state = 60
│   ├── Different = 20
│   └── Missing = 50
├── Experience Match (20% weight)
│   └── Relevant job titles / Total experience * 100
└── Education Match (10% weight)
    ├── Has degree = 100
    └── No degree = 20

Example: 
  Skill Match: 75% → 75 × 0.5 = 37.5
  Location: 100% → 100 × 0.2 = 20
  Experience: 60% → 60 × 0.2 = 12
  Education: 100% → 100 × 0.1 = 10
  ─────────────────────────────────
  Total Score = 79.5/100 ✓
```

## Database Integration Points

### Authentication
```sql
-- Login
SELECT user_id, username, email, first_name, last_name, user_type, 
       profile_complete, location 
FROM users 
WHERE username = ? AND password_hash = ?

-- Register
INSERT INTO users (username, email, password_hash, first_name, 
                   last_name, user_type, profile_complete) 
VALUES (?, ?, ?, ?, ?, ?, ?)

-- Check existence
SELECT COUNT(*) FROM users WHERE username = ? OR email = ?
```

### Employer Dashboard
```sql
-- My Jobs
SELECT j.job_id, j.title, j.status, j.posted_date, 
       COUNT(a.application_id) as application_count 
FROM jobs j 
LEFT JOIN applications a ON j.job_id = a.job_id 
WHERE j.company_id = ? 
GROUP BY j.job_id

-- Applicants
SELECT a.application_id, u.first_name, u.last_name, j.title, 
       a.status, a.submitted_date 
FROM applications a 
JOIN users u ON a.user_id = u.user_id 
JOIN jobs j ON a.job_id = j.job_id 
WHERE j.company_id = ?
```

### Job Matching
```sql
-- Candidate Skills
SELECT skill_name FROM user_skills WHERE user_id = ?

-- Job Requirements
SELECT skill_name FROM job_skills WHERE job_id = ?

-- Work Experience
SELECT * FROM work_experience WHERE user_id = ? AND is_current = ?

-- Education
SELECT * FROM education WHERE user_id = ? AND degree IN (...)

-- All Active Jobs
SELECT job_id, title FROM jobs WHERE status = 'Active'

-- All Job Seekers
SELECT user_id FROM users WHERE user_type = 'job_seeker'
```

## Class Dependencies

```
Main.java
├── LoginController
│   ├── AuthenticationManager
│   │   └── DatabaseManager (static)
│   ├── DashboardController (existing)
│   └── EmployerDashboardController
│       └── JobMatchingEngine (used later)
├── RegistrationController
│   ├── AuthenticationManager
│   └── DatabaseManager
└── JobMatchingEngine
    └── DatabaseManager

Tables Used:
├── users (authentication, profiles)
├── jobs (matching, employer view)
├── job_skills (matching requirements)
├── applications (employer view)
├── work_experience (experience matching)
├── education (education scoring)
├── shortlists (employer shortlists)
└── shortlist_items (shortlist members)
```

## Testing Checklist

### Authentication
- [ ] Register new job_seeker user
- [ ] Register new employer user
- [ ] Login with valid credentials → routes to correct dashboard
- [ ] Login with invalid credentials → shows error
- [ ] Password validation (min 6 chars, confirmation match)
- [ ] Email format validation
- [ ] Duplicate username/email prevention
- [ ] Change password functionality (if implemented)

### Employer Dashboard
- [ ] Displays employer's job postings
- [ ] Shows count of applicants per job
- [ ] Lists all applicants with job titles and status
- [ ] Can update application status (via buttons)
- [ ] Can add candidates to shortlist
- [ ] Shortlist appears in shortlists tab
- [ ] Export shortlist functionality (if implemented)

### Job Matching
- [ ] Skill matching calculation is reasonable
- [ ] Location matching works correctly
- [ ] Experience matching identifies relevant jobs
- [ ] Top 5 recommended jobs for candidates returned
- [ ] Top 5 matched candidates for jobs returned
- [ ] Match scores between 0-100

## Compilation Notes

**JavaFX Compilation Issues**:
If you see "FXML cannot be resolved" errors:
1. Ensure JavaFX SDK is in classpath
2. Add to compile command: `-cp "path/to/javafx-sdk-25/lib/*"`
3. Verify module-info.java has: `requires transitive javafx.fxml;`

**Sample Connection Issues**:
If database connection fails:
1. Verify MySQL is running
2. Check DatabaseManager credentials in the class
3. Confirm job_portal database exists with schema
4. Run sample_data.sql to populate tables

## Performance Optimizations

1. **Database Indexes**: Already created on:
   - users(email), users(user_type)
   - jobs(company_id), jobs(location)
   - applications(job_id), applications(user_id)

2. **Caching Opportunities**:
   - Cache user skills after login
   - Cache job requirements during matching
   - Cache employer's jobs list

3. **Query Optimization**:
   - Use prepared statements (already done)
   - Add connection pooling if needed
   - Consider pagination for large result sets

## Future Enhancements

1. **OAuth Integration**: Google/GitHub login
2. **Two-Factor Authentication**: Email/SMS verification
3. **Real-time Notifications**: WebSocket updates
4. **Advanced Filtering**: Multiple skill requirements
5. **Salary Negotiation**: Track offers and negotiations
6. **AI Recommendations**: ML-based candidate suggestions

---

**Last Updated**: Phase 2 Complete
**Status**: Ready for Phase 3 implementation
