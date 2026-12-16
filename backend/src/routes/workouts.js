const express = require('express');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const dates = require('../utils/dates');
const streak = require('../domain/streak');
const points = require('../domain/points');
const { toWorkout, toPointEntry } = require('../services/serializers');

const router = express.Router();
router.use(requireAuth);

// GET /api/workouts?limit=50   (terbaru lebih dulu, maksimal 500)
router.get('/', wrap(async (req, res) => {
  const limit = Math.min(500, Math.max(1, Number.parseInt(req.query.limit, 10) || 50));
  const workouts = await prisma.workout.findMany({
    where: { userId: req.user.id },
    orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
    take: limit,
  });
  res.json({ workouts: workouts.map(toWorkout) });
}));

/**
 * POST /api/workouts  (dipanggil saat sesi latihan selesai)
 * { name, durationMinutes, scheduleId?, date?, volumeKg?, completedSets?, totalSets? }
 * Server yang menghitung poin dan bonus streak.
 */
router.post('/', wrap(async (req, res) => {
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

  const userId = req.user.id;

  const result = await prisma.$transaction(async (tx) => {
    const schedules = await tx.schedule.findMany({ where: { userId, isActive: true }, select: { days: true } });
    const scheduledDays = new Set();
    schedules.forEach((s) => s.days.split(',').filter(Boolean).forEach((d) => scheduledDays.add(d)));

    const base = points.sessionPoints(streak.isScheduled(date, scheduledDays));
    const awarded = [base];

    const workout = await tx.workout.create({
      data: { userId, scheduleId, name, date, durationMinutes, volumeKg, completedSets, totalSets, pointsEarned: 0 },
    });

    // Bonus streak hanya diberikan untuk sesi hari ini, dan sekali per tanggal per jenis bonus.
    let info = { current: 0, longest: 0 };
    const allWorkouts = await tx.workout.findMany({ where: { userId }, select: { date: true } });
    info = streak.streakInfo(allWorkouts, scheduledDays, today);
    if (date === today) {
      for (const bonus of points.streakBonuses(info.current)) {
        const already = await tx.pointEntry.findFirst({ where: { userId, date, reason: bonus.reason } });
        if (!already) awarded.push(bonus);
      }
    }

    await tx.pointEntry.createMany({
      data: awarded.map((a) => ({ userId, date, reason: a.reason, points: a.points })),
    });
    const earned = awarded.reduce((sum, a) => sum + a.points, 0);
    const saved = await tx.workout.update({ where: { id: workout.id }, data: { pointsEarned: earned } });

    const total = await tx.pointEntry.aggregate({ where: { userId }, _sum: { points: true } });
    return { saved, awarded, info, totalPoints: total._sum.points || 0 };
  });

  res.status(201).json({
    workout: toWorkout(result.saved),
    pointsAwarded: result.awarded.map(toPointEntry),
    totalPoints: result.totalPoints,
    streak: result.info,
  });
}));

module.exports = router;
