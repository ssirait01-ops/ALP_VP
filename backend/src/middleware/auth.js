const jwt = require('jsonwebtoken');
const config = require('../config');
const prisma = require('../db');
const { HttpError } = require('../utils/httpError');

function signToken(user) {
  return jwt.sign({ sub: user.id }, config.jwtSecret, { expiresIn: config.jwtExpiresIn });
}

/** Wajib login: header `Authorization: Bearer <token>`. Mengisi req.user. */
async function requireAuth(req, res, next) {
  try {
    const header = req.headers.authorization || '';
    const [scheme, token] = header.split(' ');
    if (scheme !== 'Bearer' || !token) throw new HttpError(401, 'Token tidak ada. Silakan login.');

    let payload;
    try {
      payload = jwt.verify(token, config.jwtSecret);
    } catch {
      throw new HttpError(401, 'Token tidak valid atau kedaluwarsa. Silakan login lagi.');
    }

    const user = await prisma.user.findUnique({ where: { id: payload.sub } });
    if (!user) throw new HttpError(401, 'Akun tidak ditemukan.');
    req.user = user;
    next();
  } catch (error) {
    next(error);
  }
}

module.exports = { signToken, requireAuth };
