# Job Portal Application - Execution Script
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  JOB PORTAL APPLICATION" -ForegroundColor Cyan
Write-Host "  Launching Application..." -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

Push-Location $PSScriptRoot

# Define paths
$javafxPath = "lib/javafx-sdk-25/lib"
$mysqlJar = "lib/mysql-connector-j-8.0.33.jar"
$binDir = "bin"
$viewsDir = "bin/views"

Write-Host "[Step 1] Checking compilation status..." -ForegroundColor Yellow
if (-not (Test-Path "$binDir/controllers/Main.class")) {
    Write-Host "❌ Error: Application not compiled!" -ForegroundColor Red
    Write-Host "Please compile with: javac --module-path `"$javafxPath`" --add-modules javafx.controls,javafx.fxml -d bin -sourcepath src src/controllers/*.java" -ForegroundColor Green
    Pop-Location
    exit 1
}
Write-Host "✅ Compilation verified" -ForegroundColor Green

Write-Host ""
Write-Host "[Step 2] Setting up FXML views..." -ForegroundColor Yellow
if (-not (Test-Path $viewsDir)) {
    mkdir -Force $viewsDir | Out-Null
}
Copy-Item -Path "src/views/*.fxml" -Destination $viewsDir -Force | Out-Null
Copy-Item -Path "src/views/styles.css" -Destination $viewsDir -Force -ErrorAction SilentlyContinue | Out-Null
Write-Host "✅ FXML files ready" -ForegroundColor Green

Write-Host ""
Write-Host "[Step 3] Checking dependencies..." -ForegroundColor Yellow
if (-not (Test-Path $javafxPath)) {
    Write-Host "❌ Error: JavaFX SDK not found at $javafxPath" -ForegroundColor Red
    Pop-Location
    exit 1
}
if (-not (Test-Path $mysqlJar)) {
    Write-Host "❌ Error: MySQL connector not found at $mysqlJar" -ForegroundColor Red
    Pop-Location
    exit 1
}
Write-Host "✅ All dependencies available" -ForegroundColor Green

Write-Host ""
Write-Host "[Step 4] Starting application..." -ForegroundColor Yellow
Write-Host "Using JavaFX: $javafxPath" -ForegroundColor Cyan
Write-Host "Using MySQL Driver: $mysqlJar" -ForegroundColor Cyan
Write-Host ""
Write-Host "⏳ Application loading..." -ForegroundColor Cyan
Write-Host ""

# Launch application
try {
    $javaCmd = @(
        "--module-path",
        "`"$javafxPath`"",
        "--add-modules",
        "javafx.controls,javafx.fxml",
        "-cp",
        "`"bin;$mysqlJar`"",
        "controllers.Main"
    )
    
    & java @javaCmd
    
    Write-Host ""
    Write-Host "✅ Application closed successfully" -ForegroundColor Green
} catch {
    Write-Host "❌ Error running application: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "Troubleshooting:" -ForegroundColor Yellow
    Write-Host "1. Ensure MySQL is running" -ForegroundColor Gray
    Write-Host "2. Check database credentials in DatabaseManager.java" -ForegroundColor Gray
    Write-Host "3. Verify MySQL connector JAR exists" -ForegroundColor Gray
} finally {
    Pop-Location
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  Application Closed" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan