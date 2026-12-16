// Port dari ProgressCalculator.kt.
const dates = require('../utils/dates');

function weeklyProgress(workouts, weeks, today) {
  if (weeks <= 0) return [];
  const currentWeekStart = dates.mondayOf(today);
  const result = [];
  for (let offset = weeks - 1; offset >= 0; offset--) {
    const start = dates.addDays(currentWeekStart, -7 * offset);
    const end = dates.addDays(start, 6);
    const inWeek = workouts.filter((w) => dates.compare(w.date, start) >= 0 && dates.compare(w.date, end) <= 0);
    result.push({
      weekStart: start,
      sessions: inWeek.length,
      volumeKg: inWeek.reduce((sum, w) => sum + w.volumeKg, 0),
    });
  }
  return result;
}

function summary(workouts, weeksSpan = 12) {
  const span = Math.max(1, weeksSpan);
  return {
    totalSessions: workouts.length,
    totalMinutes: workouts.reduce((sum, w) => sum + w.durationMinutes, 0),
    totalVolumeKg: workouts.reduce((sum, w) => sum + w.volumeKg, 0),
    averageSessionsPerWeek: workouts.length / span,
  };
}

module.exports = { weeklyProgress, summary };
