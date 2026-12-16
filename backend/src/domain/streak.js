// Port dari StreakCalculator.kt di aplikasi Android supaya hasil hitungan sama.
// Tanggal berupa teks "YYYY-MM-DD"; hari berupa nama java.time.DayOfWeek ("MONDAY", ...).
const dates = require('../utils/dates');

const MAX_LOOKBACK_DAYS = 3650;

function completedDates(workouts) {
  return new Set(workouts.map((w) => w.date));
}

function isScheduled(date, scheduledDays) {
  return scheduledDays.has(dates.dayOfWeek(date));
}

function statusFor(date, completed, scheduledDays, today) {
  if (completed.has(date)) return 'COMPLETED';
  if (!isScheduled(date, scheduledDays)) return 'REST';
  return dates.compare(date, today) < 0 ? 'MISSED' : 'SCHEDULED';
}

/**
 * Hari istirahat dilewati tanpa memutus streak. Satu hari terjadwal yang terlewat
 * (sebelum hari ini) mereset streak. Sesi hari ini yang belum dikerjakan dianggap pending.
 */
function currentStreak(completed, scheduledDays, today) {
  if (scheduledDays.size === 0) return 0;
  let cursor = today;
  let streak = 0;
  for (let checked = 0; checked < MAX_LOOKBACK_DAYS; checked++) {
    if (isScheduled(cursor, scheduledDays)) {
      if (completed.has(cursor)) {
        streak++;
      } else if (dates.compare(cursor, today) < 0) {
        return streak;
      }
    }
    cursor = dates.addDays(cursor, -1);
  }
  return streak;
}

function longestStreak(completed, scheduledDays, today) {
  if (completed.size === 0 || scheduledDays.size === 0) return 0;
  let cursor = [...completed].sort()[0];
  let streak = 0;
  let longest = 0;
  while (dates.compare(cursor, today) <= 0) {
    if (isScheduled(cursor, scheduledDays)) {
      if (completed.has(cursor)) {
        streak++;
        if (streak > longest) longest = streak;
      } else {
        streak = 0;
      }
    }
    cursor = dates.addDays(cursor, 1);
  }
  return longest;
}

function streakInfo(workouts, scheduledDays, today) {
  const completed = completedDates(workouts);
  return {
    current: currentStreak(completed, scheduledDays, today),
    longest: longestStreak(completed, scheduledDays, today),
  };
}

/** [month] berformat "YYYY-MM". */
function monthCompliance(workouts, scheduledDays, month, today) {
  const completed = completedDates(workouts);
  const completedSessions = workouts.filter((w) => w.date.startsWith(month)).length;

  const [year, monthNumber] = month.split('-').map(Number);
  const total = dates.daysInMonth(year, monthNumber);
  const scheduledDates = [];
  for (let day = 1; day <= total; day++) {
    const date = `${month}-${String(day).padStart(2, '0')}`;
    if (!isScheduled(date, scheduledDays)) continue;
    // Tanggal terjadwal yang sudah lewat, plus hari ini bila sudah selesai.
    if (dates.compare(date, today) < 0 || completed.has(date)) scheduledDates.push(date);
  }

  const missed = scheduledDates.filter((d) => !completed.has(d)).length;
  const done = scheduledDates.filter((d) => completed.has(d)).length;
  return {
    completedSessions,
    missedSessions: missed,
    compliance: scheduledDates.length === 0 ? 0 : done / scheduledDates.length,
  };
}

/** Status Senin-Minggu pada minggu berjalan. */
function statusesForWeek(completed, scheduledDays, today) {
  const monday = dates.mondayOf(today);
  return Array.from({ length: 7 }, (_, offset) => {
    const date = dates.addDays(monday, offset);
    return { date, status: statusFor(date, completed, scheduledDays, today) };
  });
}

module.exports = {
  completedDates,
  isScheduled,
  statusFor,
  currentStreak,
  longestStreak,
  streakInfo,
  monthCompliance,
  statusesForWeek,
};
