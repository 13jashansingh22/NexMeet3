const crypto = require("crypto");
const express = require("express");
const bcrypt = require("bcryptjs");

const User = require("../../../../models/User");
const { signAccessToken } = require("../../../utils/jwt");
const { requireAuth } = require("../../../middleware/auth");
const { setOtp, verifyOtp } = require("../../../services/otp-store");

const router = express.Router();

function normalizeEmail(email) {
  return String(email || "").trim().toLowerCase();
}

function makeUid() {
  return crypto.randomUUID();
}

function hashSha256(value) {
  return crypto.createHash("sha256").update(value).digest("hex");
}

function sanitizeUser(user) {
  return {
    id: String(user._id),
    uid: user.uid,
    email: user.email || "",
    phone: user.phone || "",
    username: user.username,
    fullName: user.fullName || "",
    role: user.role,
    verified: Boolean(user.verified),
    twoFactorEnabled: Boolean(user.twoFactorEnabled),
    profileImage: user.profileImage || "",
    bio: user.bio || "",
    website: user.website || "",
  };
}

async function ensureUniqueUsername(baseName) {
  const cleaned = String(baseName || "user")
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9_]/g, "") || "user";

  let username = cleaned;
  let suffix = 1;
  while (await User.findOne({ username })) {
    suffix += 1;
    username = `${cleaned}${suffix}`;
  }
  return username;
}

router.post("/signup", async (req, res) => {
  try {
    const { email, phone, username, fullName, password } = req.body;
    const normalizedEmail = normalizeEmail(email);

    if (!normalizedEmail && !phone) {
      return res.status(400).json({ error: "Email or phone is required" });
    }
    if (!username || String(username).trim().length < 3) {
      return res.status(400).json({ error: "Username must be at least 3 characters" });
    }
    if (!password || String(password).length < 6) {
      return res.status(400).json({ error: "Password must be at least 6 characters" });
    }

    if (normalizedEmail) {
      const emailExists = await User.findOne({ email: normalizedEmail });
      if (emailExists) return res.status(409).json({ error: "Email already in use" });
    }

    if (phone) {
      const phoneExists = await User.findOne({ phone: String(phone).trim() });
      if (phoneExists) return res.status(409).json({ error: "Phone already in use" });
    }

    const usernameTaken = await User.findOne({ username: String(username).trim() });
    if (usernameTaken) return res.status(409).json({ error: "Username already taken" });

    const passwordHash = await bcrypt.hash(String(password), 10);

    const user = await User.create({
      uid: makeUid(),
      email: normalizedEmail || undefined,
      phone: phone ? String(phone).trim() : undefined,
      username: String(username).trim(),
      fullName: fullName || "",
      passwordHash,
      authProviders: {
        email: Boolean(normalizedEmail),
        phone: Boolean(phone),
        google: false,
      },
    });

    const token = signAccessToken(user);

    return res.status(201).json({
      message: "Signup successful",
      token,
      user: sanitizeUser(user),
    });
  } catch (error) {
    return res.status(500).json({ error: "Signup failed", message: error.message });
  }
});

router.post("/login", async (req, res) => {
  try {
    const { email, password } = req.body;
    const normalizedEmail = normalizeEmail(email);

    if (!normalizedEmail || !password) {
      return res.status(400).json({ error: "Email and password are required" });
    }

    const user = await User.findOne({ email: normalizedEmail });
    if (!user || !user.passwordHash) {
      return res.status(401).json({ error: "Invalid credentials" });
    }

    const ok = await bcrypt.compare(String(password), user.passwordHash);
    if (!ok) {
      return res.status(401).json({ error: "Invalid credentials" });
    }

    user.lastLoginAt = new Date();
    await user.save();

    if (user.twoFactorEnabled) {
      const code = String(Math.floor(100000 + Math.random() * 900000));
      user.twoFactorCodeHash = hashSha256(code);
      user.twoFactorCodeExpiry = new Date(Date.now() + 5 * 60 * 1000);
      await user.save();

      return res.status(200).json({
        requires2fa: true,
        message: "2FA code required",
        devCode: process.env.NODE_ENV === "development" ? code : undefined,
      });
    }

    const token = signAccessToken(user);
    return res.status(200).json({
      message: "Login successful",
      token,
      user: sanitizeUser(user),
    });
  } catch (error) {
    return res.status(500).json({ error: "Login failed", message: error.message });
  }
});

router.post("/forgot-password", async (req, res) => {
  try {
    const { email } = req.body;
    const normalizedEmail = normalizeEmail(email);
    if (!normalizedEmail) {
      return res.status(400).json({ error: "Email is required" });
    }

    const user = await User.findOne({ email: normalizedEmail });
    if (!user) {
      return res.status(200).json({ message: "If account exists, reset instructions were generated." });
    }

    const token = crypto.randomBytes(20).toString("hex");
    user.resetPasswordTokenHash = hashSha256(token);
    user.resetPasswordTokenExpiry = new Date(Date.now() + 15 * 60 * 1000);
    await user.save();

    return res.status(200).json({
      message: "Reset instructions generated.",
      devResetToken: process.env.NODE_ENV === "development" ? token : undefined,
    });
  } catch (error) {
    return res.status(500).json({ error: "Forgot password failed", message: error.message });
  }
});

router.post("/2fa/setup", requireAuth, async (req, res) => {
  try {
    const user = await User.findById(req.auth.sub);
    if (!user) return res.status(404).json({ error: "User not found" });

    const code = String(Math.floor(100000 + Math.random() * 900000));
    user.twoFactorCodeHash = hashSha256(code);
    user.twoFactorCodeExpiry = new Date(Date.now() + 5 * 60 * 1000);
    await user.save();

    return res.status(200).json({
      message: "2FA setup code generated",
      devCode: process.env.NODE_ENV === "development" ? code : undefined,
    });
  } catch (error) {
    return res.status(500).json({ error: "2FA setup failed", message: error.message });
  }
});

router.post("/2fa/verify", async (req, res) => {
  try {
    const { email, code } = req.body;
    const normalizedEmail = normalizeEmail(email);

    if (!normalizedEmail || !code) {
      return res.status(400).json({ error: "Email and code are required" });
    }

    const user = await User.findOne({ email: normalizedEmail });
    if (!user || !user.twoFactorCodeHash || !user.twoFactorCodeExpiry) {
      return res.status(400).json({ error: "2FA is not initialized" });
    }

    if (new Date() > user.twoFactorCodeExpiry) {
      return res.status(400).json({ error: "2FA code expired" });
    }

    if (hashSha256(String(code)) !== user.twoFactorCodeHash) {
      return res.status(400).json({ error: "Invalid 2FA code" });
    }

    user.twoFactorEnabled = true;
    user.twoFactorCodeHash = "";
    user.twoFactorCodeExpiry = undefined;
    await user.save();

    const token = signAccessToken(user);
    return res.status(200).json({ message: "2FA verified", token, user: sanitizeUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "2FA verify failed", message: error.message });
  }
});

router.post("/google", async (req, res) => {
  try {
    const { email, fullName, username } = req.body;
    const normalizedEmail = normalizeEmail(email);
    if (!normalizedEmail) return res.status(400).json({ error: "Google email is required" });

    let user = await User.findOne({ email: normalizedEmail });
    if (!user) {
      const finalUsername = await ensureUniqueUsername(username || normalizedEmail.split("@")[0]);
      user = await User.create({
        uid: makeUid(),
        email: normalizedEmail,
        username: finalUsername,
        fullName: fullName || "",
        authProviders: { email: true, phone: false, google: true },
      });
    } else {
      user.authProviders.google = true;
      await user.save();
    }

    const token = signAccessToken(user);
    return res.status(200).json({ message: "Google auth successful", token, user: sanitizeUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Google auth failed", message: error.message });
  }
});

router.post("/phone/start", async (req, res) => {
  try {
    const { phone } = req.body;
    if (!phone) return res.status(400).json({ error: "Phone is required" });

    const code = String(Math.floor(100000 + Math.random() * 900000));
    setOtp(String(phone).trim(), code);

    return res.status(200).json({
      message: "Phone verification code sent",
      devOtp: process.env.NODE_ENV === "development" ? code : undefined,
    });
  } catch (error) {
    return res.status(500).json({ error: "Phone start failed", message: error.message });
  }
});

router.post("/phone/verify", async (req, res) => {
  try {
    const { phone, code, fullName, username } = req.body;
    if (!phone || !code) return res.status(400).json({ error: "Phone and code are required" });

    const normalizedPhone = String(phone).trim();
    const ok = verifyOtp(normalizedPhone, String(code));
    if (!ok) return res.status(400).json({ error: "Invalid or expired OTP" });

    let user = await User.findOne({ phone: normalizedPhone });
    if (!user) {
      const finalUsername = await ensureUniqueUsername(username || `user${Date.now().toString().slice(-5)}`);
      user = await User.create({
        uid: makeUid(),
        phone: normalizedPhone,
        username: finalUsername,
        fullName: fullName || "",
        authProviders: { email: false, phone: true, google: false },
      });
    } else {
      user.authProviders.phone = true;
      await user.save();
    }

    const token = signAccessToken(user);
    return res.status(200).json({ message: "Phone verification successful", token, user: sanitizeUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Phone verify failed", message: error.message });
  }
});

router.get("/me", requireAuth, async (req, res) => {
  try {
    const user = await User.findById(req.auth.sub);
    if (!user) return res.status(404).json({ error: "User not found" });
    return res.status(200).json({ user: sanitizeUser(user) });
  } catch (error) {
    return res.status(500).json({ error: "Could not fetch profile", message: error.message });
  }
});

module.exports = router;

