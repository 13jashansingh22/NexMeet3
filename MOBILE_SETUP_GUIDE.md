# NexMeet Mobile App - Setup Guide

## 📱 Complete Application Setup

### 1. **Project Structure**
```
NexMeet3/
├── app/
│   ├── src/main/
│   │   ├── java/com/jashanpreet/nexmeet/
│   │   │   ├── MainActivity.kt         (Entry point - handles navigation)
│   │   │   ├── LoginScreen.kt          (Login/Signup screen)
│   │   │   ├── HomeScreen.kt           (Home/Dashboard screen)
│   │   │   ├── ProfileScreen.kt        (User profile screen)
│   │   │   ├── SettingsScreen.kt       (App settings screen)
│   │   │   └── Screen.kt               (Navigation routes)
│   │   ├── AndroidManifest.xml         (App configuration)
│   │   └── res/                        (Resources - icons, strings, etc.)
│   └── build.gradle.kts                (Dependencies)
├── build.gradle.kts                    (Project root config)
└── settings.gradle.kts                 (Module settings)
```

### 2. **Building & Running on Android Device**

#### Prerequisites:
- Android Studio installed
- Android SDK 24+ (API level 24 or higher)
- USB debugging enabled on your device
- Device connected via USB

#### Steps:

1. **Connect Your Device**
   ```powershell
   # Check if device is connected
   adb devices
   ```

2. **Build the APK**
   ```powershell
   cd D:\NexMeet3
   .\gradlew.bat assembleDebug
   ```

3. **Run on Device**
   ```powershell
   .\gradlew.bat installDebug
   .\gradlew.bat run
   ```

   OR use Android Studio:
   - Click "Run" button (Shift + F10)
   - Select your connected device

4. **Build Release APK** (for distribution)
   ```powershell
   .\gradlew.bat bundleRelease
   ```

### 3. **Application Features**

#### 🔐 **Authentication System**
- Email/Password login
- Sign up for new accounts
- Firebase Authentication
- Simple validation (empty field check only)

#### 🏠 **Home Screen**
- Welcome message with user email
- Quick action cards (Profile, Settings)
- Logout button
- Security status indicator

#### 👤 **Profile Screen**
- User avatar with initial letter
- Email display
- Account status
- Security information
- Edit profile button

#### ⚙️ **Settings Screen**
- Push notifications toggle
- Dark mode option (coming soon)
- Biometric login toggle
- Change password option
- App version info
- Privacy policy links

### 4. **Mobile Optimization Features**

✅ **Edge-to-Edge Display** - Full screen utilization on modern Android devices
✅ **System Bar Padding** - Proper spacing for status bar and navigation
✅ **Responsive Layout** - Adapts to different screen sizes
✅ **Scrollable Content** - Handles content overflow on small screens
✅ **Touch-Friendly UI** - Large buttons and clickable areas (56dp minimum)
✅ **Color-Coded UI** - Purple theme (#6366F1) for consistency

### 5. **Firebase Setup**

The app uses Firebase Authentication. Ensure:
- `google-services.json` is placed in `app/` folder
- Firebase project is configured in Google Cloud Console
- Authentication is enabled with Email/Password provider

### 6. **Dependencies**

**Key Libraries:**
- androidx.compose.* - Modern UI toolkit
- androidx.material3.* - Material Design 3
- firebase-auth-ktx - Authentication
- firebase-database - Real-time database
- androidx.lifecycle.* - Lifecycle management

### 7. **Common Issues & Solutions**

#### Issue: App won't build
**Solution:** 
```powershell
cd D:\NexMeet3
.\gradlew.bat clean
.\gradlew.bat build
```

#### Issue: Device not recognized
**Solution:**
```powershell
# Restart ADB
adb kill-server
adb start-server
adb devices
```

#### Issue: App crashes on startup
**Solution:**
- Check `google-services.json` is in correct location
- Verify Firebase configuration
- Check device's Android version (minimum 5.0+)

#### Issue: Login not working
**Solution:**
- Verify Firebase Authentication is enabled
- Check internet connectivity
- Ensure valid email format

### 8. **Testing on Emulator**

If you don't have a physical device:

1. Open Android Studio
2. Tools → Device Manager → Create Virtual Device
3. Select Pixel device template
4. Choose Android API 30+ (recommended)
5. Click "Run" to test on emulator

### 9. **App Navigation Flow**

```
Login Screen (Initial)
    ↓
Home Screen (After successful login)
    ├── Profile Screen (Click Profile)
    │   └── Back to Home
    ├── Settings Screen (Click Settings)
    │   └── Back to Home
    └── Logout (Click Logout Icon)
        └── Back to Login Screen
```

### 10. **UI Colors & Theme**

- **Primary Color:** #6366F1 (Indigo/Purple)
- **Text Color:** #1F2937 (Dark Gray)
- **Label Color:** #6B7280 (Medium Gray)
- **Background:** #FAFAFA (Light Gray)
- **Border:** #E5E7EB (Light Border)
- **Card Background:** #FFFFFF (White)

### 11. **Building Release APK for PlayStore**

```powershell
# Generate signed APK
.\gradlew.bat bundleRelease

# Find the bundle at:
# app\build\outputs\bundle\release\app-release.aab
```

### 12. **APK Installation on Device**

Once built, you can:

**Option A: Using adb**
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

**Option B: Direct File Transfer**
- Transfer APK file to device
- Open file manager on device
- Tap APK to install

### 13. **Support & Debugging**

**Check Logs:**
```powershell
adb logcat
```

**Clear App Data:**
```powershell
adb shell pm clear com.jashanpreet.nexmeet
```

**Uninstall App:**
```powershell
adb uninstall com.jashanpreet.nexmeet
```

---

## 🚀 Ready to Launch!

Your NexMeet app is now fully configured and ready to run on Android devices. Start with building and testing on a physical device or emulator, then deploy to users!

**Version:** 1.0
**Last Updated:** March 2026
**Minimum Android:** 5.0 (API 24)
**Target Android:** 15 (API 36)

