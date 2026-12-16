const prisma = require('../db');
const streak = require('../domain/streak');
const dates = require('../utils/dates');
const { toUser } = require('./serializers');

/** Hari-hari latihan = gabungan hari dari semua jadwal aktif milik user. */
async function getScheduledDays(userId) {
  const schedules = await prisma.schedule.findMany({
    where: { userId, isActive: true },
    select: { days: true },
  });
  const days = new Set();
  schedules.forEach((s) => s.days.split(',').filter(Boolean).forEach((d) => days.add(d)));
  return days;
}

async function getStreakInfo(userId, today = dates.today()) {
  const [workouts, scheduledDays] = await Promise.all([
    prisma.workout.findMany({ where: { userId }, select: { date: true } }),
    getScheduledDays(userId),
  ]);
  return streak.streakInfo(workouts, scheduledDays, today);
}

/** Jumlah follower/following milik [userId] dan apakah [viewerId] sudah mengikutinya. */
async function getSocialInfo(userId, viewerId) {
  const viewing = viewerId && viewerId !== userId;
  const [followersCount, followingCount, relation] = await Promise.all([
    prisma.follow.count({ where: { followingId: userId } }),
    prisma.follow.count({ where: { followerId: userId } }),
    viewing
      ? prisma.follow.findUnique({
        where: { followerId_followingId: { followerId: viewerId, followingId: userId } },
      })
      : null,
  ]);
  return { followersCount, followingCount, isFollowing: Boolean(relation) };
}

/** Profil lengkap (streak + jumlah teman) seperti yang dibaca aplikasi. */
async function presentUser(user, viewerId) {
  const [streakInfo, social] = await Promise.all([
    getStreakInfo(user.id),
    getSocialInfo(user.id, viewerId),
  ]);
  return toUser(user, { currentStreak: streakInfo.current, ...social });
}

module.exports = { getScheduledDays, getStreakInfo, getSocialInfo, presentUser };
