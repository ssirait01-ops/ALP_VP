const workoutModel = require('../models/workoutModel');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const dates = require('../utils/dates');
const { toWorkout, toPointEntry } = require('../views/workoutView');

async function list(req, res) {
  const limit = Math.min(500, Math.max(1, Number.parseInt(req.query.limit, 10) || 50));
  const workouts = await workoutModel.list(req.user.id, limit);
  res.json({ workouts: workouts.map(toWorkout) });
}

/**
 * POST /api/workouts  (dipanggil saat sesi latihan selesai)
 * { name, durationMinutes, scheduleId?, date?, volumeKg?, completedSets?, totalSets? }
 */
async function create(req, res) {
  const body = v.requireObject(req.body);
  const name = v.requiredString(body.name, 'Nama sesi', { max: 80 });
  const durationMinutes = v.intInRange(body.durationMinutes, 'durationMinutes', 0, 1440);
  const volumeKg = body.volumeKg === undefined ? 0 : v.intInRange(body.volumeKg, 'volumeKg', 0, 1_000_000);
  const completedSets = body.completedSets === undefined ? 0 : v.intInRange(body.completedSets, 'completedSets', 0, 1000);
  const totalSets = body.totalSets === undefined ? 0 : v.intInRange(body.totalSets, 'totalSets', 0, 1000);
  const today = dates.today();
  const date = body.date === undefined ? today : v.date(body.date);
  if (dates.compare(date, today) > 0) throw new HttpError(400, 'Tanggal tidak boleh di masa depan.');

  let scheduleId = null;
  if (body.scheduleId !== undefined && body.scheduleId !== null) {
    scheduleId = v.requiredString(body.scheduleId, 'scheduleId', { max: 100 });
  }

  const result = await workoutModel.record(
    req.user.id,
    { scheduleId, name, date, durationMinutes, volumeKg, completedSets, totalSets },
    today,
  );

  res.status(201).json({
    workout: toWorkout(result.saved),
    pointsAwarded: result.awarded.map(toPointEntry),
    totalPoints: result.totalPoints,
    streak: result.info,
  });
}

module.exports = { list, create };
