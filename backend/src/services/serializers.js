function toUser(user, extra = {}) {
  return {
    id: user.id,
    username: user.username,
    bio: user.bio,
    photoUrl: user.photoUrl,
    goal: user.goal,
    level: user.level,
    favoriteGym: user.favoriteGym,
    // Fitur posting belum ada di backend, jadi postsCount tetap 0.
    // followersCount, followingCount, dan isFollowing diisi lewat [extra] (lihat userData.withSocial).
    postsCount: 0,
    followersCount: 0,
    followingCount: 0,
    currentStreak: 0,
    isFollowing: false,
    ...extra,
  };
}

function toSchedule(schedule) {
  const exercises = [...(schedule.exercises || [])]
    .sort((a, b) => a.position - b.position)
    .map((e) => ({ name: e.name, sets: e.sets, reps: e.reps, exerciseId: e.exerciseId }));
  // Id yang dikirim aplikasi disimpan dengan awalan userId (supaya unik antar akun); awalan dibuang lagi di sini.
  const prefix = `${schedule.userId}_`;
  const id = schedule.userId && schedule.id.startsWith(prefix) ? schedule.id.slice(prefix.length) : schedule.id;
  return {
    id,
    name: schedule.name,
    days: schedule.days ? schedule.days.split(',') : [],
    time: schedule.time,
    exercises,
    isActive: schedule.isActive,
    reminderEnabled: schedule.reminderEnabled,
    updatedAtMillis: schedule.updatedAt.getTime(),
  };
}

function toWorkout(workout) {
  return {
    id: workout.id,
    date: workout.date,
    scheduleId: workout.scheduleId,
    name: workout.name,
    durationMinutes: workout.durationMinutes,
    volumeKg: workout.volumeKg,
    completedSets: workout.completedSets,
    totalSets: workout.totalSets,
    pointsEarned: workout.pointsEarned,
  };
}

function toPointEntry(entry) {
  return { date: entry.date, reason: entry.reason, points: entry.points };
}

module.exports = { toUser, toSchedule, toWorkout, toPointEntry };
