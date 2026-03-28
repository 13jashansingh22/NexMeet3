 # NexMeet Server Deployment Guide

## 🚀 Firebase Backend Setup

### Step 1: Install Firebase CLI
```bash
npm install -g firebase-tools
```

### Step 2: Login to Firebase
```bash
firebase login
```

### Step 3: Initialize Firebase Project
```bash
firebase init
```
Select:
- ✅ Realtime Database
- ✅ Functions
- ✅ Emulators

### Step 4: Deploy Database Rules
```bash
firebase deploy --only database
```

### Step 5: Deploy Cloud Functions
```bash
cd functions
npm install
cd ..
firebase deploy --only functions
```

---

## 📊 Database Structure

```
NexMeet Database
├── /users/{uid}
│   ├── email: string
│   ├── name: string
│   └── createdAt: timestamp
│
├── /aiStatuses/{uid}/{statusId}
│   ├── text: string
│   ├── prompt: string
│   ├── createdAt: timestamp
│   ├── likes: number
│   └── views: number
│
├── /tips/{tipId}
│   ├── tipper: email
│   ├── creator: uid
│   ├── amount: number (₹)
│   ├── timestamp: timestamp
│   └── transactionId: string
│
├── /earnings/{uid}
│   ├── totalEarnings: number
│   ├── pendingEarnings: number
│   ├── withdrawnEarnings: number
│   └── lastUpdated: timestamp
│
└── /earning_breakdown/{uid}
    ├── fromLikes: number
    ├── fromViews: number
    ├── fromTips: number
    └── updatedAt: timestamp
```

---

## ☁️ Cloud Functions Overview

### 1. **processTipEarnings** (Trigger: `/tips/{tipId}`)
- Auto-calculates creator earnings when tip received
- Updates total + pending earnings
- Updates earnings breakdown
- Real-time processing

### 2. **calculateLikeEarnings** (Trigger: Daily 24h)
- Runs every 24 hours
- Earning rate: ₹0.05 per like
- Calculates all users' like-based earnings
- Updates earnings breakdown

### 3. **calculateViewEarnings** (Trigger: Daily 24h)
- Runs every 24 hours
- Earning rate: ₹0.01 per 10 views
- Calculates all users' view-based earnings
- Updates earnings breakdown

### 4. **createUserProfile** (Trigger: Auth user.onCreate)
- Runs when new user signs up
- Creates profile in `/users/{uid}`
- Stores email + name + timestamps

### 5. **initializeEarnings** (Trigger: Auth user.onCreate)
- Runs when new user signs up
- Creates earnings record in `/earnings/{uid}`
- Initializes to 0 earnings

### 6. **deleteUserData** (Trigger: Auth user.onDelete)
- Runs when user deletes account
- Removes all user data from DB
- Cleans up statuses, earnings, tips

### 7. **getUserEarnings** (HTTPS API)
- Called from app: `getUserEarnings()`
- Returns user's current earnings
- Auth required: user must be signed in

### 8. **getTrendingTopics** (HTTPS API)
- Called from app: `getTrendingTopics()`
- Analyzes all prompts for trending words
- Returns top 10 trending topics

---

## 🔐 Security Rules Features

✅ **User Authentication Required** for all sensitive operations
✅ **Data Validation** on emails, amounts, text lengths
✅ **Read Permissions** - Users can only read their own earnings
✅ **Write Permissions** - Only users can write their own data
✅ **Earnings Protection** - Server-only updates (no client writes)
✅ **Amount Limits** - Tips capped at ₹100,000
✅ **Type Validation** - Numbers, strings, timestamps validated

---

## 🧪 Testing with Emulator

```bash
firebase emulators:start
```

Access UI at: `http://127.0.0.1:4000`

---

## 📱 How to Call Cloud Functions from App

### Example: Get User Earnings
```kotlin
val functions = FirebaseFunctions.getInstance()
functions.getHttpsCallable("getUserEarnings")
    .call()
    .addOnSuccessListener { result ->
        val earnings = result.data as Map<String, Any>
        val total = earnings["totalEarnings"] as Double
    }
    .addOnFailureListener { e ->
        Log.e("CloudFunction", "Error: ${e.message}")
    }
```

### Example: Get Trending Topics
```kotlin
val functions = FirebaseFunctions.getInstance()
functions.getHttpsCallable("getTrendingTopics")
    .call()
    .addOnSuccessListener { result ->
        val topics = result.data as List<Map<String, Any>>
        // Use trending topics
    }
```

---

## 📈 Earnings System Flow

```
User A sends ₹50 tip to User B
        ↓
processTipEarnings() fires
        ↓
User B's earnings updated:
  - totalEarnings += ₹50
  - pendingEarnings += ₹50
  - fromTips += ₹50
        ↓
Every 24 hours:
  - calculateLikeEarnings() runs
  - calculateViewEarnings() runs
  - Updates all users' earnings
```

---

## 🛠️ Troubleshooting

### Functions not deploying?
```bash
firebase deploy --only functions --debug
```

### Check function logs:
```bash
firebase functions:log --limit 50
```

### Test locally:
```bash
firebase emulators:start
```

---

## 🎯 Next Steps

1. ✅ Set Firebase Project ID in `firebase.json`
2. ✅ Deploy database rules: `firebase deploy --only database`
3. ✅ Deploy functions: `firebase deploy --only functions`
4. ✅ Update app to call Cloud Functions for advanced queries
5. ✅ Monitor functions logs in Firebase Console

**Server is now production-ready!** 🚀

