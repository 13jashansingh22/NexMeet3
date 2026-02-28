@echo off
REM =============================================================================
REM  NexMeet Health Check & Verification Script
REM =============================================================================

echo.
echo ╔═══════════════════════════════════════════════════════════════╗
echo ║         NexMeet Health Check & System Verification           ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.

setlocal enabledelayedexpansion

REM Check Node.js
echo 🔍 Checking Prerequisites...
echo.
echo 1️⃣  Node.js...
node --version >nul 2>&1
if %errorlevel% equ 0 (
    echo   ✅ Found:
    node --version
) else (
    echo   ❌ NOT INSTALLED - Visit https://nodejs.org/
)
echo.

REM Check Flutter
echo 2️⃣  Flutter...
flutter --version >nul 2>&1
if %errorlevel% equ 0 (
    echo   ✅ Found
    flutter --version
) else (
    echo   ❌ NOT INSTALLED - Visit https://flutter.dev/
)
echo.

REM Check Directory Structure
echo 3️⃣  Project Structure...
if exist "C:\Users\13jas\StudioProjects\NexMeet3\app" (
    echo   ✅ Backend directory exists
) else (
    echo   ❌ Backend directory missing
)
if exist "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter" (
    echo   ✅ Frontend directory exists
) else (
    echo   ❌ Frontend directory missing
)
echo.

REM Check if port 5000 is in use
echo 4️⃣  Checking Port 5000...
netstat -ano | findstr :5000 >nul 2>&1
if %errorlevel% equ 0 (
    echo   ⚠️  Port 5000 is IN USE (Server might be running)
) else (
    echo   ✅ Port 5000 is available
)
echo.

REM Check local-db.json
echo 5️⃣  Database File...
if exist "C:\Users\13jas\StudioProjects\NexMeet3\app\local-db.json" (
    echo   ✅ local-db.json exists
    REM Count records
    for /f %%A in ('find /c "uid" "C:\Users\13jas\StudioProjects\NexMeet3\app\local-db.json"') do (
        echo   📊 Users in database: %%A records
    )
) else (
    echo   ❌ local-db.json not found
)
echo.

REM Try to connect to server
echo 6️⃣  Server Connectivity...
timeout /t 1 /nobreak >nul
curl.exe -s --max-time 5 http://localhost:5000/api/health >nul 2>&1
if %errorlevel% equ 0 (
    echo   ✅ Server is RUNNING on localhost:5000
    echo.
    echo   📊 Server Status:
    curl.exe -s http://localhost:5000/api/health
) else (
    echo   ❌ Server is NOT running or unreachable
    echo      Start it with: npm start (from app/ directory)
)
echo.

REM Check Flutter web support
echo 7️⃣  Flutter Web Support...
flutter devices 2>nul | find "chrome" >nul
if %errorlevel% equ 0 (
    echo   ✅ Chrome available for web testing
) else (
    echo   ⚠️  Chrome not detected (install Chrome to test web)
)
echo.

echo ╔═══════════════════════════════════════════════════════════════╗
echo ║                     Quick Commands                           ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.
echo 🚀 Quick Start (Copy & Paste):
echo.
echo   Terminal 1 - Start Backend:
echo   cd C:\Users\13jas\StudioProjects\NexMeet3\app && npm start
echo.
echo   Terminal 2 - Start Frontend:
echo   cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter && flutter run -d chrome
echo.
echo ╔═══════════════════════════════════════════════════════════════╗
echo ║                  Troubleshooting                              ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.
echo ❌ Issues?
echo.
echo 1. "No pubspec.yaml file found"
echo    → Make sure you're in: C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
echo.
echo 2. "Server connection error"
echo    → Check if backend is running: netstat -ano ^| findstr :5000
echo    → Start backend: cd app && npm start
echo.
echo 3. "Port 5000 already in use"
echo    → Kill process: Get-Process ^| Where-Object {$_.Port -eq 5000} ^| Stop-Process
echo.
echo 4. "Flutter build fails"
echo    → Clean build: flutter clean && flutter pub get && flutter run -d chrome
echo.
echo ✅ Documentation:
echo    📖 Read: COMPLETE_DEPLOYMENT_GUIDE.md
echo.
pause

