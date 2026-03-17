@echo off
REM DocForge Run Script for Windows

echo === DocForge Run Script ===
echo.

if "%OPENAI_API_KEY%"=="" (
    echo Warning: OPENAI_API_KEY is not set
    echo Set it with: set OPENAI_API_KEY=sk-proj-...
)

if "%SPRING_DATASOURCE_URL%"=="" (
    set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/docforge
    echo Using default PostgreSQL URL: %SPRING_DATASOURCE_URL%
)

if not exist "target\docforge-ai-assistant-0.0.1-SNAPSHOT.jar" (
    echo Error: JAR file not found. Run scripts\build.bat first
    exit /b 1
)

echo Starting DocForge AI Assistant...
echo.

java -jar target\docforge-ai-assistant-0.0.1-SNAPSHOT.jar

echo.
echo Application stopped
