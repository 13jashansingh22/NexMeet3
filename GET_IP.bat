@echo off
REM Find your machine's IP address for Android Emulator connection

echo.
echo ==========================================
echo    Your Machine IP Address
echo ==========================================
echo.
echo Use the IPv4 Address below in your Flutter code:
echo.

for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /i "IPv4 Address"') do (
    echo %%a
)

echo.
echo Example: Update http_service.dart with:
echo static const String baseUrl = 'http://192.168.x.x:5000';
echo.
echo Replace 192.168.x.x with your IPv4 Address above
echo.
pause

