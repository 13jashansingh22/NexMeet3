# 🎯 NexMeet MongoDB Integration - Quick Reference Card

## ⚡ 5-Step Setup (Print This!)

```
┌────────────────────────────────────────────────────┐
│  STEP 1: INSTALL BACKEND PACKAGES                 │
├────────────────────────────────────────────────────┤
│  cd C:\Users\13jas\StudioProjects\NexMeet3\app    │
│  npm install                                       │
│                                                     │
│  ✅ When complete, you'll have node_modules/      │
└────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────┐
│  STEP 2: CREATE & CONFIGURE .env FILE             │
├────────────────────────────────────────────────────┤
│  copy .env.example .env                            │
│  notepad .env                                      │
│                                                     │
│  Add this line:                                    │
│  MONGO_URL=mongodb+srv://user:pass@cluster...     │
│  PORT=5000                                         │
│                                                     │
│  ✅ Save the file                                  │
└────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────┐
│  STEP 3: START BACKEND SERVER                     │
├────────────────────────────────────────────────────┤
│  npm start                                         │
│                                                     │
│  ✅ Look for message:                              │
│     "✅ MongoDB Connected Successfully"            │
│     "🚀 Server running on http://localhost:5000"  │
│                                                     │
│  ℹ️  Keep this terminal OPEN                       │
└────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────┐
│  STEP 4: GET YOUR IP & CONFIGURE FLUTTER          │
├────────────────────────────────────────────────────┤
│  Run: GET_IP.bat                                   │
│  Note your IPv4 Address (e.g., 192.168.1.100)    │
│                                                     │
│  Edit: nexmeet_flutter/lib/services/              │
│        http_service.dart                           │
│                                                     │
│  Change:                                           │
│  static const String baseUrl =                    │
│    'http://192.168.1.100:5000';                   │
│                                                     │
│  ✅ Use YOUR IP from GET_IP.bat                    │
└────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────┐
│  STEP 5: RUN FLUTTER APP (New Terminal)           │
├────────────────────────────────────────────────────┤
│  cd nexmeet_flutter                                │
│  flutter pub get                                   │
│  flutter run                                       │
│                                                     │
│  ✅ App runs! Try health check in app              │
└────────────────────────────────────────────────────┘
```

---

## 📊 What You Have Now

```
┌─────────────────────────────────────────┐
│   BACKEND (Node.js + MongoDB)           │
├─────────────────────────────────────────┤
│   ✅ Server running on port 5000        │
│   ✅ MongoDB connected & ready          │
│   ✅ 13 API endpoints                   │
│   ✅ User authentication                │
│   ✅ Post management                    │
│   ✅ Follow system                      │
│   ✅ Error handling & logs              │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│   FRONTEND (Flutter)                    │
├─────────────────────────────────────────┤
│   ✅ HTTP client configured (Dio)       │
│   ✅ State management ready (Riverpod)  │
│   ✅ API integration done               │
│   ✅ MongoDB test screen                │
│   ✅ Error handling & validation        │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│   DATABASE (MongoDB Atlas)              │
├─────────────────────────────────────────┤
│   ✅ Cloud storage (512MB free)         │
│   ✅ User collection ready              │
│   ✅ Post collection ready              │
│   ✅ Story collection ready             │
│   ✅ Auto-backup enabled                │
└─────────────────────────────────────────┘
```

---

## 🔗 API Endpoints (13 Total)

```
AUTHENTICATION
  POST /api/auth/signup        → Create account
  POST /api/auth/login         → Login user

USERS
  GET /api/users/:id           → Get user by ID
  GET /api/users/username/:u   → Get by username
  PUT /api/users/:id           → Update profile
  POST /api/users/:uid/follow/:fid     → Follow
  POST /api/users/:uid/unfollow/:fid   → Unfollow

POSTS
  POST /api/posts              → Create post
  GET /api/posts               → Get all (paginated)
  GET /api/posts/user/:uid     → Get user's posts
  POST /api/posts/:pid/like/:uid        → Like
  POST /api/posts/:pid/unlike/:uid      → Unlike

HEALTH
  GET /api/health              → Server status
```

---

## 🚨 If Something Goes Wrong

```
Error: Connection Refused
  → Backend not running
  → Fix: npm start in app folder

Error: Network Timeout
  → Wrong IP address
  → Fix: Update baseUrl in http_service.dart

Error: MongoDB Error
  → Wrong connection string
  → Fix: Check .env file MONGO_URL

Error: CORS Error
  → Already fixed in code
  → Usually IP address issue
  → Fix: Verify IP is correct

Error: Port 5000 in Use
  → Another app using port
  → Fix: Change PORT in .env

App Won't Start
  → Dependencies not installed
  → Fix: flutter clean && flutter pub get

More Issues?
  → See: TROUBLESHOOTING.md
```

---

## 📁 Key Files to Know

```
BACKEND:
  app/index.js              ← Main server file
  app/.env                  ← Your MongoDB URL (KEEP SECRET!)
  app/models/*.js           ← Database schemas
  app/routes/*.js           ← API endpoints

FRONTEND:
  nexmeet_flutter/lib/services/http_service.dart
    ↑ EDIT THIS: Change baseUrl to your IP
  
  nexmeet_flutter/lib/providers/mongodb_providers.dart
    ↑ State management & API calls

  nexmeet_flutter/lib/screens/mongodb_test_screen.dart
    ↑ Test page (great for learning)

CONFIGURATION:
  nexmeet_flutter/pubspec.yaml
    ↑ Check Dio dependency is there

DOCUMENTATION:
  START_HERE.md             ← Begin here!
  QUICK_START.md            ← 5-step guide
  API_TESTING_GUIDE.md      ← All API examples
  TROUBLESHOOTING.md        ← Fix errors
```

---

## 💾 MongoDB Data Location

```
MongoDB Atlas Dashboard
  │
  ├─ Collections
  │   ├─ users (stores account data)
  │   ├─ posts (stores posts & likes)
  │   └─ stories (stores stories)
  │
  ├─ Backups (automatic)
  │
  └─ Monitoring (real-time stats)

How to Access:
  1. Go to: https://cloud.mongodb.com
  2. Login
  3. Click: Your Cluster
  4. Click: "Browse Collections"
  5. See: All your data!
```

---

## ⚙️ Important Settings

```
Backend Port:
  Location: app/.env
  Default: PORT=5000
  Change if: Port already in use

Database URL:
  Location: app/.env
  Format: mongodb+srv://user:pass@cluster...
  From: MongoDB Atlas → Connect

Flutter IP:
  Location: lib/services/http_service.dart
  Must match: Your machine IP from GET_IP.bat
  Don't use: 127.0.0.1 for emulator/device

Firebase:
  Status: Optional (using MongoDB instead)
  Can add: Later if needed
  Not needed: For current setup
```

---

## 📈 Testing Progression

```
1. Health Check ✅
   → Verify server is running
   → Run: GET http://localhost:5000/api/health

2. Create User ✅
   → Verify database connection
   → POST with email & username
   → Check: User appears in MongoDB

3. Login ✅
   → Verify authentication
   → POST with email
   → Check: Returns user data

4. Create Post ✅
   → Verify post creation
   → POST with userId & caption
   → Check: Post in database

5. Like Post ✅
   → Verify interactions
   → POST with postId & userId
   → Check: Like counted

6. Full Integration ✅
   → Everything working together!
   → Ready to build features!
```

---

## 🎯 Typical First Session

```
Time    Activity                    Status
─────────────────────────────────────────
00:00   Start                       📍 You are here
00:05   Read setup guide            📖
00:10   Install npm packages        ⌚
00:15   Create .env file            ✏️
00:20   Start backend               🚀
00:22   Get IP address              🔍
00:25   Update Flutter config       📱
00:28   Install Flutter deps        ⌚
00:33   Run Flutter app             ▶️
00:38   Test health check           ✅
00:40   Create test account         👤
00:42   Verify in MongoDB            💾
00:44   All tests passing!          🎉
```

---

## 🔐 Security Reminders

```
⚠️  NEVER:
  • Commit .env file to GitHub
  • Share MongoDB URL publicly
  • Use weak passwords
  • Enable CORS for all in production

✅ ALWAYS:
  • Keep .env file locally
  • Use strong passwords
  • Add IP whitelist in production
  • Update dependencies regularly
  • Enable MongoDB backups
```

---

## 📞 Quick Help Commands

```
Check Node.js:
  node --version
  npm --version

Check Flutter:
  flutter --version
  flutter devices

View Logs:
  flutter run -v

Find IP:
  GET_IP.bat

Start Backend:
  npm start

Start Flutter:
  flutter run

Clean Build:
  flutter clean
  flutter pub get

Kill Process (if stuck):
  taskkill /PID <id> /F
```

---

## 🎓 Vocabulary

```
MongoDB    = Cloud database (stores data)
Express    = Server framework
Node.js    = JavaScript runtime
Riverpod   = State management (Flutter)
Dio        = HTTP client (Flutter)
API        = Endpoints to communicate
CORS       = Cross-Origin Resource Sharing
JWT        = Authentication token (future)
```

---

## 📚 Documentation Files

```
✅ START_HERE.md           (this file - READ FIRST!)
✅ QUICK_START.md          (5-step setup)
✅ COMPLETE_SETUP.md       (full details)
✅ MONGODB_SETUP.md        (database config)
✅ API_TESTING_GUIDE.md    (all endpoints)
✅ TROUBLESHOOTING.md      (fix errors)
✅ ROADMAP.md              (visual guides)
✅ README_DOCS.md          (navigation)
```

---

## ✨ Success Criteria

```
Backend ✅
  □ npm start shows success
  □ No connection errors
  □ Listening on port 5000

Frontend ✅
  □ App runs without crash
  □ IP updated correctly
  □ Dependencies installed

Connection ✅
  □ Health check passes
  □ API responds
  □ No CORS errors

Data ✅
  □ Can create account
  □ User in MongoDB
  □ Can login
  □ Can create posts

Ready to Build ✅
  □ All above pass
  □ No errors in console
  □ Data persists
```

---

## 🚀 Next After Setup

1. Read QUICK_START.md
2. Complete 5 steps
3. Test health check
4. Create account
5. Test all APIs (API_TESTING_GUIDE.md)
6. **Then build features!**

---

## 💡 Pro Tips

- 📖 Keep docs open while working
- 🖥️  Use two terminals (one for backend, one for frontend)
- 🔗 Keep backend running while developing
- 🐛 Use `flutter run -v` for debugging
- 📊 Monitor MongoDB Atlas dashboard
- 💾 Test API with Postman first
- 🚀 Deploy early and often

---

**Status: ✅ READY TO USE**

**Next Step: Open QUICK_START.md and begin!**

---

Print this card for quick reference during setup! 🖨️

