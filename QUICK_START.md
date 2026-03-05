# 🚀 Quick Start Guide - Run NexMeet on Your Android Device

## ⚡ 5 Minute Setup

### Step 1: Connect Your Device
```powershell
# Enable USB debugging on your phone:
# Settings → Developer Options → USB Debugging → Enable

# Connect via USB cable and verify connection:
adb devices
```

You should see your device listed (e.g., `emulator-5554` or `192.168.1.x`)

---

### Step 2: Navigate to Project
```powershell
cd D:\NexMeet3
```

---

### Step 3: Clean Build
```powershell
.\gradlew.bat clean
```

---

### Step 4: Run on Device
```powershell
.\gradlew.bat installDebug
```

OR simply use **Android Studio**:
- Click the green **"Run"** button (▶️)
- Select your connected device
- Press **Shift + F10**

---

### Step 5: Test the App
Once installed, tap the app on your device:

1. **Login Screen Appears** ✓
   - Enter email and password
   - Click "Login" or "Create Account"

2. **Home Screen** (After login)
   - See welcome message
   - Click "My Profile" to view profile
   - Click "Settings" for app settings
   - Click logout icon (top-right) to logout

3. **Navigate Between Screens**
   - Profile → Back arrow to return to Home
   - Settings → Back arrow to return to Home

---

## 🐛 Troubleshooting

### Device Not Recognized?
```powershell
adb kill-server
adb start-server
adb devices
```

### Build Failed?
```powershell
.\gradlew.bat clean
.\gradlew.bat build --debug
```

### App Crashes on Startup?
- Check that `google-services.json` exists in `app/` folder
- Verify Firebase is configured correctly
- Check internet connection on device

### Login Not Working?
- Ensure Firebase Authentication is enabled
- Check that your device has internet access
- Try using a valid test account

---

## 📱 Device Requirements
- **Minimum Android:** 5.0 (API 24)
- **Recommended:** Android 10+ (API 29+)
- **RAM:** 2GB minimum
- **Screen Size:** 4.5" to 6.7" (optimized for this range)

---

## ✅ What You'll See

### Login Screen
- Clean, simple interface
- Email and password fields
- Login/Create Account buttons
- Toggle between login and signup modes

### Home Screen
- Welcome card with your email
- Quick action cards (Profile, Settings)
- Logout button in header

### Profile Screen
- User avatar with initials
- Account information
- Security status
- Edit profile button

### Settings Screen
- Notifications toggle
- Display options
- Security settings
- App information

---

## 🔄 Common Commands

| Command | Purpose |
|---------|---------|
| `.\gradlew.bat assembleDebug` | Build APK without installing |
| `.\gradlew.bat installDebug` | Build and install on device |
| `.\gradlew.bat uninstallDebug` | Remove app from device |
| `adb logcat` | View app logs in real-time |
| `adb devices` | List connected devices |
| `adb shell pm clear com.jashanpreet.nexmeet` | Clear app data |

---

## 📊 Success Indicators

✅ App installs without errors
✅ Login screen appears immediately
✅ Can switch between Login and Signup modes
✅ Can navigate to Home after login
✅ Can view Profile and Settings screens
✅ Can logout and return to login screen
✅ Responsive on your device screen

---

## 🔗 Additional Resources

- **Android Studio:** https://developer.android.com/studio
- **Firebase:** https://console.firebase.google.com
- **Jetpack Compose:** https://developer.android.com/jetpack/compose
- **Material Design 3:** https://m3.material.io/

---

## 📞 Need Help?

If you encounter issues:
1. Check the `MOBILE_SETUP_GUIDE.md` file
2. Review Android Studio's "Logcat" window for error messages
3. Verify all dependencies are installed (`.\gradlew.bat build`)
4. Ensure Google Services JSON is properly configured

---

**Ready to go! Your NexMeet app is just one click away!** 🎉

