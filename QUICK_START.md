# 🚀 NexMeet MongoDB Integration - Visual Quick Start

## 📋 Quick Checklist (Follow in Order)

### ✅ Step 1: Setup Backend (5 minutes)
```bash
# Open Command Prompt/PowerShell
cd C:\Users\13jas\StudioProjects\NexMeet3\app

# Install Node.js packages
npm install

# Create .env file with MongoDB URL
# Copy from .env.example and add your MongoDB connection string

# Start server
npm start
```

**Expected Output:**
```
✅ MongoDB Connected Successfully
🚀 Server running on http://localhost:5000
```

---

### ✅ Step 2: Get Your Machine IP (2 minutes)
```bash
# Run this file to see your IP address
cd C:\Users\13jas\StudioProjects\NexMeet3
GET_IP.bat

# Look for IPv4 Address like: 192.168.1.100
```

---

### ✅ Step 3: Update Flutter Config (1 minute)
Edit: `nexmeet_flutter/lib/services/http_service.dart`

Find this line:
```dart
static const String baseUrl = 'http://192.168.1.100:5000';
```

Replace `192.168.1.100` with **YOUR IP** from Step 2

---

### ✅ Step 4: Install Flutter Dependencies (3 minutes)
```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter

flutter pub get
```

---

### ✅ Step 5: Run the App (2 minutes)
```bash
flutter run
```

---

## 🧪 Test the Connection

### Option 1: Using the MongoDB Test Screen
1. Run the Flutter app
2. Navigate to MongoDB Test Screen
3. Click "Health Check" - should show ✅ Server is running
4. Create an account
5. Check MongoDB Atlas dashboard - should see new user

### Option 2: Using Postman (Desktop)
Download: https://www.postman.com/downloads/

**Test 1:** Health Check
```
GET http://localhost:5000/api/health
```
Should return: `{"status": "Server running 🚀", "timestamp": "..."}`

**Test 2:** Create User
```
POST http://localhost:5000/api/auth/signup
Content-Type: application/json

{
  "uid": "test123",
  "email": "test@example.com",
  "username": "testuser",
  "fullName": "Test User"
}
```

---

## 📱 Architecture Diagram

```
┌─────────────────────────────────────────────────────┐
│         Flutter App (Android/iOS)                    │
│   ┌──────────────────────────────────────────────┐   │
│   │  UI Screens (Login, Feed, Profile, etc)     │   │
│   └──────────────┬───────────────────────────────┘   │
│                  │                                    │
│   ┌──────────────▼───────────────────────────────┐   │
│   │  HTTP Service (Dio) - lib/services/          │   │
│   │  Sends requests to backend                   │   │
│   └──────────────┬───────────────────────────────┘   │
│                  │                                    │
│   ┌──────────────▼───────────────────────────────┐   │
│   │  Riverpod Providers - State Management       │   │
│   │  mongoDBUserProvider, mongoDBPostsProvider   │   │
│   └──────────────┬───────────────────────────────┘   │
└─────────────────┼──────────────────────────────────┘
                  │
                  │ API Calls
                  │ (HTTP/REST)
                  │
┌─────────────────▼──────────────────────────────────┐
│      Node.js + Express Backend                     │
│   ┌────────────────────────────────────────────┐   │
│   │  Routes: /api/auth, /api/users, /api/posts │   │
│   └────────────────┬─────────────────────────────┘   │
│                    │                                 │
│   ┌────────────────▼─────────────────────────────┐   │
│   │  Middleware: CORS, JSON, Validation         │   │
│   └────────────────┬─────────────────────────────┘   │
│                    │                                 │
│   ┌────────────────▼─────────────────────────────┐   │
│   │  MongoDB Models: User, Post, Story           │   │
│   └────────────────┬─────────────────────────────┘   │
└─────────────────┼──────────────────────────────────┘
                  │
                  │ Database
                  │ Operations
                  │
┌─────────────────▼──────────────────────────────────┐
│      MongoDB Atlas (Cloud Database)                │
│   ┌────────────────────────────────────────────┐   │
│   │  Collections:                              │   │
│   │  - users (emails, profiles, followers)     │   │
│   │  - posts (images, captions, likes)         │   │
│   │  - stories (videos, 24h expiry)            │   │
│   └────────────────────────────────────────────┘   │
└────────────────────────────────────────────────────┘
```

---

## 📂 Project File Structure

```
NexMeet3/
│
├── app/  (Node.js Backend)
│   ├── index.js                    ← Main server file
│   ├── package.json                ← Node dependencies
│   ├── .env                        ← MongoDB URL (SECRET!)
│   ├── .env.example                ← Template
│   ├── START_SERVER.bat            ← Run this to start
│   ├── models/
│   │   ├── User.js
│   │   ├── Post.js
│   │   └── Story.js
│   └── routes/
│       ├── auth.routes.js
│       ├── users.routes.js
│       └── posts.routes.js
│
├── nexmeet_flutter/  (Flutter Frontend)
│   ├── lib/
│   │   ├── main.dart
│   │   ├── app.dart
│   │   ├── services/
│   │   │   ├── http_service.dart        ← API client (EDIT THIS!)
│   │   │   ├── auth_service.dart
│   │   │   └── feed_service.dart
│   │   ├── providers/
│   │   │   └── mongodb_providers.dart   ← State management
│   │   ├── core/
│   │   │   └── config/
│   │   │       └── environment.dart
│   │   ├── screens/
│   │   │   ├── mongodb_test_screen.dart ← Test page
│   │   │   └── [other screens]
│   │   └── models/
│   ├── pubspec.yaml                ← Flutter dependencies (EDIT THIS!)
│   └── pubspec.lock
│
├── MONGODB_SETUP.md                ← Detailed setup guide
├── COMPLETE_SETUP_GUIDE.md         ← Full documentation
├── GET_IP.bat                      ← Find your machine IP
└── [Other files]
```

---

## 🔑 Key Files to Edit

### 1️⃣ Backend: `.env` file
```
MONGO_URL=mongodb+srv://username:password@cluster.mongodb.net/nexmeet?retryWrites=true&w=majority
PORT=5000
NODE_ENV=development
```

**Get this from MongoDB Atlas:**
1. Go to https://cloud.mongodb.com
2. Click "Connect"
3. Copy your connection string
4. Add username and password

---

### 2️⃣ Frontend: `lib/services/http_service.dart`
```dart
class ApiConfig {
  static const String baseUrl = 'http://192.168.1.100:5000';  // ← Change this!
}
```

Get your IP from: `GET_IP.bat`

---

### 3️⃣ Frontend: `pubspec.yaml`
Should already have Dio dependency added:
```yaml
dependencies:
  flutter:
    sdk: flutter
  dio: ^5.4.0
  flutter_riverpod: ^2.6.1
```

---

## 🧪 Connection Testing Flowchart

```
Start Flutter App
        │
        ▼
Health Check
        │
     ┌──┴──┐
   ✅    ❌
   │      │
   │   Fix IP address
   │   in http_service.dart
   │      │
   │   Restart app
   │      │
   ▼      ▼
Create Account
        │
     ┌──┴──┐
   ✅    ❌
   │      │
   │   Check MongoDB URL
   │   in .env file
   │      │
   │   Restart backend
   │   (npm start)
   │      │
   ▼      ▼
Check MongoDB Atlas
        │
   Should see new user
   in "users" collection
```

---

## 🐛 Troubleshooting Table

| Error | Cause | Solution |
|-------|-------|----------|
| `Connection refused` | Backend not running | Run `npm start` in app folder |
| `Network timeout` | Wrong IP address | Update baseUrl in http_service.dart |
| `MongoDB connection error` | Invalid URL in .env | Check MongoDB Atlas connection string |
| `CORS error` | Frontend trying wrong origin | CORS already enabled, check IP |
| `User not found` | Email doesn't exist | Create account first |
| `Port 5000 already in use` | Another app using port | Change PORT in .env |

---

## 🚀 Success Checklist

When everything works, you should see:

- [ ] Backend logs show "✅ MongoDB Connected Successfully"
- [ ] Health check returns `{"status": "Server running 🚀"}`
- [ ] Flutter app shows connection success
- [ ] Can create accounts and see them in MongoDB Atlas
- [ ] Can login with existing email
- [ ] No CORS errors in console
- [ ] Data persists in MongoDB

---

## 📞 Quick Commands Reference

```bash
# Get your machine IP
GET_IP.bat

# Start backend server
cd app
npm start

# Install Flutter dependencies
cd nexmeet_flutter
flutter pub get

# Run Flutter app
flutter run

# Check running devices
flutter devices

# Run in release mode (faster)
flutter run --release
```

---

## 🎯 What Happens Behind the Scenes

### When You Create an Account:

1. **Flutter App** → Collects email, username, name
2. **HTTP Service** → Sends POST to `/api/auth/signup`
3. **Express Backend** → Receives request, validates data
4. **Mongoose** → Creates new User document
5. **MongoDB** → Stores user in "users" collection
6. **Backend** → Returns user data with ID
7. **Flutter App** → Updates UI with success message

### When You Fetch Posts:

1. **Flutter App** → Calls `/api/posts?page=1`
2. **Express Backend** → Queries MongoDB for posts
3. **MongoDB** → Returns 10 posts, sorted by date
4. **Backend** → Sends JSON response
5. **Flutter App** → Deserializes and shows in Feed

---

## 🔒 Security Notes

For **Development Only**:
- ✅ CORS allowed from all origins (`"*"`)
- ✅ No authentication required yet
- ✅ MongoDB IP whitelist: `0.0.0.0/0` (open)

For **Production** (later):
- 🔒 Add JWT authentication
- 🔒 Restrict CORS to your domain
- 🔒 Enable MongoDB IP whitelist
- 🔒 Use environment-specific configs
- 🔒 Add input validation and sanitization

---

## 📚 Next Steps

1. ✅ Complete setup above
2. ✅ Test health check
3. ✅ Create and login users
4. **Next:** Build Login/Signup UI screens
5. **Then:** Create Feed with posts from MongoDB
6. **Then:** Add Stories, Reels, Chat features
7. **Finally:** Deploy to production

---

## 💡 Pro Tips

1. **Keep terminal open** while testing - you'll see server logs
2. **Use MongoDB Atlas dashboard** to monitor data in real-time
3. **Test with Postman first** before testing in Flutter
4. **Check console output** (`flutter run -v`) for detailed logs
5. **Enable network logging** in http_service.dart to debug API calls

---

**🎉 You're ready! Start with Step 1 above and follow each step carefully.**

