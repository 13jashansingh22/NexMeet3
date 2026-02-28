const express = require("express");
const router = express.Router();
const User = require("../models/User");

// Get user by ID
router.get("/:id", async (req, res) => {
  try {
    const user = await User.findById(req.params.id)
      .populate("followers", "username profileImage")
      .populate("following", "username profileImage");

    if (!user) {
      return res.status(404).json({ error: "User not found" });
    }

    res.status(200).json({ user });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get user by username
router.get("/username/:username", async (req, res) => {
  try {
    const user = await User.findOne({ username: req.params.username })
      .populate("followers", "username profileImage")
      .populate("following", "username profileImage");

    if (!user) {
      return res.status(404).json({ error: "User not found" });
    }

    res.status(200).json({ user });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Update user profile
router.put("/:id", async (req, res) => {
  try {
    const { fullName, bio, profileImage, website, isPrivate } = req.body;

    const user = await User.findByIdAndUpdate(
      req.params.id,
      {
        fullName,
        bio,
        profileImage,
        website,
        isPrivate,
        updatedAt: Date.now()
      },
      { new: true }
    );

    if (!user) {
      return res.status(404).json({ error: "User not found" });
    }

    res.status(200).json({ message: "Profile updated", user });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Follow user
router.post("/:userId/follow/:followId", async (req, res) => {
  try {
    const user = await User.findById(req.params.userId);
    const followUser = await User.findById(req.params.followId);

    if (!user || !followUser) {
      return res.status(404).json({ error: "User not found" });
    }

    if (!user.following.includes(followUser._id)) {
      user.following.push(followUser._id);
      followUser.followers.push(user._id);
      await user.save();
      await followUser.save();
    }

    res.status(200).json({ message: "Followed successfully" });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Unfollow user
router.post("/:userId/unfollow/:followId", async (req, res) => {
  try {
    const user = await User.findById(req.params.userId);
    const followUser = await User.findById(req.params.followId);

    if (!user || !followUser) {
      return res.status(404).json({ error: "User not found" });
    }

    user.following = user.following.filter(id => !id.equals(followUser._id));
    followUser.followers = followUser.followers.filter(id => !id.equals(user._id));
    await user.save();
    await followUser.save();

    res.status(200).json({ message: "Unfollowed successfully" });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;

