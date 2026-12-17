const dates = require('../utils/dates');
const points = require('../domain/points');
const pointModel = require('../models/pointModel');
const workoutModel = require('../models/workoutModel');
const { getStreakInfo } = require('./userData');

/** Statistik tiap user: poin, sesi minggu ini, streak, dan sesi terakhir. */
async function collectStats(users, today) {
  const ids = users.map((u) => u.id);
  const weekStart = dates.mondayOf(today);
  const [totalMap, weekPointMap, sessionMap, lastMap, streaks] = await Promise.all([
    pointModel.totalsByUser(ids),
    pointModel.totalsByUser(ids, weekStart),
    workoutModel.sessionsByUser(ids, weekStart),
    workoutModel.lastDateByUser(ids),
    Promise.all(ids.map((id) => getStreakInfo(id, today))),
  ]);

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

module.exports = { collectStats };
