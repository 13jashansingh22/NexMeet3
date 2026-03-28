# 📡 NexMeet API Testing Guide

## 🔧 Tools You Can Use

### Option 1: Postman (Recommended for beginners)
- Download: https://www.postman.com/downloads/
- Free, user-friendly, easy to test APIs

### Option 2: cURL (Terminal/Command Line)
- Built-in on Mac/Linux
- On Windows: PowerShell
- More advanced

### Option 3: Flutter App (In-app Testing)
- MongoDB Test Screen
- Real-time testing
- Best for development

---

## 📋 Complete API Reference

### 1. Health Check (Test if server is running)

**Endpoint:**
```
GET http://localhost:5000/api/health
```

**Using cURL:**
```bash
curl http://localhost:5000/api/health
```

**Expected Response:**
```json
{
  "status": "Server running 🚀",
  "timestamp": "2024-03-21T10:30:45.123Z"
}
```

---

### 2. User Signup (Create Account)

**Endpoint:**
```
POST http://localhost:5000/api/auth/signup
```

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "uid": "user123",
  "email": "john@example.com",
  "username": "johndoe",
  "phone": "+91-9999999999",
  "fullName": "John Doe"
}
```

**Using cURL:**
```bash
curl -X POST http://localhost:5000/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "uid": "user123",
    "email": "john@example.com",
    "username": "johndoe",
    "fullName": "John Doe"
  }'
```

**Postman Steps:**
1. Method: `POST`
2. URL: `http://localhost:5000/api/auth/signup`
3. Go to "Body" tab
4. Select "raw" and "JSON"
5. Paste the request body above
6. Click "Send"

**Expected Response:**
```json
{
  "message": "User created successfully",
  "user": {
    "_id": "507f1f77bcf86cd799439011",
    "uid": "user123",
    "email": "john@example.com",
    "username": "johndoe",
    "fullName": "John Doe",
    "followers": [],
    "following": [],
    "verified": false,
    "isPrivate": false,
    "createdAt": "2024-03-21T10:30:45.123Z"
  }
}
```

---

### 3. User Login (Get existing user)

**Endpoint:**
```
POST http://localhost:5000/api/auth/login
```

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com"
}
```

**Using cURL:**
```bash
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "john@example.com"}'
```

**Expected Response:**
```json
{
  "message": "Login successful",
  "user": {
    "_id": "507f1f77bcf86cd799439011",
    "uid": "user123",
    "email": "john@example.com",
    "username": "johndoe",
    "fullName": "John Doe",
    "followers": [],
    "following": [],
    "verified": false
  }
}
```

---

### 4. Get User by ID

**Endpoint:**
```
GET http://localhost:5000/api/users/507f1f77bcf86cd799439011
```

**Replace `507f1f77bcf86cd799439011` with actual user ID from signup response**

**Using cURL:**
```bash
curl http://localhost:5000/api/users/507f1f77bcf86cd799439011
```

**Expected Response:**
```json
{
  "user": {
    "_id": "507f1f77bcf86cd799439011",
    "username": "johndoe",
    "email": "john@example.com",
    "followers": [],
    "following": [],
    ...
  }
}
```

---

### 5. Get User by Username

**Endpoint:**
```
GET http://localhost:5000/api/users/username/johndoe
```

**Using cURL:**
```bash
curl http://localhost:5000/api/users/username/johndoe
```

---

### 6. Update User Profile

**Endpoint:**
```
PUT http://localhost:5000/api/users/507f1f77bcf86cd799439011
```

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe Updated",
  "bio": "📸 Photography lover | 🚀 Tech enthusiast",
  "website": "https://example.com",
  "isPrivate": false,
  "profileImage": "https://example.com/image.jpg"
}
```

**Using cURL:**
```bash
curl -X PUT http://localhost:5000/api/users/507f1f77bcf86cd799439011 \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe Updated",
    "bio": "📸 Photography lover",
    "website": "https://example.com"
  }'
```

---

### 7. Follow User

**Endpoint:**
```
POST http://localhost:5000/api/users/USER_ID_1/follow/USER_ID_2
```

**Replace:**
- `USER_ID_1` = Your user ID
- `USER_ID_2` = User you want to follow

**Example:**
```
POST http://localhost:5000/api/users/507f1f77bcf86cd799439011/follow/507f1f77bcf86cd799439012
```

**Expected Response:**
```json
{
  "message": "Followed successfully"
}
```

---

### 8. Unfollow User

**Endpoint:**
```
POST http://localhost:5000/api/users/USER_ID_1/unfollow/USER_ID_2
```

---

### 9. Create Post

**Endpoint:**
```
POST http://localhost:5000/api/posts
```

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": "507f1f77bcf86cd799439011",
  "caption": "Beautiful sunset! 🌅 #photography #nature",
  "images": [
    "https://example.com/image1.jpg",
    "https://example.com/image2.jpg"
  ],
  "location": "Maldives",
  "hashtags": ["photography", "nature", "sunset"]
}
```

**Using cURL:**
```bash
curl -X POST http://localhost:5000/api/posts \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "507f1f77bcf86cd799439011",
    "caption": "Beautiful sunset! 🌅",
    "images": ["https://example.com/image.jpg"],
    "hashtags": ["photography", "sunset"]
  }'
```

**Expected Response:**
```json
{
  "message": "Post created successfully",
  "post": {
    "_id": "507f1f77bcf86cd799439050",
    "userId": "507f1f77bcf86cd799439011",
    "caption": "Beautiful sunset! 🌅 #photography #nature",
    "images": ["https://example.com/image1.jpg"],
    "likes": [],
    "comments": [],
    "createdAt": "2024-03-21T10:30:45.123Z"
  }
}
```

---

### 10. Get All Posts (with Pagination)

**Endpoint:**
```
GET http://localhost:5000/api/posts?page=1&limit=10
```

**Parameters:**
- `page` = Page number (default: 1)
- `limit` = Posts per page (default: 10)

**Using cURL:**
```bash
curl "http://localhost:5000/api/posts?page=1&limit=10"
```

**Expected Response:**
```json
{
  "posts": [
    {
      "_id": "507f1f77bcf86cd799439050",
      "userId": "507f1f77bcf86cd799439011",
      "caption": "Beautiful sunset!",
      "images": ["url1", "url2"],
      "likes": [],
      "comments": [],
      "createdAt": "2024-03-21T10:30:45.123Z"
    }
  ],
  "pagination": {
    "total": 45,
    "page": 1,
    "pages": 5
  }
}
```

---

### 11. Get User's Posts

**Endpoint:**
```
GET http://localhost:5000/api/posts/user/507f1f77bcf86cd799439011
```

**Using cURL:**
```bash
curl http://localhost:5000/api/posts/user/507f1f77bcf86cd799439011
```

---

### 12. Like Post

**Endpoint:**
```
POST http://localhost:5000/api/posts/POST_ID/like/USER_ID
```

**Example:**
```
POST http://localhost:5000/api/posts/507f1f77bcf86cd799439050/like/507f1f77bcf86cd799439011
```

**Expected Response:**
```json
{
  "message": "Post liked"
}
```

---

### 13. Unlike Post

**Endpoint:**
```
POST http://localhost:5000/api/posts/POST_ID/unlike/USER_ID
```

---

## 🧪 Testing Workflow

### Test Sequence:

```
1. Health Check ✅
   ├─ Server responding?
   │
2. Create User (Signup) ✅
   ├─ Account created?
   ├─ Got user ID?
   │
3. Login User ✅
   ├─ Can login with email?
   │
4. Get User Info ✅
   ├─ Can fetch user details?
   │
5. Update Profile ✅
   ├─ Profile updated?
   │
6. Create Post ✅
   ├─ Post created?
   ├─ Images saved?
   │
7. Get Posts ✅
   ├─ Posts loading?
   │
8. Like Post ✅
   ├─ Like counted?
   │
9. Follow User ✅
   ├─ Following updated?
```

---

## 🐛 Error Codes & Solutions

| Code | Error | Solution |
|------|-------|----------|
| 200 | ✅ OK | Request successful |
| 201 | ✅ Created | Resource created successfully |
| 400 | ❌ Bad Request | Check request body format |
| 404 | ❌ Not Found | Resource doesn't exist |
| 500 | ❌ Server Error | Backend crashed, check logs |
| ECONNREFUSED | ❌ Connection Error | Backend not running |
| ETIMEDOUT | ❌ Timeout | Network issue or wrong IP |

---

## 💡 Testing Tips

1. **Always test Health Check first** - makes sure server is responding
2. **Save user IDs** - you'll need them for other tests
3. **Use Postman Collections** - group related requests
4. **Check Console Logs** - backend logs show what's happening
5. **Use MongoDB Atlas** - visually check if data was saved

---

## 📊 Postman Collection (JSON)

Save this as `NexMeet.postman_collection.json` and import into Postman:

```json
{
  "info": {
    "name": "NexMeet API",
    "version": "1.0"
  },
  "item": [
    {
      "name": "Health Check",
      "request": {
        "method": "GET",
        "url": "http://localhost:5000/api/health"
      }
    },
    {
      "name": "Signup",
      "request": {
        "method": "POST",
        "url": "http://localhost:5000/api/auth/signup",
        "body": {
          "mode": "raw",
          "raw": "{\"uid\": \"test\", \"email\": \"test@example.com\", \"username\": \"testuser\", \"fullName\": \"Test\"}"
        }
      }
    },
    {
      "name": "Login",
      "request": {
        "method": "POST",
        "url": "http://localhost:5000/api/auth/login",
        "body": {
          "mode": "raw",
          "raw": "{\"email\": \"test@example.com\"}"
        }
      }
    }
  ]
}
```

---

## 🎯 MongoDB Data Verification

After testing APIs, verify data in MongoDB Atlas:

1. Go to https://cloud.mongodb.com
2. Click your cluster → "Browse Collections"
3. Check these collections:
   - **users** - should see created users
   - **posts** - should see created posts
   - **stories** - will have stories later

---

**✅ All tests passing? You're ready to build UI screens!**

