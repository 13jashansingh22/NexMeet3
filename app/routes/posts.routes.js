const express = require("express");
const router = express.Router();
const Post = require("../models/Post");
const User = require("../models/User");

// Create post
router.post("/", async (req, res) => {
  try {
    const { userId, caption, images, location, hashtags } = req.body;

    if (!userId) {
      return res.status(400).json({ error: "userId is required" });
    }

    const newPost = new Post({
      userId,
      caption,
      images: images || [],
      location,
      hashtags: hashtags || [],
      likes: [],
      comments: [],
      shares: [],
      saved: []
    });

    await newPost.save();
    await newPost.populate("userId", "username profileImage");

    res.status(201).json({
      message: "Post created successfully",
      post: newPost
    });
  } catch (error) {
    console.error("Create post error:", error);
    res.status(500).json({ error: error.message });
  }
});

// Get all posts with pagination
router.get("/", async (req, res) => {
  try {
    const page = req.query.page || 1;
    const limit = req.query.limit || 10;
    const skip = (page - 1) * limit;

    const posts = await Post.find()
      .populate("userId", "username profileImage")
      .sort({ createdAt: -1 })
      .skip(skip)
      .limit(limit);

    const total = await Post.countDocuments();

    res.status(200).json({
      posts,
      pagination: {
        total,
        page,
        pages: Math.ceil(total / limit)
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get user's posts
router.get("/user/:userId", async (req, res) => {
  try {
    const posts = await Post.find({ userId: req.params.userId })
      .populate("userId", "username profileImage")
      .sort({ createdAt: -1 });

    res.status(200).json({ posts });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Like post
router.post("/:postId/like/:userId", async (req, res) => {
  try {
    const post = await Post.findById(req.params.postId);

    if (!post) {
      return res.status(404).json({ error: "Post not found" });
    }

    if (!post.likes.includes(req.params.userId)) {
      post.likes.push(req.params.userId);
      await post.save();
    }

    res.status(200).json({ message: "Post liked" });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Unlike post
router.post("/:postId/unlike/:userId", async (req, res) => {
  try {
    const post = await Post.findById(req.params.postId);

    if (!post) {
      return res.status(404).json({ error: "Post not found" });
    }

    post.likes = post.likes.filter(id => id.toString() !== req.params.userId);
    await post.save();

    res.status(200).json({ message: "Post unliked" });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;

