@echo off
REM =============================================================================
REM  NexMeet Complete Setup & Launch Script
REM  This script starts everything needed to run NexMeet
REM =============================================================================

echo.
echo ╔═══════════════════════════════════════════════════════════════╗
echo ║                                                               ║
echo ║              🚀 NexMeet Complete Setup Script                ║
echo ║                                                               ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.

REM Check if Node.js is installed
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Node.js is not installed. Please install it first.
    echo    Visit: https://nodejs.org/
    pause
    exit /b 1
)

REM Check if Flutter is installed
flutter --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Flutter is not installed. Please install it first.
    echo    Visit: https://flutter.dev/docs/get-started/install
    pause
    exit /b 1
)

echo ✅ Prerequisites found:
echo   - Node.js version:
node --version
echo   - Flutter version:
flutter --version
echo.

REM Colors and formatting
setlocal enabledelayedexpansion

set "OPTION="
echo.
echo ╔═══════════════════════════════════════════════════════════════╗
echo ║                    Choose Your Setup Option                  ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.
echo 1️⃣  Full Setup (Backend + Frontend) - NEW USERS
echo 2️⃣  Backend Only (Local Server)
echo 3️⃣  Frontend Only (Flutter App)
echo 4️⃣  Run Both (Already Installed)
echo 5️⃣  Clean & Reinstall Everything
echo 0️⃣  Exit
echo.
set /p OPTION="Select option (0-5): "

if "%OPTION%"=="1" goto FULL_SETUP
if "%OPTION%"=="2" goto BACKEND_ONLY
if "%OPTION%"=="3" goto FRONTEND_ONLY
if "%OPTION%"=="4" goto RUN_BOTH
if "%OPTION%"=="5" goto CLEAN_INSTALL
if "%OPTION%"=="0" exit /b 0
goto INVALID

:FULL_SETUP
echo.
echo 📦 Starting Full Setup...
echo.
echo 🔹 Step 1/4: Installing Backend Dependencies...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\app"
call npm install
if %errorlevel% neq 0 (
    echo ❌ Backend setup failed
    pause
    exit /b 1
)
echo ✅ Backend dependencies installed
echo.

echo 🔹 Step 2/4: Installing Frontend Dependencies...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter pub get
if %errorlevel% neq 0 (
    echo ❌ Frontend setup failed
    pause
    exit /b 1
)
echo ✅ Frontend dependencies installed
echo.

echo 🔹 Step 3/4: Starting Backend Server...
start cmd /k "cd /d C:\Users\13jas\StudioProjects\NexMeet3\app && npm start"
echo ✅ Backend server started (window will open)
echo.
timeout /t 3

echo 🔹 Step 4/4: Starting Flutter App...
echo.
echo 🎨 Select Flutter Platform:
echo   1. Chrome (Web)
echo   2. Edge (Web)
echo   3. Windows Desktop
echo   4. Android Device
echo.
set /p PLATFORM="Choose platform (1-4): "

if "%PLATFORM%"=="1" (
    cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
    call flutter run -d chrome
) else if "%PLATFORM%"=="2" (
    cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
    call flutter run -d edge
) else if "%PLATFORM%"=="3" (
    cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
    call flutter run -d windows
) else if "%PLATFORM%"=="4" (
    cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
    call flutter run
) else (
    echo Invalid choice
    pause
    exit /b 1
)
goto END

:BACKEND_ONLY
echo.
echo 📦 Installing Backend Dependencies...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\app"
call npm install
echo.
echo 🚀 Starting Backend Server...
call npm start
goto END

:FRONTEND_ONLY
echo.
echo 📦 Installing Frontend Dependencies...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter pub get
echo.
echo 🎨 Starting Flutter App...
call flutter run -d chrome
goto END

:RUN_BOTH
echo.
echo 🚀 Starting Backend Server...
start cmd /k "cd /d C:\Users\13jas\StudioProjects\NexMeet3\app && npm start"
echo ✅ Backend started (window will open)
echo.
timeout /t 3
echo.
echo 🎨 Starting Flutter App...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter run -d chrome
goto END

:CLEAN_INSTALL
echo.
echo 🧹 Cleaning and Reinstalling...
echo.
echo 🔹 Cleaning Backend...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\app"
if exist node_modules rmdir /s /q node_modules
if exist package-lock.json del package-lock.json
echo.
echo 🔹 Cleaning Frontend...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter clean
echo.
echo 🔹 Installing Backend...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\app"
call npm install
echo.
echo 🔹 Installing Frontend...
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter pub get
echo.
echo ✅ Clean installation complete!
echo.
echo Starting application...
start cmd /k "cd /d C:\Users\13jas\StudioProjects\NexMeet3\app && npm start"
timeout /t 3
cd /d "C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter"
call flutter run -d chrome
goto END

:INVALID
echo ❌ Invalid option. Please select 0-5.
pause
goto FULL_SETUP

:END
echo.
echo ╔═══════════════════════════════════════════════════════════════╗
echo ║                     🎉 All Done!                             ║
echo ║                                                               ║
echo ║  📱 App should be running now!                               ║
echo ║  💻 Backend: http://localhost:5000                           ║
echo ║  🌐 Frontend: http://localhost:50003                         ║
echo ║                                                               ║
echo ║  📖 Read: COMPLETE_DEPLOYMENT_GUIDE.md for more info         ║
echo ║                                                               ║
echo ╚═══════════════════════════════════════════════════════════════╝
echo.
pause

