@echo off
REM DocForge Build Script for Windows

echo === DocForge Build Script ===
echo.

REM Check if Maven is installed
mvn -version >nul 2>&1
if errorlevel 1 (
    echo Error: Maven is not installed. Please install Maven 3.9.6+
    exit /b 1
)

echo Building DocForge AI Assistant...
call mvn clean package -DskipTests

echo.
echo Build complete!
echo.
echo Next steps:
echo 1. Start PostgreSQL database
echo 2. Set OPENAI_API_KEY environment variable
echo 3. Run: java -jar target\docforge-ai-assistant-0.0.1-SNAPSHOT.jar
echo.
echo Access at http://localhost:8080
