const express = require('express');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { presentUser } = require('../services/userData');

const router = express.Router();
// GET /api/me
router.get('/me', requireAuth, wrap(async (req, res) => {
  res.json({ user: { ...(await presentUser(req.user, req.user.id)), email: req.user.email } });
}));

// PATCH /api/me  { username?, bio?, photoUrl?, goal?, level?, favoriteGym? }
router.patch('/me', requireAuth, wrap(async (req, res) => {
  const body = v.requireObject(req.body);
  const data = {};

  if (body.username !== undefined) {
    data.username = v.username(body.username);
    const taken = await prisma.user.findFirst({
      where: { username: data.username, NOT: { id: req.user.id } },
      select: { id: true },
    });
    if (taken) throw new HttpError(409, 'Username sudah dipakai.');
  }
  const bio = v.optionalString(body.bio, 'Bio', { max: 300 });
  if (bio !== undefined) data.bio = bio;
  const favoriteGym = v.optionalString(body.favoriteGym, 'Gym favorit', { max: 100 });
  if (favoriteGym !== undefined) data.favoriteGym = favoriteGym;
  if (body.photoUrl !== undefined) {
    data.photoUrl = body.photoUrl === null ? null : v.requiredString(body.photoUrl, 'photoUrl', { max: 500 });
  }
  if (body.goal !== undefined) data.goal = v.oneOf(body.goal, 'goal', v.GOALS);
  if (body.level !== undefined) data.level = v.oneOf(body.level, 'level', v.LEVELS);

  const user = await prisma.user.update({ where: { id: req.user.id }, data });
  res.json({ user: { ...(await presentUser(user, user.id)), email: user.email } });
}));

// GET /api/users/:username  (profil publik)
router.get('/users/:username', requireAuth, wrap(async (req, res) => {
  const user = await prisma.user.findUnique({ where: { username: req.params.username } });
  if (!user) throw new HttpError(404, 'User tidak ditemukan.');
  res.json({ user: await presentUser(user, req.user.id) });
}));

module.exports = router;
