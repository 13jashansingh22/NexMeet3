@echo off
REM NexMeet Backend Quick Start Script
REM Run this script to start the backend server

echo.
echo ==========================================
echo    NexMeet Backend - Quick Start
echo ==========================================
echo.

REM Check if Node.js is installed
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Node.js is not installed!
    echo Please download from: https://nodejs.org/
    pause
    exit /b 1
)

echo ✅ Node.js found:
node --version

echo.
echo Installing dependencies...
call npm install

echo.
echo ==========================================
echo Checking for .env file...
echo ==========================================

if not exist ".env" (
    echo ⚠️  .env file not found!
    echo.
    echo Creating .env from template...
    copy .env.example .env
    echo.
    echo ⚠️  IMPORTANT: Edit the .env file with your MongoDB URL!
    echo.
    echo Press any key to open .env in Notepad...
    pause
    notepad .env
) else (
    echo ✅ .env file found
)

echo.
echo ==========================================
echo    Starting Server...
echo ==========================================
echo.
echo 📡 Server will run on: http://localhost:5000
echo.
echo Health check: http://localhost:5000/api/health
echo.
echo Press Ctrl+C to stop the server
echo.

call npm start

