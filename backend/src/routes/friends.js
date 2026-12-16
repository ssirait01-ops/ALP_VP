const express = require('express');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const dates = require('../utils/dates');
const points = require('../domain/points');
const { toWorkout } = require('../services/serializers');
const { getStreakInfo, presentUser } = require('../services/userData');

const router = express.Router();
router.use(requireAuth);

const FEED_LIMIT = 30;

/** Data akun yang aman dibagikan ke teman (tanpa email). */
function slimUser(user) {
  return {
    username: user.username,
    bio: user.bio,
    photoUrl: user.photoUrl,
    goal: user.goal,
    level: user.level,
    favoriteGym: user.favoriteGym,
  };
}

/** Statistik tiap user: poin, sesi minggu ini, streak, dan sesi terakhir. */
async function collectStats(users, today) {
  const ids = users.map((u) => u.id);
  const weekStart = dates.mondayOf(today);
  const [totals, weekPoints, weekSessions, lastWorkouts, streaks] = await Promise.all([
    prisma.pointEntry.groupBy({ by: ['userId'], where: { userId: { in: ids } }, _sum: { points: true } }),
    prisma.pointEntry.groupBy({
      by: ['userId'],
      where: { userId: { in: ids }, date: { gte: weekStart } },
      _sum: { points: true },
    }),
    prisma.workout.groupBy({
      by: ['userId'],
      where: { userId: { in: ids }, date: { gte: weekStart } },
      _count: { _all: true },
    }),
    prisma.workout.groupBy({ by: ['userId'], where: { userId: { in: ids } }, _max: { date: true } }),
    Promise.all(ids.map((id) => getStreakInfo(id, today))),
  ]);

  const sums = (rows) => new Map(rows.map((r) => [r.userId, r._sum.points || 0]));
  const totalMap = sums(totals);
  const weekPointMap = sums(weekPoints);
  const sessionMap = new Map(weekSessions.map((r) => [r.userId, r._count._all]));
  const lastMap = new Map(lastWorkouts.map((r) => [r.userId, r._max.date]));

  return users.map((user, index) => {
    const totalPoints = totalMap.get(user.id) || 0;
    return {
      user,
      totalPoints,
      pointsLevel: points.levelInfo(totalPoints).level,
      weekPoints: weekPointMap.get(user.id) || 0,
      sessionsThisWeek: sessionMap.get(user.id) || 0,
      lastWorkoutDate: lastMap.get(user.id) || null,
      currentStreak: streaks[index].current,
    };
  });
}

async function findTarget(username) {
  const target = await prisma.user.findUnique({ where: { username } });
  if (!target) throw new HttpError(404, 'User tidak ditemukan.');
  return target;
}

/**
 * GET /api/friends/dashboard
 * Semua data untuk tab Teman: peringkat minggu ini (saya + teman), daftar teman, dan aktivitas terbaru teman.
 */
router.get('/dashboard', wrap(async (req, res) => {
  const me = req.user;
  const today = dates.today();

  const follows = await prisma.follow.findMany({
    where: { followerId: me.id },
    include: { following: true },
    orderBy: { createdAt: 'desc' },
  });
  const friends = follows.map((f) => f.following);
  const friendIds = friends.map((f) => f.id);

  const [stats, followersCount, feedRows] = await Promise.all([
    collectStats([me, ...friends], today),
    prisma.follow.count({ where: { followingId: me.id } }),
    friendIds.length === 0
      ? []
      : prisma.workout.findMany({
        where: { userId: { in: friendIds } },
        orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
        take: FEED_LIMIT,
        include: { user: { select: { username: true, photoUrl: true } } },
      }),
  ]);

  const leaderboard = stats
    .map((s) => ({
      username: s.user.username,
      photoUrl: s.user.photoUrl,
      isMe: s.user.id === me.id,
      weekPoints: s.weekPoints,
      sessionsThisWeek: s.sessionsThisWeek,
      currentStreak: s.currentStreak,
      totalPoints: s.totalPoints,
    }))
    .sort((a, b) => (
      b.weekPoints - a.weekPoints
      || b.sessionsThisWeek - a.sessionsThisWeek
      || b.currentStreak - a.currentStreak
      || a.username.localeCompare(b.username)
    ))
    .map((row, index) => ({ rank: index + 1, ...row }));

  res.json({
    today,
    weekStart: dates.mondayOf(today),
    followersCount,
    followingCount: friends.length,
    leaderboard,
    friends: stats.slice(1).map((s) => ({
      user: slimUser(s.user),
      totalPoints: s.totalPoints,
      pointsLevel: s.pointsLevel,
      weekPoints: s.weekPoints,
      sessionsThisWeek: s.sessionsThisWeek,
      currentStreak: s.currentStreak,
      lastWorkoutDate: s.lastWorkoutDate,
    })),
    feed: feedRows.map((row) => ({
      user: { username: row.user.username, photoUrl: row.user.photoUrl },
      workout: toWorkout(row),
    })),
  });
}));

/** GET /api/friends/search?q=nama   (tanpa q: akun terbaru). Maksimal 20 hasil, tidak termasuk diri sendiri. */
router.get('/search', wrap(async (req, res) => {
  const q = typeof req.query.q === 'string' ? req.query.q.trim().slice(0, 30) : '';
  const [users, follows] = await Promise.all([
    prisma.user.findMany({
      where: { id: { not: req.user.id }, ...(q && { username: { contains: q } }) },
      orderBy: { createdAt: 'desc' },
      take: 20,
    }),
    prisma.follow.findMany({ where: { followerId: req.user.id }, select: { followingId: true } }),
  ]);
  const following = new Set(follows.map((f) => f.followingId));
  res.json({ users: users.map((u) => ({ ...slimUser(u), isFollowing: following.has(u.id) })) });
}));

/** POST /api/friends/:username/follow  (aman dipanggil berulang) */
router.post('/:username/follow', wrap(async (req, res) => {
  const target = await findTarget(req.params.username);
  if (target.id === req.user.id) throw new HttpError(400, 'Tidak bisa mengikuti diri sendiri.');
  await prisma.follow.upsert({
    where: { followerId_followingId: { followerId: req.user.id, followingId: target.id } },
    create: { followerId: req.user.id, followingId: target.id },
    update: {},
  });
  res.json({ user: await presentUser(target, req.user.id) });
}));

/** DELETE /api/friends/:username/follow */
router.delete('/:username/follow', wrap(async (req, res) => {
  const target = await findTarget(req.params.username);
  await prisma.follow.deleteMany({ where: { followerId: req.user.id, followingId: target.id } });
  res.json({ user: await presentUser(target, req.user.id) });
}));

module.exports = router;
