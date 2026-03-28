# MongoDB Connection Setup Guide for NexMeet

## 🚀 Quick Start

### Backend Setup (Node.js + MongoDB)

#### 1. **Install Dependencies**
```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm install
```

#### 2. **Create .env file** (in the app folder)
```
MONGO_URL=mongodb+srv://username:password@cluster.mongodb.net/nexmeet?retryWrites=true&w=majority
PORT=5000
NODE_ENV=development
```

#### 3. **Start the Backend Server**
```bash
npm start
```

Expected output:
```
✅ MongoDB Connected Successfully
🚀 Server running on http://localhost:5000
```

---

### Flutter App Setup

#### 1. **Update API Base URL**
Edit `lib/services/http_service.dart`:
```dart
// For local testing (Android)
static const String baseUrl = 'http://192.168.1.100:5000';

// For iOS Simulator
static const String baseUrl = 'http://localhost:5000';

// For production
static const String baseUrl = 'https://your-backend-url.com';
```

**Find your local machine IP:**
- Windows: Open Command Prompt and run `ipconfig`
- Look for "IPv4 Address" (usually 192.168.x.x)

#### 2. **Install Flutter Dependencies**
```bash
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter pub get
flutter pub upgrade
```

#### 3. **Run the App**

**For Android Emulator:**
```bash
flutter run
```

**For Android Physical Device:**
```bash
flutter run -d <device-id>
```

**For iOS:**
```bash
flutter run -d <simulator-id>
```

---

## 📡 API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| POST | `/api/auth/signup` | Register new user |
| POST | `/api/auth/login` | Login user |
| GET | `/api/users/:id` | Get user by ID |
| GET | `/api/users/username/:username` | Get user by username |
| PUT | `/api/users/:id` | Update user profile |
| POST | `/api/users/:userId/follow/:followId` | Follow user |
| POST | `/api/users/:userId/unfollow/:followId` | Unfollow user |
| POST | `/api/posts` | Create post |
| GET | `/api/posts` | Get all posts |
| GET | `/api/posts/user/:userId` | Get user's posts |
| POST | `/api/posts/:postId/like/:userId` | Like post |
| POST | `/api/posts/:postId/unlike/:userId` | Unlike post |

---

## 🔧 Backend Structure

```
app/
├── index.js                 # Main server file
├── models/
│   ├── User.js             # User schema
│   ├── Post.js             # Post schema
│   └── Story.js            # Story schema
├── routes/
│   ├── auth.routes.js      # Authentication endpoints
│   ├── users.routes.js     # User management endpoints
│   └── posts.routes.js     # Post management endpoints
├── .env                    # Environment variables
├── package.json
└── node_modules/
```

---

## 📱 Flutter Structure

```
lib/
├── services/
│   ├── http_service.dart   # HTTP client for API calls
│   ├── auth_service.dart   # Firebase authentication
│   └── feed_service.dart   # Feed-related services
├── core/
│   ├── config/
│   │   └── environment.dart # Environment configuration
│   ├── router/
│   │   └── app_router.dart  # Navigation setup
│   └── theme/
│       └── app_theme.dart   # App theming
├── models/               # Data models
├── providers/            # Riverpod providers
├── screens/              # UI screens
└── widgets/              # Reusable widgets
```

---

## 🧪 Testing API Endpoints

### Using Postman

#### 1. **Test Health Check**
```
GET http://localhost:5000/api/health
```

#### 2. **Test Signup**
```
POST http://localhost:5000/api/auth/signup
Content-Type: application/json

{
  "uid": "user123",
  "email": "user@example.com",
  "username": "johndon",
  "phone": "+91-9999999999",
  "fullName": "John Doe"
}
```

#### 3. **Test Login**
```
POST http://localhost:5000/api/auth/login
Content-Type: application/json

{
  "email": "user@example.com"
}
```

#### 4. **Test Get Posts**
```
GET http://localhost:5000/api/posts?page=1&limit=10
```

---

## 🛠️ MongoDB Atlas Setup (Free Tier)

1. Go to [https://www.mongodb.com/cloud/atlas](https://www.mongodb.com/cloud/atlas)
2. Sign up for free account
3. Create a new project and cluster
4. Get your connection string
5. Add connection string to `.env` file

**Example MongoDB URL:**
```
mongodb+srv://user:password@cluster0.abc123.mongodb.net/nexmeet?retryWrites=true&w=majority
```

---

## ⚠️ Common Issues & Solutions

### Issue 1: Connection Refused
**Problem:** `Error: connect ECONNREFUSED 127.0.0.1:5000`

**Solution:**
- Ensure backend server is running
- Check if port 5000 is not used by another app
- Update API base URL with correct IP address

### Issue 2: CORS Error
**Problem:** `Access to XMLHttpRequest blocked by CORS policy`

**Solution:**
- CORS is already enabled in `index.js`
- Ensure frontend URL is allowed in backend

### Issue 3: MongoDB Connection Error
**Problem:** `MongoNetworkError: connect ECONNREFUSED`

**Solution:**
- Verify `MONGO_URL` in `.env` is correct
- Check internet connection
- Ensure MongoDB Atlas cluster is active

### Issue 4: Flutter App Can't Reach Backend
**Problem:** `Network timeout` or `Connection refused`

**Solution:**
- Get your machine IP: `ipconfig` in Windows
- Update `baseUrl` in `http_service.dart` with correct IP
- Make sure backend is running
- Disable firewall temporarily for testing

---

## 🎯 Next Steps

1. ✅ Backend is running
2. ✅ Flutter HTTP Service is configured
3. Next: Create Login Screen UI and integrate MongoDB authentication
4. Then: Build Feed, Posts, Stories features

---

## 📞 Support

For issues, check:
- Backend logs in terminal
- Flutter console output (`flutter run -v`)
- MongoDB Atlas dashboard for database status

