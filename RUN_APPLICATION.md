# 🚀 JOB PORTAL APPLICATION - RUN GUIDE

## ✅ COMPILATION COMPLETE
All Java files have been successfully compiled to the `bin/` directory.

---

## 📋 SETUP STEPS

### Step 1: Set Up MySQL Database

#### 1a. Create Database
```bash
mysql -u root -p
```
Then in MySQL prompt:
```sql
CREATE DATABASE job_portal_db;
USE job_portal_db;
```

#### 1b. Load Schema
```bash
mysql -u root -p job_portal_db < database/job_portal_schema.sql
```

#### 1c. Load Sample Data
```bash
mysql -u root -p job_portal_db < database/sample_data_expanded.sql
```

---

### Step 2: Configure Database Credentials

Edit `src/controllers/DatabaseManager.java` and update:
- **URL**: `jdbc:mysql://localhost:3306/job_portal_db` (or your database name)
- **USER**: `root` (or your MySQL username)
- **PASSWORD**: Your MySQL password

**Current Settings:**
```java
private static final String URL = "jdbc:mysql://localhost:3306/job_portal";
private static final String USER = "root";
private static final String PASSWORD = "your_password";
```

---

### Step 3: Copy FXML Files

The FXML files must be in the correct classpath:

```powershell
# Create views directory in bin
mkdir -Force bin/views

# Copy FXML files
Copy-Item src/views/*.fxml bin/views/
Copy-Item src/views/styles.css bin/views/
```

---

### Step 4: Run the Application (PowerShell)

```powershell
cd "c:\Users\dsouz\Desktop\java mini project\JobPortalApp"

java `
  --module-path "lib/javafx-sdk-25/lib" `
  --add-modules javafx.controls,javafx.fxml `
  -cp "bin;lib/mysql-connector-j-8.0.33.jar" `
  controllers.Main
```

---

### Or Run via Script

Execute the PowerShell script:
```powershell
.\run.ps1
```

---

## 📚 Test Credentials

**Job Seekers:**
- Username: `john_doe` | Password: `password123`
- Username: `jane_smith` | Password: `password123`
- Username: `alice_johnson` | Password: `password123`

**Employers:**
- Username: `employer_tech` | Password: `password123`
- Username: `employer_finance` | Password: `password123`

**Admin:**
- Username: `admin` | Password: `admin123`

---

## ✨ FEATURES TO TEST

### 1. ✅ Requirement 1: Post Jobs (Employer Only)
1. Login as `employer_tech`
2. Click "Post Job" button
3. Fill job details: Title, Category, Location, etc.
4. Submit

### 2. ✅ Requirement 2: Create Profile (Job Seeker Only)
1. Login as `john_doe`
2. Go to "Profile"
3. Add Work Experience
4. Add Education
5. Add Skills

### 3. ✅ Requirement 3: Apply for Jobs
1. Login as `john_doe`
2. Go to "Job Search"
3. Browse or search for jobs
4. Click "Apply"
5. Submit cover letter

### 4. ✅ Requirement 4: Track Application Status
1. Login as `john_doe`
2. Go to "Application Tracker"
3. View application status (Pending, Reviewed, Shortlisted, etc.)

### 5. ✅ Requirement 5: Search by Category
1. Go to "Job Search"
2. Select category from dropdown
3. View filtered results

### 6. ✅ Requirement 6: Search by Location
1. Go to "Job Search"
2. Select location from dropdown
3. View filtered results

### 7. ✅ Requirement 7: Generate Shortlists
1. Login as `employer_tech`
2. Go to "Employer Dashboard" → "Shortlists" tab
3. Create new shortlist
4. Add candidates (from job applicants)
5. Rank candidates by skills

---

## 🛠️ TROUBLESHOOTING

### Error: "Cannot find resource: /views/login.fxml"
**Solution**: Ensure FXML files are copied to `bin/views/`

### Error: "Database connection error"
**Solution**: 
- Verify MySQL is running
- Check database name in DatabaseManager.java
- Verify credentials (username/password)

### Error: "JDBC Driver not found"
**Solution**: Ensure `mysql-connector-j-8.0.33.jar` is in `lib/` directory

### Error: "Module javafx.controls not found"
**Solution**: Ensure JavaFX SDK path is correct: `lib/javafx-sdk-25/lib`

---

## 📊 PROJECT STATISTICS

- **Total Java Controllers**: 23
- **Total FXML Files**: 12
- **Database Tables**: 14
- **Sample Records**: 100+
- **Lines of Code**: 3,000+

---

## 🎯 QUICK START COMMAND

For **immediate testing** (if MySQL is already set up with credentials `root`/`password123`):

```powershell
$javafxPath = "lib/javafx-sdk-25/lib"
$mysqlJar = "lib/mysql-connector-j-8.0.33.jar"

mkdir -Force bin/views
Copy-Item src/views/*.fxml bin/views/
Copy-Item src/views/styles.css bin/views/

java --module-path $javafxPath --add-modules javafx.controls,javafx.fxml -cp "bin;$mysqlJar" controllers.Main
```

---

## ✅ VERIFICATION CHECKLIST

- [ ] MySQL database created: `job_portal_db`
- [ ] Schema loaded: `job_portal_schema.sql`
- [ ] Sample data loaded: `sample_data_expanded.sql`
- [ ] DatabaseManager.java credentials updated
- [ ] FXML files copied to `bin/views/`
- [ ] MySQL connector JAR in `lib/` directory
- [ ] Application starts with login screen
- [ ] Can login as job seeker or employer
- [ ] All 7 requirements functional

---

**Status**: ✅ **APPLICATION READY FOR EXECUTION**

Compilation: ✅ Complete (23 controllers, 12 FXML files)
Database Schema: ✅ Ready (14 tables, indexes, constraints)
Sample Data: ✅ Prepared (100+ records)
Module Configuration: ✅ Correct (JavaFX 25 SDK)

Next Step: Set up MySQL and run the application!
