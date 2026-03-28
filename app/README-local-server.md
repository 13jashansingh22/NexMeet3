# NexMeet Local Server (No MongoDB Required)

Use this when MongoDB is unavailable. It stores data in `local-db.json`.

## Start local server

```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm start
```

## Start Mongo backend (Step 1 foundation)

Use this for scalable API + Socket.io bootstrap.

```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
copy .env.example .env
# Update MONGO_URL and JWT_SECRET in .env
npm install
npm run start:mongo
```

Versioned API check:

```powershell
curl.exe -s http://localhost:5000/api/v1/status
```

Step 2 auth checks (Mongo mode):

```powershell
curl.exe -X POST http://localhost:5000/api/v1/auth/signup -H "Content-Type: application/json" -d "{\"email\":\"demo@nexmeet.com\",\"username\":\"demo_user\",\"password\":\"password123\",\"fullName\":\"Demo User\"}"
curl.exe -X POST http://localhost:5000/api/v1/auth/login -H "Content-Type: application/json" -d "{\"email\":\"demo@nexmeet.com\",\"password\":\"password123\"}"
curl.exe -X POST http://localhost:5000/api/v1/auth/forgot-password -H "Content-Type: application/json" -d "{\"email\":\"demo@nexmeet.com\"}"
```

## Health check

```powershell
curl.exe -s http://localhost:5000/api/health
```

Expected response includes:
- `"database":"connected"`
- `"engine":"local-json"`

## API compatibility

This server supports:
- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/users/:id`
- `PUT /api/users/:id`
- `POST /api/users/:userId/follow/:followId`
- `POST /api/users/:userId/unfollow/:followId`
- `POST /api/posts`
- `GET /api/posts?page=1&limit=10`
- `GET /api/posts/user/:userId`
- `POST /api/posts/:postId/like/:userId`
- `POST /api/posts/:postId/unlike/:userId`

## Run Flutter app

```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:5000 --dart-define=ADMIN_EMAILS=admin@nexmeet.com
```

