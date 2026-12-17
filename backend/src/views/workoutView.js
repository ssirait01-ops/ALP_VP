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

module.exports = { toWorkout, toPointEntry };
