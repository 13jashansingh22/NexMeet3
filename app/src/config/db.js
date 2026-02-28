const mongoose = require("mongoose");

async function connectMongo(mongoUrl) {
  await mongoose.connect(mongoUrl);
  return mongoose.connection;
}

module.exports = {
  connectMongo,
};

