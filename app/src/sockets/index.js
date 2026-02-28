function registerSocketServer(io) {
  io.on("connection", (socket) => {
    socket.emit("server:ready", { message: "Socket connected" });

    socket.on("ping", () => {
      socket.emit("pong", { ts: Date.now() });
    });

    socket.on("disconnect", () => {
      // Intentionally quiet for now; add structured logging in Step 2+
    });
  });
}

module.exports = {
  registerSocketServer,
};

