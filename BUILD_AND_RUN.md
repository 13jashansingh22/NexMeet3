# 🔨 NexMeet - Build & Run Instructions

## 🚀 Building Your App

### Step 1: Clean the Project
```powershell
cd D:\NexMeet3
.\gradlew.bat clean
```
*This removes all previous build artifacts and ensures a fresh start.*

---

### Step 2: Build the Debug APK
```powershell
.\gradlew.bat assembleDebug
```
*This compiles your Kotlin code into an APK file that can run on Android devices.*

**Expected Output:**
```
BUILD SUCCESSFUL in XXs
```

**APK Location:**
```
D:\NexMeet3\app\build\outputs\apk\debug\app-debug.apk
```

---

### Step 3: Connect Your Android Device

**On Your Phone:**
1. Go to Settings
2. Find "Developer Options" (if not visible: Settings → About Phone → Tap "Build Number" 7 times)
3. Enable "USB Debugging"
4. Connect to computer via USB cable

**On Your Computer:**
```powershell
# Verify connection
adb devices
```

You should see output like:
```
List of attached devices
192.168.1.x:5555  device
```

---

### Step 4: Install and Run on Device

**Option A: Using Gradle (Recommended)**
```powershell
cd D:\NexMeet3
.\gradlew.bat installDebug
```

The app will automatically install and launch on your device!

**Option B: Using Android Studio**
1. Click the green **Run ▶️** button
2. Select your device from the list
3. Click OK

**Option C: Manual Installation**
```powershell
# Install the APK
adb install -r D:\NexMeet3\app\build\outputs\apk\debug\app-debug.apk

# Launch the app
adb shell am start -n com.jashanpreet.nexmeet/.MainActivity
```

---

## 📱 What You'll See

### On Your Device

**1. App Starts**
- You'll see the NexMeet logo (purple "NM" box)
- Login/Signup screen appears

**2. Test the App**

**Login Test:**
```
Email: test@example.com
Password: password123

(or use your Firebase account credentials)
```

Click "Login" → Should navigate to Home Screen

**3. Home Screen**
- Shows your email
- "My Profile" button
- "Settings" button
- Logout icon (top right)

**4. Navigate Around**
- Click "My Profile" → Profile Screen
- Click back arrow → Returns to Home
- Click "Settings" → Settings Screen
- Click back arrow → Returns to Home
- Click Logout icon → Returns to Login Screen

---

## 🛠️ Troubleshooting

### Device Not Recognized?
```powershell
adb kill-server
adb start-server
adb devices
```

### Build Fails?
```powershell
# Clean and try again
.\gradlew.bat clean
.\gradlew.bat build --debug
```

### App Crashes on Startup?
1. Check logcat for errors:
   ```powershell
   adb logcat | findstr "E/"
   ```
2. Ensure `google-services.json` exists in `app/` folder
3. Verify Firebase configuration is correct

### Can't Find Developer Options?
1. Go to Settings
2. About Phone
3. Tap "Build Number" 7 times rapidly
4. Go back to Settings
5. Find "Developer Options"
6. Enable "USB Debugging"

### Wrong .apk Installed?
```powershell
# Remove old installation
adb uninstall com.jashanpreet.nexmeet

# Install fresh
.\gradlew.bat installDebug
```

---

## 📊 Build Output Files

### Debug APK Location
```
D:\NexMeet3\app\build\outputs\apk\debug\app-debug.apk
```
*Used for testing on devices during development*

### Release APK Location (if built)
```
D:\NexMeet3\app\build\outputs\apk\release\app-release.apk
```
*Used for publishing to Google Play Store*

### Bundle Location (if built)
```
D:\NexMeet3\app\build\outputs\bundle\release\app-release.aab
```
*Used for publishing to Google Play Store*

---

## 🎯 Full Build Workflow

```
1. Clean
   ↓
2. Build
   ↓
3. Connect Device
   ↓
4. Install
   ↓
5. Test on Device
   ↓
6. Review Logs (if needed)
```

---

## 📋 Pre-Build Checklist

- [ ] Device is connected via USB
- [ ] USB Debugging is enabled on device
- [ ] `google-services.json` is in `app/` folder
- [ ] Gradle is installed
- [ ] Internet connection available (for Firebase)
- [ ] Enough device storage (at least 50MB)
- [ ] Device is on Android 5.0+ (API 24+)

---

## 🔧 Advanced Build Commands

### Build with Full Debug Output
```powershell
.\gradlew.bat build --debug
```

### Build APK with ProGuard (Optimized)
```powershell
.\gradlew.bat assemble
```

### Build Bundle for Play Store
```powershell
.\gradlew.bat bundleRelease
```

### View Gradle Tasks
```powershell
.\gradlew.bat tasks
```

### Check Dependencies
```powershell
.\gradlew.bat dependencies
```

---

## 📱 Testing on Different Devices

### Small Phone (4.5")
- Verify text is readable
- Check buttons are clickable
- Ensure no content is cut off
- Test scrolling

### Medium Phone (5.5")
- Same checks as small phone
- Better UI spacing visible

### Large Phone (6.5"+)
- Check UI is not too spread out
- Verify responsive padding

### Tablet
- App should use responsive padding
- UI should scale nicely
- Content should center properly

---

## 🐛 Debug Tips

### View Real-time Logs
```powershell
adb logcat
```

### Filter Logs
```powershell
adb logcat | findstr "NexMeet"
```

### Take Screenshot
```powershell
adb shell screencap -p > screenshot.png
```

### Clear App Data
```powershell
adb shell pm clear com.jashanpreet.nexmeet
```

### View App Files
```powershell
adb shell ls /data/data/com.jashanpreet.nexmeet/
```

---

## ✅ Success Indicators

After running the app, you should see:

✅ App installs without errors
✅ Login screen appears immediately
✅ App doesn't crash on startup
✅ Can type in email field
✅ Can type in password field
✅ Login button responds to clicks
✅ Can switch to signup mode
✅ Can return to login mode
✅ All text is readable
✅ All buttons are properly sized
✅ No buttons are cut off
✅ Content doesn't overlap
✅ Navigation between screens works
✅ Logout returns to login screen

---

## 📈 Next Steps After First Run

1. **Test All Features**
   - Login with valid Firebase account
   - Navigate all screens
   - Click all buttons
   - Test back navigation

2. **Check Responsiveness**
   - Rotate device (portrait/landscape)
   - Try on different screen sizes
   - Test on different Android versions

3. **Review Logs**
   - Check for warnings
   - Look for memory issues
   - Verify Firebase connections

4. **Prepare for Distribution**
   - If testing successful
   - Build release APK
   - Sign APK for Play Store
   - Upload to Google Play Console

---

## 🎉 Ready to Build!

You now have everything you need to build and run the NexMeet app on your Android device!

**Quick Command Recap:**
```powershell
cd D:\NexMeet3
.\gradlew.bat clean
.\gradlew.bat installDebug
```

That's it! Your app will install and run in seconds.

---

**Happy Building! 🚀**

For detailed help, check:
- `MOBILE_SETUP_GUIDE.md` - Complete setup guide
- `QUICK_START.md` - 5-minute quick start
- `SOLUTION_SUMMARY.md` - Implementation details
- `IMPLEMENTATION_CHECKLIST.md` - Full checklist

