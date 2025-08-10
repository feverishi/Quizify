@echo off
echo Q&A Quiz Application Setup
echo ===========================
echo.

echo Setting up environment...
if not exist .env (
    echo Creating .env file template...
    echo # Your Gemini API Key from https://makersuite.google.com/app/apikey > .env
    echo API_KEY=your_gemini_api_key_here >> .env
    echo.
    echo ⚠️  IMPORTANT: Edit .env file and add your real Gemini API key!
    echo.
) else (
    echo .env file already exists
)

echo Installing dependencies...
echo.

echo [1/2] Setting up Backend...
cd backend
call mvnw.cmd clean compile
if %errorlevel% neq 0 (
    echo ❌ Backend setup failed!
    pause
    exit /b 1
)
cd..

echo [2/2] Setting up Frontend...
cd frontend
call npm install
if %errorlevel% neq 0 (
    echo ❌ Frontend setup failed!
    pause
    exit /b 1
)
cd..

echo.
echo ✅ Setup complete!
echo.
if not exist .env (
    echo NEXT STEPS:
    echo 1. Edit .env file and add your Gemini API key
    echo 2. Get your API key from: https://makersuite.google.com/app/apikey
    echo 3. Run: start.bat
) else (
    echo To start the application, run: start.bat
)
echo.

pause
