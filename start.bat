@echo off
title Q&A Quiz Application

echo ================================
echo    Q&A Quiz Application
echo ================================
echo.

:: Check if .env file exists
if not exist .env (
    echo ERROR: .env file not found!
    echo.
    echo Please create a .env file with your Gemini API key:
    echo   API_KEY=your_gemini_api_key_here
    echo.
    echo Get your API key from: https://makersuite.google.com/app/apikey
    echo.
    pause
    exit /b 1
)

echo .env file found. Starting applications...
echo.

:: Start backend in a new window
echo Starting backend server...
start "Backend Server" cmd /k "cd backend && mvnw.cmd spring-boot:run"

:: Wait a moment for backend to start
echo Waiting for backend to initialize...
timeout /t 10 /nobreak > nul

:: Start frontend in a new window
echo Starting frontend server...
start "Frontend Server" cmd /k "cd frontend && npm start"

echo.
echo ✅ Both servers are starting!
echo.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo.
echo Press any key to close this window...
pause > nul