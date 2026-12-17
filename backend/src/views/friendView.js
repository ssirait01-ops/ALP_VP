const { toPublicUser } = require('./userView');
const { toWorkout } = require('./workoutView');

/** Peringkat minggu ini: poin, lalu sesi, lalu streak, lalu nama. */
function leaderboard(stats, meId) {
  return stats
    .map((s) => ({
      username: s.user.username,
      photoUrl: s.user.photoUrl,
      isMe: s.user.id === meId,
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
}

/** Semua data tab Teman. [stats] berisi saya di indeks 0, lalu teman-teman. */
function dashboard({ today, weekStart, followersCount, stats, feedRows, meId }) {
  const friends = stats.slice(1);
  return {
    today,
    weekStart,
    followersCount,
    followingCount: friends.length,
    leaderboard: leaderboard(stats, meId),
    friends: friends.map((s) => ({
      user: toPublicUser(s.user),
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
  };
}

function searchResult(users, followingIds) {
  return { users: users.map((u) => ({ ...toPublicUser(u), isFollowing: followingIds.has(u.id) })) };
}

module.exports = { dashboard, searchResult };
