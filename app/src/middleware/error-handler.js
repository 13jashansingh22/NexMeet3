function errorHandler(err, req, res, next) {
  const status = err.statusCode || 500;
  res.status(status).json({
    error: err.name || "InternalServerError",
    message: err.message || "Unexpected server error",
  });
}

module.exports = {
  errorHandler,
};

