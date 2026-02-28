const http = require("http");
const { Server } = require("socket.io");

const { createApp } = require("./app");
const { env, validateEnvForMongoMode } = require("./config/env");
const { connectMongo } = require("./config/db");
const { registerSocketServer } = require("./sockets");

async function startServer() {
  validateEnvForMongoMode();
  await connectMongo(env.mongoUrl);

  const app = createApp({
    apiPrefix: env.apiPrefix,
    apiVersion: env.apiVersion,
    corsOrigins: env.corsOrigins,
  });

  const server = http.createServer(app);
  const io = new Server(server, {
    cors: {
      origin: "*",
    },
  });

  registerSocketServer(io);

  server.listen(env.port, () => {
    console.log(`NexMeet API listening on http://localhost:${env.port}`);
    console.log(`Health: ${env.apiPrefix}/health`);
    console.log(`API: ${env.apiPrefix}/${env.apiVersion}`);
  });
}

startServer().catch((error) => {
  console.error("Server startup failed:", error.message);
  process.exit(1);
});

