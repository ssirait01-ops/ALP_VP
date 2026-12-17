const bcrypt = require('bcryptjs');
const userModel = require('../models/userModel');
const { signToken } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { presentUser } = require('../services/userData');

async function session(user) {
  return { token: signToken(user), user: { ...(await presentUser(user, user.id)), email: user.email } };
}

async function register(req, res) {
  const body = v.requireObject(req.body);
  const email = v.email(body.email);
  const username = v.username(body.username);
  const password = v.password(body.password);

  const existing = await userModel.findByEmailOrUsername(email, username);
  if (existing) {
    throw new HttpError(409, existing.email === email ? 'Email sudah terdaftar.' : 'Username sudah dipakai.');
  }

  const user = await userModel.create({ email, username, passwordHash: await bcrypt.hash(password, 10) });
  res.status(201).json(await session(user));
}

async function login(req, res) {
  const body = v.requireObject(req.body);
  const email = v.email(body.email);
  if (typeof body.password !== 'string' || body.password.length === 0) {
    throw new HttpError(400, 'Password wajib diisi.');
  }

  const user = await userModel.findByEmail(email);
  const valid = user && (await bcrypt.compare(body.password, user.passwordHash));
  if (!valid) throw new HttpError(401, 'Email atau password salah.');

  res.json(await session(user));
}

module.exports = { register, login };
