@echo off
setlocal
cd /d "%~dp0"

REM Configure admin emails (comma separated)
set ADMIN_EMAILS=admin@nexmeet.com
set API_BASE_URL=http://localhost:5000

echo Running NexMeet on Windows desktop...
flutter run -d windows --dart-define=ADMIN_EMAILS=%ADMIN_EMAILS% --dart-define=API_BASE_URL=%API_BASE_URL%
