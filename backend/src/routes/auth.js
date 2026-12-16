const express = require('express');
const bcrypt = require('bcryptjs');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { signToken } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { presentUser } = require('../services/userData');

const router = express.Router();

// POST /api/auth/register  { email, username, password }
router.post('/register', wrap(async (req, res) => {
  const body = v.requireObject(req.body);
  const email = v.email(body.email);
  const username = v.username(body.username);
  const password = v.password(body.password);

  const existing = await prisma.user.findFirst({
    where: { OR: [{ email }, { username }] },
    select: { email: true },
  });
  if (existing) {
    throw new HttpError(409, existing.email === email ? 'Email sudah terdaftar.' : 'Username sudah dipakai.');
  }

  const user = await prisma.user.create({
    data: { email, username, passwordHash: await bcrypt.hash(password, 10) },
  });
  res.status(201).json({ token: signToken(user), user: { ...(await presentUser(user, user.id)), email: user.email } });
}));

// POST /api/auth/login  { email, password }
router.post('/login', wrap(async (req, res) => {
  const body = v.requireObject(req.body);
  const email = v.email(body.email);
  if (typeof body.password !== 'string' || body.password.length === 0) {
    throw new HttpError(400, 'Password wajib diisi.');
  }

  const user = await prisma.user.findUnique({ where: { email } });
  const valid = user && (await bcrypt.compare(body.password, user.passwordHash));
  if (!valid) throw new HttpError(401, 'Email atau password salah.');

  res.json({ token: signToken(user), user: { ...(await presentUser(user, user.id)), email: user.email } });
}));

module.exports = router;
