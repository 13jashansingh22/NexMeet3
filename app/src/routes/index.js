const express = require("express");

const healthRoutes = require("./health.routes");
const v1Routes = require("./v1");
const authV1Routes = require("./v1/auth.routes");

function registerRoutes(app, apiPrefix, apiVersion) {
  // Backward-compatible health endpoint: /api/health
  app.use(apiPrefix, healthRoutes);

  // Versioned API base: /api/v1/*
  const versionPath = `${apiPrefix}/${apiVersion}`;
  app.use(versionPath, v1Routes);

  // Backward-compatible auth alias: /api/auth/*
  app.use(`${apiPrefix}/auth`, authV1Routes);

  app.get("/", (req, res) => {
    res.json({
      service: "NexMeet API",
      message: "Backend foundation is running",
      docs: {
        health: `${apiPrefix}/health`,
        v1: `${versionPath}/status`,
      },
    });
  });
}

module.exports = {
  registerRoutes,
};

