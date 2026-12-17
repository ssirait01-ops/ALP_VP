const userModel = require('../models/userModel');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { presentUser } = require('../services/userData');

async function me(req, res) {
  res.json({ user: { ...(await presentUser(req.user, req.user.id)), email: req.user.email } });
}

async function updateMe(req, res) {
  const body = v.requireObject(req.body);
  const data = {};

  if (body.username !== undefined) {
    data.username = v.username(body.username);
    if (await userModel.isUsernameTaken(data.username, req.user.id)) {
      throw new HttpError(409, 'Username sudah dipakai.');
    }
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

  const user = await userModel.update(req.user.id, data);
  res.json({ user: { ...(await presentUser(user, user.id)), email: user.email } });
}

async function showByUsername(req, res) {
  const user = await userModel.findByUsername(req.params.username);
  if (!user) throw new HttpError(404, 'User tidak ditemukan.');
  res.json({ user: await presentUser(user, req.user.id) });
}

module.exports = { me, updateMe, showByUsername };
