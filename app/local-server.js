const express = require("express");
const cors = require("cors");
const fs = require("fs");
const path = require("path");
const crypto = require("crypto");
const dotenv = require("dotenv");

dotenv.config();

const app = express();
const PORT = process.env.PORT || 5000;
const DB_FILE = path.join(__dirname, "local-db.json");

const allowedOrigins = (process.env.CORS_ORIGINS || "")
  .split(",")
  .map((o) => o.trim())
  .filter(Boolean);

app.use(
  cors({
    origin: (origin, callback) => {
      if (!origin) return callback(null, true);
      if (
        allowedOrigins.includes(origin) ||
        /^http:\/\/localhost:\d+$/.test(origin) ||
        /^http:\/\/127\.0\.0\.1:\d+$/.test(origin) ||
        /^https:\/\/.+\.vercel\.app$/.test(origin)
      ) {
        return callback(null, true);
      }
      return callback(new Error(`CORS blocked for origin: ${origin}`));
    },
    methods: ["GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"],
    credentials: false,
  })
);
app.use(express.json());

function ensureDb() {
  if (!fs.existsSync(DB_FILE)) {
    const seed = {
      users: [],
      posts: [],
      stories: [],
      meta: { createdAt: new Date().toISOString() },
    };
    fs.writeFileSync(DB_FILE, JSON.stringify(seed, null, 2));
  }
}

function readDb() {
  ensureDb();
  const raw = fs.readFileSync(DB_FILE, "utf8");
  return JSON.parse(raw);
}

function writeDb(db) {
  fs.writeFileSync(DB_FILE, JSON.stringify(db, null, 2));
}

function publicUser(user) {
  return {
    _id: user._id,
    uid: user.uid,
    email: user.email,
    phone: user.phone || "",
    username: user.username,
    fullName: user.fullName || "",
    bio: user.bio || "",
    profileImage: user.profileImage || "",
    followers: user.followers || [],
    following: user.following || [],
    verified: Boolean(user.verified),
    isPrivate: Boolean(user.isPrivate),
    website: user.website || "",
    createdAt: user.createdAt,
    updatedAt: user.updatedAt,
  };
}

app.get("/api/health", (req, res) => {
  ensureDb();
  res.json({
    status: "Server running 🚀",
    database: "connected",
    engine: "local-json",
    timestamp: new Date().toISOString(),
  });
});

app.get("/", (req, res) => {
  res.json({
    message: "NexMeet Local Backend Running 🚀",
    version: "2.0.0-local",
    endpoints: [
      "GET /api/health",
      "POST /api/auth/signup",
      "POST /api/auth/login",
      "GET /api/users/:id",
      "PUT /api/users/:id",
      "POST /api/posts",
      "GET /api/posts",
    ],
  });
});

app.post("/api/auth/signup", (req, res) => {
  try {
    const db = readDb();
    const { uid, email, phone, username, fullName } = req.body;

    if (!uid || !email || !username) {
      return res.status(400).json({ error: "uid, email, and username are required" });
    }

    const normalizedEmail = String(email).trim().toLowerCase();
    const normalizedUsername = String(username).trim().toLowerCase();

    if (db.users.some((u) => u.email.toLowerCase() === normalizedEmail)) {
      return res.status(400).json({ error: "User already exists" });
    }
    if (db.users.some((u) => u.username.toLowerCase() === normalizedUsername)) {
      return res.status(400).json({ error: "Username already taken" });
    }

    const now = new Date().toISOString();
    const user = {
      _id: crypto.randomUUID(),
      uid: String(uid),
      email: normalizedEmail,
      phone: phone || "",
      username: username.trim(),
      fullName: fullName || "",
      bio: "",
      profileImage: "",
      followers: [],
      following: [],
      verified: false,
      isPrivate: false,
      website: "",
      createdAt: now,
      updatedAt: now,
    };

    db.users.push(user);
    writeDb(db);

    return res.status(201).json({
      message: "User created successfully",
      user: publicUser(user),
    });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/auth/login", (req, res) => {
  try {
    const db = readDb();
    const { email } = req.body;
    if (!email) return res.status(400).json({ error: "Email is required" });

    const user = db.users.find((u) => u.email.toLowerCase() === String(email).trim().toLowerCase());
    if (!user) return res.status(404).json({ error: "User not found" });

    return res.status(200).json({ message: "Login successful", user: publicUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.get("/api/users/:id", (req, res) => {
  try {
    const db = readDb();
    const user = db.users.find((u) => u._id === req.params.id);
    if (!user) return res.status(404).json({ error: "User not found" });
    return res.status(200).json({ user: publicUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.put("/api/users/:id", (req, res) => {
  try {
    const db = readDb();
    const idx = db.users.findIndex((u) => u._id === req.params.id);
    if (idx === -1) return res.status(404).json({ error: "User not found" });

    const user = db.users[idx];
    const { fullName, bio, profileImage, website, isPrivate } = req.body;

    user.fullName = fullName ?? user.fullName;
    user.bio = bio ?? user.bio;
    user.profileImage = profileImage ?? user.profileImage;
    user.website = website ?? user.website;
    user.isPrivate = isPrivate ?? user.isPrivate;
    user.updatedAt = new Date().toISOString();

    db.users[idx] = user;
    writeDb(db);

    return res.status(200).json({ message: "Profile updated", user: publicUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/users/:userId/follow/:followId", (req, res) => {
  try {
    const db = readDb();
    const user = db.users.find((u) => u._id === req.params.userId);
    const followUser = db.users.find((u) => u._id === req.params.followId);

    if (!user || !followUser) return res.status(404).json({ error: "User not found" });

    if (!user.following.includes(followUser._id)) user.following.push(followUser._id);
    if (!followUser.followers.includes(user._id)) followUser.followers.push(user._id);

    user.updatedAt = new Date().toISOString();
    followUser.updatedAt = new Date().toISOString();
    writeDb(db);

    return res.status(200).json({ message: "Followed successfully" });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/users/:userId/unfollow/:followId", (req, res) => {
  try {
    const db = readDb();
    const user = db.users.find((u) => u._id === req.params.userId);
    const followUser = db.users.find((u) => u._id === req.params.followId);

    if (!user || !followUser) return res.status(404).json({ error: "User not found" });

    user.following = user.following.filter((id) => id !== followUser._id);
    followUser.followers = followUser.followers.filter((id) => id !== user._id);

    user.updatedAt = new Date().toISOString();
    followUser.updatedAt = new Date().toISOString();
    writeDb(db);

    return res.status(200).json({ message: "Unfollowed successfully" });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/posts", (req, res) => {
  try {
    const db = readDb();
    const { userId, caption, images, location, hashtags } = req.body;

    let user = null;
    if (userId) {
      user = db.users.find((u) => u._id === userId || u.uid === userId) || null;
    }
    if (!user && db.users.length > 0) {
      user = db.users[0];
    }
    if (!user) {
      const now = new Date().toISOString();
      user = {
        _id: crypto.randomUUID(),
        uid: "system-user",
        email: "system@nexmeet.local",
        phone: "",
        username: "nexmeet_system",
        fullName: "NexMeet System",
        bio: "",
        profileImage: "",
        followers: [],
        following: [],
        verified: false,
        isPrivate: false,
        website: "",
        createdAt: now,
        updatedAt: now,
      };
      db.users.push(user);
    }

    const now = new Date().toISOString();
    const post = {
      _id: crypto.randomUUID(),
      userId: user._id,
      caption: caption || "",
      images: Array.isArray(images) ? images : [],
      videos: [],
      location: location || "",
      hashtags: Array.isArray(hashtags) ? hashtags : [],
      likes: [],
      comments: [],
      shares: [],
      saved: [],
      createdAt: now,
      updatedAt: now,
    };

    db.posts.unshift(post);
    writeDb(db);

    return res.status(201).json({
      message: "Post created successfully",
      post: {
        ...post,
        userId: {
          _id: user._id,
          username: user.username,
          profileImage: user.profileImage || "",
        },
      },
    });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.get("/api/posts", (req, res) => {
  try {
    const db = readDb();
    const page = Math.max(1, Number(req.query.page || 1));
    const limit = Math.max(1, Number(req.query.limit || 10));
    const skip = (page - 1) * limit;

    const data = db.posts.slice(skip, skip + limit).map((post) => {
      const user = db.users.find((u) => u._id === post.userId);
      return {
        ...post,
        userId: user
          ? { _id: user._id, username: user.username, profileImage: user.profileImage || "" }
          : post.userId,
      };
    });

    return res.status(200).json({
      posts: data,
      pagination: {
        total: db.posts.length,
        page,
        pages: Math.ceil(db.posts.length / limit),
      },
    });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.get("/api/posts/user/:userId", (req, res) => {
  try {
    const db = readDb();
    const posts = db.posts.filter((p) => p.userId === req.params.userId);
    return res.status(200).json({ posts });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/posts/:postId/like/:userId", (req, res) => {
  try {
    const db = readDb();
    const post = db.posts.find((p) => p._id === req.params.postId);
    if (!post) return res.status(404).json({ error: "Post not found" });

    if (!post.likes.includes(req.params.userId)) {
      post.likes.push(req.params.userId);
      post.updatedAt = new Date().toISOString();
      writeDb(db);
    }

    return res.status(200).json({ message: "Post liked" });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.post("/api/posts/:postId/unlike/:userId", (req, res) => {
  try {
    const db = readDb();
    const post = db.posts.find((p) => p._id === req.params.postId);
    if (!post) return res.status(404).json({ error: "Post not found" });

    post.likes = post.likes.filter((id) => id !== req.params.userId);
    post.updatedAt = new Date().toISOString();
    writeDb(db);

    return res.status(200).json({ message: "Post unliked" });
  } catch (error) {
    return res.status(500).json({ error: "Internal Server Error", message: error.message });
  }
});

app.use((req, res) => {
  res.status(404).json({ error: "Route not found" });
});

app.listen(PORT, () => {
  ensureDb();
  console.log(`🚀 Local server running on http://localhost:${PORT}`);
  console.log(`💾 DB file: ${DB_FILE}`);
});


