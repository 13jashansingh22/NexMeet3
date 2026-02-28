const express = require("express");
const router = express.Router();
const User = require("../models/User");

// Signup - Create new user
router.post("/signup", async (req, res) => {
  try {
    const { uid, email, phone, username, fullName } = req.body;

    if (!uid || !email || !username) {
      return res.status(400).json({ error: "uid, email, and username are required" });
    }

    const existingUser = await User.findOne({ email });
    if (existingUser) {
      return res.status(400).json({ error: "User already exists" });
    }

    const newUser = new User({
      uid,
      email,
      phone: phone || "",
      username,
      fullName: fullName || "",
      bio: "",
      profileImage: "",
      followers: [],
      following: []
    });

    await newUser.save();
    res.status(201).json({
      message: "User created successfully",
      user: newUser
    });
  } catch (error) {
    console.error("Signup error:", error);
    res.status(500).json({ error: error.message });
  }
});

// Login - Get user by email
router.post("/login", async (req, res) => {
  try {
    const { email } = req.body;

    if (!email) {
      return res.status(400).json({ error: "Email is required" });
    }

    const user = await User.findOne({ email })
      .populate("followers", "username profileImage")
      .populate("following", "username profileImage");

    if (!user) {
      return res.status(404).json({ error: "User not found" });
    }

    res.status(200).json({
      message: "Login successful",
      user
    });
  } catch (error) {
    console.error("Login error:", error);
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;

