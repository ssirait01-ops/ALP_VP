const userModel = require('../models/userModel');
const followModel = require('../models/followModel');
const workoutModel = require('../models/workoutModel');
const { HttpError } = require('../utils/httpError');
const dates = require('../utils/dates');
const { presentUser } = require('../services/userData');
const { collectStats } = require('../services/friendStats');
const friendView = require('../views/friendView');

const FEED_LIMIT = 30;

async function findTarget(username) {
  const target = await userModel.findByUsername(username);
  if (!target) throw new HttpError(404, 'User tidak ditemukan.');
  return target;
}

/** GET /api/friends/dashboard: peringkat minggu ini, daftar teman, dan aktivitas terbaru teman. */
async function dashboard(req, res) {
  const me = req.user;
  const today = dates.today();

  const follows = await followModel.listFollowing(me.id);
  const friends = follows.map((f) => f.following);
  const friendIds = friends.map((f) => f.id);

  const [stats, followersCount, feedRows] = await Promise.all([
    collectStats([me, ...friends], today),
    followModel.countFollowers(me.id),
    friendIds.length === 0 ? [] : workoutModel.feedFor(friendIds, FEED_LIMIT),
  ]);

  res.json(friendView.dashboard({
    today,
    weekStart: dates.mondayOf(today),
    followersCount,
    stats,
    feedRows,
    meId: me.id,
  }));
}

/** GET /api/friends/search?q=nama  (tanpa q: akun terbaru). Maksimal 20 hasil, tanpa diri sendiri. */
async function search(req, res) {
  const q = typeof req.query.q === 'string' ? req.query.q.trim().slice(0, 30) : '';
  const [users, following] = await Promise.all([
    userModel.search(req.user.id, q, 20),
    followModel.followingIds(req.user.id),
  ]);
  res.json(friendView.searchResult(users, following));
}

/** POST /api/friends/:username/follow (aman dipanggil berulang) */
async function follow(req, res) {
  const target = await findTarget(req.params.username);
  if (target.id === req.user.id) throw new HttpError(400, 'Tidak bisa mengikuti diri sendiri.');
  await followModel.follow(req.user.id, target.id);
  res.json({ user: await presentUser(target, req.user.id) });
}

/** DELETE /api/friends/:username/follow */
async function unfollow(req, res) {
  const target = await findTarget(req.params.username);
  await followModel.unfollow(req.user.id, target.id);
  res.json({ user: await presentUser(target, req.user.id) });
}

module.exports = { dashboard, search, follow, unfollow };
