# 🚀 NexMeet - Quick Command Reference

Copy & Paste these commands to run NexMeet!

---

## 📋 Table of Contents
1. [Start Everything](#start-everything)
2. [Backend Only](#backend-only)
3. [Frontend Only](#frontend-only)
4. [Development Commands](#development-commands)
5. [Deployment Commands](#deployment-commands)
6. [Troubleshooting Commands](#troubleshooting-commands)

---

## ▶️ Start Everything

### Option 1: Automatic (Easiest)
```powershell
# Just double-click this file:
C:\Users\13jas\StudioProjects\NexMeet3\SETUP_NEXMEET.bat
```

### Option 2: Manual - Both Servers

**Terminal 1 - Start Backend:**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm start
```

**Terminal 2 - Start Frontend (Web):**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter run -d chrome
```

---

## 🔧 Backend Only

### Start Local Server
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm start
```

### Check Server Health
```powershell
curl.exe -s http://localhost:5000/api/health
```

### Install Backend Dependencies (First Time)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm install
```

### Run in Development Mode (Auto-reload)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm run dev
```

---

## 💻 Frontend Only

### Run on Web (Chrome)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter run -d chrome
```

### Run on Web (Edge)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter run -d edge
```

### Run on Windows Desktop
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter run -d windows
```

### Run on Android Device
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter devices                    # Check connected devices
flutter run                        # Run on first device
flutter run -d SM_A105F           # Run on specific device
```

### Run on Android Emulator
```powershell
flutter emulators                  # List emulators
flutter emulators --launch emulator_id    # Start emulator
flutter run
```

### Install Frontend Dependencies (First Time)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter pub get
```

### Check Available Devices
```powershell
flutter devices
```

---

## 🛠️ Development Commands

### Clean Everything
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter clean
flutter pub get
```

### Build Web Release
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build web --release
```

### Build APK (Android)
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build apk --release
```

### Build Windows Release
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build windows --release
```

### Run Tests
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter test
```

### Analyze Code
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter analyze
```

### Format Code
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter format lib/ --set-exit-if-changed
```

---

## 🚀 Deployment Commands

### Deploy Frontend to Vercel (Web)
```powershell
npm install -g vercel

cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build web --release

cd build/web
vercel --name nexmeet
```

### Deploy Backend to Vercel
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
vercel --name nexmeet-api
```

### Deploy Backend to Railway
```powershell
npm install -g railway

cd C:\Users\13jas\StudioProjects\NexMeet3\app
railway link
railway deploy
```

### Create Android APK for Play Store
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build apk --release
# APK location: build/app/outputs/apk/release/app-release.apk
```

### Install APK on Device
```powershell
adb install C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter\build\app\outputs\apk\release\app-release.apk
```

---

## 🐛 Troubleshooting Commands

### Check System Health
```powershell
# Run the health check script
C:\Users\13jas\StudioProjects\NexMeet3\HEALTH_CHECK.bat
```

### Check If Server is Running
```powershell
netstat -ano | findstr :5000
```

### Kill Process on Port 5000
```powershell
Get-Process | Where-Object {$_.Port -eq 5000} | Stop-Process -Force
```

### View Server Logs
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm start
# Logs appear in console
```

### View Local Database
```powershell
# Edit in any text editor:
C:\Users\13jas\StudioProjects\NexMeet3\app\local-db.json
```

### Clear Flutter Cache
```powershell
flutter clean
```

### Get Flutter Logs
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter logs
```

### Test API Endpoint
```powershell
# Health check
curl.exe http://localhost:5000/api/health

# Signup
curl.exe -X POST http://localhost:5000/api/auth/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"test@example.com\",\"password\":\"password123\",\"username\":\"testuser\",\"fullName\":\"Test User\"}"

# Login
curl.exe -X POST http://localhost:5000/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"test@example.com\"}"
```

### Check Device Connectivity
```powershell
# Android
adb devices

# If not showing, enable USB debugging on phone
# Settings > About Phone > Build Number (tap 7 times)
# Settings > Developer Options > USB Debugging (enable)

# Reconnect
adb devices
```

### Update Flutter
```powershell
flutter upgrade
```

### Check Flutter Doctor
```powershell
flutter doctor
flutter doctor -v
```

---

## 📊 Useful File Locations

### Database
```
C:\Users\13jas\StudioProjects\NexMeet3\app\local-db.json
```

### Flutter App Root
```
C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter\
```

### Backend Root
```
C:\Users\13jas\StudioProjects\NexMeet3\app\
```

### Built Web Files
```
C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter\build\web\
```

### Built APK
```
C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter\build\app\outputs\apk\release\
```

---

## 🔐 Test Credentials

### Pre-loaded User
- **Email:** user@example.com
- **Password:** password123

### Create New User
Use the signup screen in the app

---

## 📖 Documentation Links

| Document | Purpose |
|----------|---------|
| PROJECT_SUMMARY.md | Overview |
| COMPLETE_DEPLOYMENT_GUIDE.md | Full setup guide |
| FEATURES_AND_ROADMAP.md | Features list |
| SETUP_NEXMEET.bat | One-click setup |
| HEALTH_CHECK.bat | System check |

---

## 🎯 Recommended Commands by Task

### I want to...

**Run the app immediately**
```powershell
SETUP_NEXMEET.bat
```

**Just start the server**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app && npm start
```

**Just start the Flutter app**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter && flutter run -d chrome
```

**Deploy to production**
```powershell
# See COMPLETE_DEPLOYMENT_GUIDE.md
```

**Clean everything and start fresh**
```powershell
C:\Users\13jas\StudioProjects\NexMeet3\SETUP_NEXMEET.bat
# Select option 5
```

**Check if everything is working**
```powershell
C:\Users\13jas\StudioProjects\NexMeet3\HEALTH_CHECK.bat
```

**Build APK for Android Phone**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build apk --release
# Find APK at: build/app/outputs/apk/release/app-release.apk
```

**Build Web for Deployment**
```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter build web --release
# Deploy from: build/web/
```

---

## 💡 Pro Tips

1. **Keep 2 Terminals Open**
   - One for backend: `npm start`
   - One for frontend: `flutter run -d chrome`

2. **Use Chrome DevTools**
   - Inspect web app: F12
   - Network tab: See API calls
   - Console: See JavaScript errors

3. **Use Postman**
   - Test API endpoints
   - Save requests
   - Test different scenarios

4. **Check Logs**
   - Flutter: `flutter logs`
   - Backend: Console output
   - Database: `local-db.json`

5. **Hot Reload**
   - Press 'R' in Flutter terminal
   - Code changes apply instantly
   - Super useful for development

---

## 📞 Need Help?

1. Run: `HEALTH_CHECK.bat`
2. Read: `COMPLETE_DEPLOYMENT_GUIDE.md`
3. Check: Troubleshooting Commands above
4. Review: Error messages (they're helpful!)

---

**Version:** 1.0.0  
**Last Updated:** March 23, 2026  
**Status:** ✅ PRODUCTION READY

---

**Happy coding! 🚀**


