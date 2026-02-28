const jwt = require("jsonwebtoken");
const { env } = require("../config/env");

function signAccessToken(user) {
  const payload = {
    sub: String(user._id),
    uid: user.uid,
    role: user.role || "user",
    username: user.username,
  };

  return jwt.sign(payload, env.jwtSecret, {
    expiresIn: process.env.JWT_EXPIRES_IN || "7d",
  });
}

function parseBearerToken(headerValue) {
  if (!headerValue) return "";
  const [scheme, token] = String(headerValue).split(" ");
  if (scheme !== "Bearer" || !token) return "";
  return token;
}

module.exports = {
  signAccessToken,
  parseBearerToken,
};

