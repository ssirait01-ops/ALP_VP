const { HttpError } = require('../utils/httpError');

/** Membungkus handler async supaya error masuk ke error handler Express. */
function wrap(handler) {
  return (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
}

function notFound(req, res) {
  res.status(404).json({ error: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan.` });
}

// eslint-disable-next-line no-unused-vars
function errorHandler(error, req, res, next) {
  if (error instanceof HttpError) {
    return res.status(error.status).json({ error: error.message });
  }
  if (error && error.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'JSON tidak valid.' });
  }
  console.error(error);
  return res.status(500).json({ error: 'Terjadi kesalahan di server.' });
}

module.exports = { wrap, notFound, errorHandler };
