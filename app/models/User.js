const mongoose = require("mongoose");

const UserSchema = new mongoose.Schema({
  uid: { type: String, unique: true, required: true },
  email: { type: String, unique: true, sparse: true, lowercase: true, trim: true },
  phone: { type: String, unique: true, sparse: true, trim: true },
  username: { type: String, unique: true, required: true },
  passwordHash: { type: String, default: "" },
  authProviders: {
    email: { type: Boolean, default: true },
    phone: { type: Boolean, default: false },
    google: { type: Boolean, default: false },
  },
  twoFactorEnabled: { type: Boolean, default: false },
  twoFactorCodeHash: { type: String, default: "" },
  twoFactorCodeExpiry: { type: Date },
  resetPasswordTokenHash: { type: String, default: "" },
  resetPasswordTokenExpiry: { type: Date },
  fullName: { type: String },
  bio: { type: String, default: "" },
  profileImage: { type: String, default: "" },
  followers: [{ type: mongoose.Schema.Types.ObjectId, ref: "User" }],
  following: [{ type: mongoose.Schema.Types.ObjectId, ref: "User" }],
  role: { type: String, enum: ["user", "admin"], default: "user" },
  verified: { type: Boolean, default: false },
  isPrivate: { type: Boolean, default: false },
  website: { type: String, default: "" },
  lastLoginAt: { type: Date },
  createdAt: { type: Date, default: Date.now },
  updatedAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model("User", UserSchema);

