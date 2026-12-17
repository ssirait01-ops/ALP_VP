const streak = require('../domain/streak');
const dates = require('../utils/dates');
const scheduleModel = require('../models/scheduleModel');
const workoutModel = require('../models/workoutModel');
const followModel = require('../models/followModel');
const { toUser } = require('../views/userView');

const getScheduledDays = (userId) => scheduleModel.getScheduledDays(userId);

async function getStreakInfo(userId, today = dates.today()) {
  const [workouts, scheduledDays] = await Promise.all([
    workoutModel.listDates(userId),
    getScheduledDays(userId),
  ]);
  return streak.streakInfo(workouts, scheduledDays, today);
}

/** Jumlah follower/following milik [userId] dan apakah [viewerId] sudah mengikutinya. */
async function getSocialInfo(userId, viewerId) {
  const viewing = viewerId && viewerId !== userId;
  const [followersCount, followingCount, relation] = await Promise.all([
    followModel.countFollowers(userId),
    followModel.countFollowing(userId),
    viewing ? followModel.find(viewerId, userId) : null,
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
