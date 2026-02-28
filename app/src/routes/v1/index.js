const express = require("express");

const router = express.Router();

router.get("/status", (req, res) => {
  res.json({
    message: "NexMeet API v1 ready",
    version: "v1",
  });
});

module.exports = router;

