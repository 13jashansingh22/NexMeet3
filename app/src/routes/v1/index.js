const express = require("express");
const authRoutes = require("./auth.routes");

const router = express.Router();

router.get("/status", (req, res) => {
  res.json({
    message: "NexMeet API v1 ready",
    version: "v1",
  });
});

router.use("/auth", authRoutes);

module.exports = router;

