# 🔧 MongoDB Integration - Troubleshooting Guide

## 🆘 Common Issues & Solutions

### Issue 1: "npm: command not found" or "npm is not recognized"

**Problem:** Node.js is not installed

**Solution:**
1. Download Node.js from: https://nodejs.org/
2. Install the LTS version
3. Restart your terminal/PowerShell
4. Verify: `node --version` and `npm --version`

---

### Issue 2: "Cannot find module 'express'" or other dependencies

**Problem:** Dependencies not installed

**Solution:**
```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm install
```

This will install all packages from `package.json`

---

### Issue 3: "ENOENT: no such file or directory, open '.env'"

**Problem:** .env file doesn't exist

**Solution:**
```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\app
copy .env.example .env

# Then edit .env and add your MongoDB URL
notepad .env
```

Add this line (replace with your MongoDB URL):
```
MONGO_URL=mongodb+srv://username:password@cluster.mongodb.net/nexmeet?retryWrites=true&w=majority
```

---

### Issue 4: "❌ MongoDB Connection Error"

**Problem:** Cannot connect to MongoDB Atlas

**Causes:**
- Wrong connection string
- IP not whitelisted
- Internet connection issue
- Database credentials wrong

**Solutions:**

1. **Check connection string:**
   ```
   Correct format: mongodb+srv://USER:PASSWORD@cluster.mongodb.net/DB?retryWrites=true&w=majority
   ```

2. **Whitelist your IP in MongoDB Atlas:**
   - Go to https://cloud.mongodb.com
   - Click "Network Access"
   - Add your IP or 0.0.0.0/0 (for development)

3. **Test connection string:**
   - Paste in MongoDB Compass (desktop app)
   - Or test via MongoDB Atlas dashboard

4. **Check credentials:**
   - Verify username and password are correct
   - No special characters causing issues

---

### Issue 5: "DioException: Connection refused" in Flutter

**Problem:** Flutter app can't reach backend

**Causes:**
- Backend not running
- Wrong IP address in http_service.dart
- Firewall blocking port 5000
- Wrong port number

**Solutions:**

1. **Make sure backend is running:**
   ```bash
   # In terminal, go to app folder and run:
   npm start
   
   # Should show: 🚀 Server running on http://localhost:5000
   ```

2. **Check IP address:**
   ```bash
   # Run to see your IP:
   GET_IP.bat
   
   # Look for "IPv4 Address" like: 192.168.1.100
   ```

3. **Update http_service.dart:**
   ```dart
   // File: lib/services/http_service.dart
   
   static const String baseUrl = 'http://192.168.1.100:5000';
   // Replace 192.168.1.100 with YOUR IP
   ```

4. **Disable Firewall temporarily for testing:**
   - Windows Defender → Firewall → Allow app through firewall
   - Or temporarily disable firewall (risky)

5. **Verify port 5000 is available:**
   ```cmd
   netstat -ano | findstr :5000
   # If shows result, port is in use, change PORT in .env
   ```

---

### Issue 6: "DioException: Bad certificate" (SSL Error)

**Problem:** HTTPS/SSL certificate issue

**Solution (Development Only):**
```dart
// In http_service.dart, add this before creating Dio:

final dio = Dio(baseOptions);
dio.httpClientAdapter = DefaultHttpClientAdapter()
  ..onHttpClientCreate = (client) {
    client.badCertificateCallback = (cert, host, port) => true;
    return client;
  };
```

**Note:** Never do this in production!

---

### Issue 7: "CORS error" in browser console

**Problem:** Frontend and backend have different origins

**Solution:** Already fixed in backend:
```javascript
// In index.js:
app.use(cors({
  origin: "*",  // Allow all origins
  methods: ["GET", "POST", "PUT", "DELETE", "PATCH"],
  credentials: true
}));
```

If still getting error:
1. Check IP address matches
2. Make sure backend is running
3. Check browser console for exact error
4. Try curl command to test backend directly

---

### Issue 8: "flutter: pubspec.yaml not found"

**Problem:** Not in Flutter project directory

**Solution:**
```bash
# Make sure you're in the flutter project folder:
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter

# Then run:
flutter pub get
flutter run
```

---

### Issue 9: "Port 5000 already in use"

**Problem:** Another app is using port 5000

**Solution 1: Find and stop the app**
```cmd
# Find what's using port 5000:
netstat -ano | findstr :5000

# Result example: TCP    127.0.0.1:5000    LISTENING    1234
# Stop process with ID 1234:
taskkill /PID 1234 /F
```

**Solution 2: Use different port**
```
Edit .env:
PORT=5001

Update http_service.dart:
static const String baseUrl = 'http://192.168.1.100:5001';
```

---

### Issue 10: "Mongoose: MongooseError: Cannot connect"

**Problem:** MongoDB connection failed

**Checklist:**
- [ ] MongoDB URL is correct in .env
- [ ] Username and password are right
- [ ] IP is whitelisted (0.0.0.0/0 or your IP)
- [ ] Network connection is active
- [ ] MongoDB Atlas cluster is running
- [ ] Not using $ or @ without encoding in password

**If password has special characters:**
```
Password: P@ssw0rd
Encoded: P%40ssw0rd  (@ becomes %40)

URL: mongodb+srv://user:P%40ssw0rd@cluster...
```

---

### Issue 11: "User not found" when trying to login

**Problem:** Email doesn't exist in database

**Solution:**
1. First create account (Signup)
2. Then login with same email
3. Check MongoDB Atlas dashboard that user exists

---

### Issue 12: "Cannot upload image" or File upload errors

**Problem:** No file upload service configured yet

**Note:** Currently only URL-based images supported

**Workaround:**
```dart
// Use image URLs instead:
final response = await httpService.createPost(
  userId: userId,
  caption: "My post",
  images: ["https://example.com/image.jpg"],  // Use URL
);
```

**Later:** Add Firebase Storage or Cloudinary for actual uploads

---

### Issue 13: "App crashes on startup"

**Problem:** Firebase not initialized or missing permissions

**Check:**
1. Firebase config initialized in main.dart
2. Android permissions in AndroidManifest.xml:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
   ```

3. iOS permissions in Info.plist:
   ```xml
   <key>NSBonjourServices</key>
   <array>
       <string>_http._tcp</string>
   </array>
   ```

---

### Issue 14: "Hot reload/hot restart not working"

**Problem:** Code changes not reflecting

**Solution:**
```bash
# Full restart:
flutter run

# Or stop and restart:
# Press Ctrl+C to stop
# Run: flutter run
```

---

### Issue 15: "Android emulator showing blank screen"

**Problem:** App not loading UI or backend unreachable

**Solutions:**

1. **Check backend is running:**
   ```bash
   # In backend terminal, verify:
   npm start
   # Should show: 🚀 Server running...
   ```

2. **Get emulator IP (different from host):**
   ```bash
   # For Android emulator, use:
   static const String baseUrl = 'http://10.0.2.2:5000';
   # Not 192.168.x.x
   ```

3. **Restart emulator:**
   ```bash
   flutter devices  # See available devices
   flutter run -d emulator-5554
   ```

---

## 🔍 Debugging Checklist

Before asking for help, check:

- [ ] **Backend running?** `npm start` shows success message
- [ ] **MongoDB connected?** No "Connection Error" in logs
- [ ] **Port correct?** Using port from .env
- [ ] **Firewall open?** Port 5000 not blocked
- [ ] **IP address?** Updated in http_service.dart
- [ ] **Dio installed?** `flutter pub get` ran successfully
- [ ] **Environment variables?** .env file exists with MONGO_URL
- [ ] **Database credentials?** Correct username/password
- [ ] **Whitelist IP?** Added to MongoDB Atlas
- [ ] **Network connection?** Internet is working
- [ ] **No typos?** Checked email, username, etc
- [ ] **Latest code?** Ran `flutter pub upgrade`

---

## 📊 Debugging with Logs

### View Flutter Logs
```bash
flutter run -v
# Shows verbose output with all logs
```

### View Backend Logs
```bash
# Keep terminal open while running: npm start
# Logs appear as requests come in
```

### View MongoDB Logs
```
MongoDB Atlas → Clusters → Logs
```

---

## 🧪 Testing Steps to Isolate Issue

### Step 1: Test Backend Only
```bash
# Open terminal
curl http://localhost:5000/api/health

# Should return JSON with status
```

### Step 2: Test Network Connection
```bash
# Ping your machine from another device
ping 192.168.1.100  # Your IP
```

### Step 3: Test Database Connection
```bash
# Copy MongoDB URL to MongoDB Compass
# Try connecting directly
```

### Step 4: Test Flutter App
```bash
# Add this to test in Flutter
print("Connecting to: ${ApiConfig.baseUrl}");

// Run and check console
flutter run -v
```

---

## 📞 When to Ask for Help

Provide these details:

1. **Error message** (copy exact text)
2. **What you were doing** (creating user, uploading post, etc)
3. **Backend logs** (last 10 lines)
4. **Flutter console output** (flutter run -v output)
5. **Your setup** (Windows/Mac, Android/iOS, etc)
6. **Code snippet** (if relevant)

---

## 🆘 Emergency Reset

If everything is broken, start fresh:

```bash
# Stop everything (Ctrl+C in all terminals)

# Delete node_modules and reinstall
cd app
rm -r node_modules
npm install

# Delete Flutter cache
cd ../nexmeet_flutter
flutter clean
flutter pub get

# Start backend again
cd ../app
npm start

# In new terminal, run app
cd nexmeet_flutter
flutter run
```

---

## ✅ Verification Checklist

Use this to verify everything is working:

```
1. Backend Health Check
   [ ] Command: curl http://localhost:5000/api/health
   [ ] Result: Returns JSON with status

2. Create User
   [ ] Command: POST to /api/auth/signup
   [ ] Result: User created in MongoDB

3. Login User
   [ ] Command: POST to /api/auth/login
   [ ] Result: Returns user data

4. Fetch Posts
   [ ] Command: GET to /api/posts
   [ ] Result: Returns posts array

5. Flutter App
   [ ] Runs without crashing
   [ ] Can create account
   [ ] Can login
   [ ] Can see health check message
```

---

## 📚 Additional Resources

- **Node.js Docs:** https://nodejs.org/en/docs/
- **Express Guide:** https://expressjs.com/
- **MongoDB Guide:** https://docs.mongodb.com/
- **Flutter Guide:** https://flutter.dev/docs/get-started
- **Dio Package:** https://pub.dev/packages/dio
- **Riverpod Guide:** https://riverpod.dev/

---

## 💡 Pro Debugging Tips

1. **Add console logs everywhere:**
   ```javascript
   console.log("📤 REQUEST:", req.path);
   ```

2. **Use Postman for API testing** - easier than curl

3. **Check MongoDB Atlas dashboard** frequently

4. **Keep terminal visible** while testing

5. **Use `flutter run -v`** for detailed Flutter logs

6. **Restart after changing .env file**

7. **Clear Flutter cache:** `flutter clean && flutter pub get`

---

**Still stuck? Try the QUICK_START.md guide step-by-step again.**

**Or check the full documentation in COMPLETE_SETUP_GUIDE.md**

