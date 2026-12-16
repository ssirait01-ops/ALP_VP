// Aturan poin. Semua angka ada di sini supaya mudah diubah tim.
// Level mengikuti PointsCalculator.kt di aplikasi Android.

const POINTS = {
  WORKOUT_ON_SCHEDULE: 10, // sesi pada hari yang ada di jadwal
  EXTRA_WORKOUT: 5, // sesi di luar hari jadwal
  STREAK_BONUS_7: 50, // setiap kelipatan streak 7 hari
  MILESTONE_30: 200, // setiap kelipatan streak 30 hari
};

const LEVELS = [
  { level: 'PEMULA', minPoints: 0 },
  { level: 'KONSISTEN', minPoints: 200 },
  { level: 'ATLET', minPoints: 500 },
  { level: 'LEGENDA', minPoints: 1000 },
];

function levelInfo(totalPoints) {
  const total = Math.max(0, totalPoints);
  let index = 0;
  LEVELS.forEach((item, i) => {
    if (total >= item.minPoints) index = i;
  });
  const current = LEVELS[index];
  const next = LEVELS[index + 1];

  let progress = 1;
  if (next) {
    const span = Math.max(1, next.minPoints - current.minPoints);
    progress = Math.min(1, Math.max(0, (total - current.minPoints) / span));
  }

  return {
    level: current.level,
    totalPoints: total,
    levelMinPoints: current.minPoints,
    nextLevelMinPoints: next ? next.minPoints : null,
    progress,
    pointsToNext: next ? Math.max(0, next.minPoints - total) : null,
  };
}

/** Poin dasar untuk satu sesi. */
function sessionPoints(onSchedule) {
  return onSchedule
    ? { reason: 'WORKOUT_ON_SCHEDULE', points: POINTS.WORKOUT_ON_SCHEDULE }
    : { reason: 'EXTRA_WORKOUT', points: POINTS.EXTRA_WORKOUT };
}

/** Bonus streak yang berhak didapat pada [currentStreak] (kosong bila tidak ada). */
function streakBonuses(currentStreak) {
  const bonuses = [];
  if (currentStreak > 0 && currentStreak % 7 === 0) {
    bonuses.push({ reason: 'STREAK_BONUS_7', points: POINTS.STREAK_BONUS_7 });
  }
  if (currentStreak > 0 && currentStreak % 30 === 0) {
    bonuses.push({ reason: 'MILESTONE_30', points: POINTS.MILESTONE_30 });
  }
  return bonuses;
}

module.exports = { POINTS, LEVELS, levelInfo, sessionPoints, streakBonuses };
