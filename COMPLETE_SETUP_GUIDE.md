# 🚀 NexMeet - MongoDB Connection Complete Setup

## ✅ What We've Set Up

### Backend (Node.js + Express + MongoDB)
- ✅ Express server with CORS enabled
- ✅ MongoDB models (User, Post, Story)
- ✅ Authentication routes (signup, login)
- ✅ User management routes (profile, follow, unfollow)
- ✅ Post management routes (create, read, like)
- ✅ Health check endpoint

### Frontend (Flutter + Riverpod)
- ✅ HTTP service with Dio for API calls
- ✅ Riverpod providers for state management
- ✅ User model and Post model
- ✅ Environment configuration
- ✅ Error handling

---

## 🎯 Step-by-Step Connection Guide

### STEP 1: Setup Backend Server

```bash
# 1. Navigate to backend folder
cd C:\Users\13jas\StudioProjects\NexMeet3\app

# 2. Install dependencies
npm install

# 3. Create .env file (copy from .env.example)
# Edit .env with your MongoDB URL
copy .env.example .env

# 4. Edit .env and add your MongoDB connection:
# MONGO_URL=mongodb+srv://YOUR_USERNAME:YOUR_PASSWORD@cluster.mongodb.net/nexmeet?retryWrites=true&w=majority
```

**Edit the `.env` file:**
```
MONGO_URL=mongodb+srv://username:password@cluster.mongodb.net/nexmeet?retryWrites=true&w=majority
PORT=5000
NODE_ENV=development
JWT_SECRET=your_secret_key
CORS_ORIGIN=*
```

**Start the server:**
```bash
npm start
```

Expected output:
```
✅ MongoDB Connected Successfully
🚀 Server running on http://localhost:5000
```

---

### STEP 2: Get Your Machine IP Address

**For Android Emulator (most common):**

Open Command Prompt and type:
```cmd
ipconfig
```

Look for "IPv4 Address" - usually `192.168.x.x`

Example: `192.168.1.100`

---

### STEP 3: Update Flutter Configuration

Edit `lib/services/http_service.dart`:

```dart
class ApiConfig {
  // Use YOUR machine IP from ipconfig
  static const String baseUrl = 'http://192.168.1.100:5000';
  
  // Or for iOS Simulator:
  // static const String baseUrl = 'http://localhost:5000';
  
  // Or for Production:
  // static const String baseUrl = 'https://your-backend-url.com';
  
  // Rest of the code...
}
```

---

### STEP 4: Install Flutter Dependencies

```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter

# Get dependencies
flutter pub get

# Upgrade to latest versions
flutter pub upgrade
```

---

### STEP 5: Run Flutter App

**Check connected devices:**
```bash
flutter devices
```

**Run on Android Emulator:**
```bash
flutter run
```

**Run on specific device:**
```bash
flutter run -d emulator-5554
```

**Run in release mode (faster):**
```bash
flutter run --release
```

---

## 🧪 Test the Connection

### Method 1: Using Flutter App
1. Run the app on Android/iOS
2. The app will automatically test the connection
3. Check console for "✅ Health check: Server running 🚀"

### Method 2: Using Postman (Desktop App)

**Test 1: Health Check**
```
GET http://localhost:5000/api/health

Response should be:
{
  "status": "Server running 🚀",
  "timestamp": "2024-03-21T10:30:45.123Z"
}
```

**Test 2: Create User**
```
POST http://localhost:5000/api/auth/signup
Content-Type: application/json

{
  "uid": "user123",
  "email": "test@example.com",
  "username": "testuser",
  "fullName": "Test User",
  "phone": "+91-9999999999"
}

Response should be:
{
  "message": "User created successfully",
  "user": {
    "_id": "...",
    "uid": "user123",
    "email": "test@example.com",
    "username": "testuser",
    ...
  }
}
```

**Test 3: Login**
```
POST http://localhost:5000/api/auth/login
Content-Type: application/json

{
  "email": "test@example.com"
}
```

---

## 🗂️ Project Structure

```
NexMeet3/
├── app/                    # Backend (Node.js)
│   ├── index.js           # Main server
│   ├── models/
│   │   ├── User.js
│   │   ├── Post.js
│   │   └── Story.js
│   ├── routes/
│   │   ├── auth.routes.js
│   │   ├── users.routes.js
│   │   └── posts.routes.js
│   ├── .env               # Environment variables
│   ├── .env.example       # Template
│   ├── package.json
│   └── node_modules/
│
├── nexmeet_flutter/       # Frontend (Flutter)
│   ├── lib/
│   │   ├── main.dart
│   │   ├── app.dart
│   │   ├── services/
│   │   │   └── http_service.dart
│   │   ├── providers/
│   │   │   └── mongodb_providers.dart
│   │   ├── core/
│   │   │   └── config/
│   │   │       └── environment.dart
│   │   ├── screens/
│   │   ├── models/
│   │   └── widgets/
│   ├── pubspec.yaml
│   └── pubspec.lock
│
└── MONGODB_SETUP.md       # Setup documentation
```

---

## 🔌 API Endpoints Reference

### Authentication
| Method | Endpoint | Body | Response |
|--------|----------|------|----------|
| POST | `/api/auth/signup` | `{uid, email, username, phone?, fullName?}` | `{message, user}` |
| POST | `/api/auth/login` | `{email}` | `{message, user}` |

### Users
| Method | Endpoint | Body | Response |
|--------|----------|------|----------|
| GET | `/api/users/:id` | - | `{user}` |
| GET | `/api/users/username/:username` | - | `{user}` |
| PUT | `/api/users/:id` | `{fullName?, bio?, profileImage?, website?, isPrivate?}` | `{message, user}` |
| POST | `/api/users/:userId/follow/:followId` | - | `{message}` |
| POST | `/api/users/:userId/unfollow/:followId` | - | `{message}` |

### Posts
| Method | Endpoint | Body | Response |
|--------|----------|------|----------|
| POST | `/api/posts` | `{userId, caption?, images[], location?, hashtags[]}` | `{message, post}` |
| GET | `/api/posts?page=1&limit=10` | - | `{posts, pagination}` |
| GET | `/api/posts/user/:userId` | - | `{posts}` |
| POST | `/api/posts/:postId/like/:userId` | - | `{message}` |
| POST | `/api/posts/:postId/unlike/:userId` | - | `{message}` |

---

## ⚠️ Common Issues & Solutions

### Issue: "Connection refused" or "Network error"

**Check:**
1. Backend server is running: `npm start` in the app folder
2. Correct IP address in `http_service.dart`
3. Firebase rules (if using Firestore)

**Fix:**
```dart
// Make sure this is YOUR machine IP
static const String baseUrl = 'http://192.168.1.100:5000';
```

---

### Issue: "MongoDB Connection Error"

**Check:**
1. `.env` file exists in app folder
2. `MONGO_URL` is correct
3. Internet connection is active

**Fix:**
```bash
# Verify MongoDB URL
# Test it in MongoDB Atlas dashboard
# Add IP whitelist: 0.0.0.0/0 (for development)
```

---

### Issue: "CORS Error" in Flutter

**This is already fixed** - CORS is enabled in `index.js`:
```javascript
app.use(cors({
  origin: "*",
  methods: ["GET", "POST", "PUT", "DELETE", "PATCH"],
  credentials: true
}));
```

---

### Issue: "DioException: Connection timeout"

**Solution:**
1. Verify backend is running
2. Check firewall is not blocking port 5000
3. Increase timeout in `http_service.dart`:
```dart
connectTimeout: const Duration(seconds: 30),
receiveTimeout: const Duration(seconds: 30),
```

---

## 🚀 Next Steps

1. ✅ Backend setup with MongoDB
2. ✅ Flutter HTTP service configuration
3. ✅ Test API endpoints
4. **Next:** Create Login/Signup screens with MongoDB integration
5. **Then:** Build Feed with MongoDB data
6. **Then:** Add Story, Reels, Chat features

---

## 📦 MongoDB Atlas Free Tier Limits

- 512 MB storage (free tier)
- No auto-backup
- Shared cluster

**For production, upgrade to:**
- Dedicated cluster (paid)
- Full backup and restore
- 99.99% uptime SLA

---

## 💾 Backup & Export

Export data from MongoDB Atlas:
1. Go to MongoDB Atlas dashboard
2. Click "Database" → "Browse Collections"
3. Click "⋮" → "Export Collection"
4. Choose format (JSON/CSV)

---

## 🔒 Security Checklist

- [ ] Change `CORS_ORIGIN` in production
- [ ] Use strong JWT secret
- [ ] Enable MongoDB IP whitelist
- [ ] Add input validation
- [ ] Rate limiting on endpoints
- [ ] Encrypt sensitive data
- [ ] Use HTTPS in production

---

## 📞 Troubleshooting Checklist

- [ ] Backend running on port 5000
- [ ] `.env` file created with MongoDB URL
- [ ] Flutter IP address matches machine IP
- [ ] No firewall blocking port 5000
- [ ] MongoDB Atlas cluster is active
- [ ] Internet connection is stable
- [ ] Dio package is installed (`flutter pub get`)

---

## ✨ Success Indicators

When everything is working:
1. ✅ `npm start` shows "✅ MongoDB Connected"
2. ✅ Health check returns success
3. ✅ Can create users in MongoDB
4. ✅ Flutter app connects to backend
5. ✅ No CORS errors
6. ✅ Data persists in MongoDB

---

**Happy coding! 🎉**

For more help, check the MongoDB documentation: https://docs.mongodb.com/

