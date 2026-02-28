const jwt = require("jsonwebtoken");
const { env } = require("../config/env");
const { parseBearerToken } = require("../utils/jwt");

function requireAuth(req, res, next) {
  try {
    const token = parseBearerToken(req.headers.authorization);
    if (!token) {
      return res.status(401).json({ error: "Unauthorized", message: "Missing bearer token" });
    }

    const payload = jwt.verify(token, env.jwtSecret);
    req.auth = payload;
    return next();
  } catch (error) {
    return res.status(401).json({ error: "Unauthorized", message: "Invalid or expired token" });
  }
}

module.exports = {
  requireAuth,
};

