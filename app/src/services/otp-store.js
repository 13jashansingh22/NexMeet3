const otpMap = new Map();

function setOtp(phone, code, ttlMs = 5 * 60 * 1000) {
  otpMap.set(phone, {
    code,
    expiresAt: Date.now() + ttlMs,
  });
}

function verifyOtp(phone, code) {
  const record = otpMap.get(phone);
  if (!record) return false;
  if (Date.now() > record.expiresAt) {
    otpMap.delete(phone);
    return false;
  }
  const valid = String(record.code) === String(code);
  if (valid) otpMap.delete(phone);
  return valid;
}

module.exports = {
  setOtp,
  verifyOtp,
};

