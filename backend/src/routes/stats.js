const express = require('express');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const dates = require('../utils/dates');
const streak = require('../domain/streak');
const points = require('../domain/points');
const progress = require('../domain/progress');
const { getScheduledDays } = require('../services/userData');
const { toWorkout, toPointEntry } = require('../services/serializers');

const router = express.Router();
router.use(requireAuth);

// GET /api/stats/progress?weeks=12   (weeks: 4 | 8 | 12 | ...)
router.get('/progress', wrap(async (req, res) => {
  const weeks = Math.min(52, Math.max(1, Number.parseInt(req.query.weeks, 10) || 12));
  const today = dates.today();
  const windowStart = dates.addDays(dates.mondayOf(today), -7 * (weeks - 1));

  const workouts = await prisma.workout.findMany({
    where: { userId: req.user.id, date: { gte: windowStart } },
    orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
  });

  res.json({
    weeks,
    summary: progress.summary(workouts, weeks),
    weekly: progress.weeklyProgress(workouts, weeks, today),
    recent: workouts.slice(0, 10).map(toWorkout),
  });
}));

// GET /api/stats/streak
router.get('/streak', wrap(async (req, res) => {
  const today = dates.today();
  const [workouts, scheduledDays] = await Promise.all([
    prisma.workout.findMany({ where: { userId: req.user.id }, select: { date: true } }),
    getScheduledDays(req.user.id),
  ]);
  const completed = streak.completedDates(workouts);
  res.json({
    ...streak.streakInfo(workouts, scheduledDays, today),
    week: streak.statusesForWeek(completed, scheduledDays, today),
  });
}));

// GET /api/stats/points?limit=50   (limit maksimal 1000)
router.get('/points', wrap(async (req, res) => {
  const limit = Math.min(1000, Math.max(1, Number.parseInt(req.query.limit, 10) || 50));
  const [total, entries] = await Promise.all([
    prisma.pointEntry.aggregate({ where: { userId: req.user.id }, _sum: { points: true } }),
    prisma.pointEntry.findMany({
      where: { userId: req.user.id },
      orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
      take: limit,
    }),
  ]);
  const totalPoints = total._sum.points || 0;
  res.json({
    totalPoints,
    level: points.levelInfo(totalPoints),
    entries: entries.map(toPointEntry),
    rules: points.POINTS,
  });
}));

// GET /api/stats/calendar?month=YYYY-MM
router.get('/calendar', wrap(async (req, res) => {
  const today = dates.today();
  const month = typeof req.query.month === 'string' ? req.query.month : today.slice(0, 7);
  if (!/^\d{4}-(0[1-9]|1[0-2])$/.test(month)) {
    throw new HttpError(400, 'month harus berformat YYYY-MM.');
  }

  const [workouts, scheduledDays] = await Promise.all([
    prisma.workout.findMany({ where: { userId: req.user.id } }),
    getScheduledDays(req.user.id),
  ]);
  const completed = streak.completedDates(workouts);

  const [year, monthNumber] = month.split('-').map(Number);
  const days = [];
  for (let day = 1; day <= dates.daysInMonth(year, monthNumber); day++) {
    const date = `${month}-${String(day).padStart(2, '0')}`;
    days.push({
      date,
      status: streak.statusFor(date, completed, scheduledDays, today),
      workouts: workouts
        .filter((w) => w.date === date)
        .map((w) => ({ id: w.id, name: w.name, durationMinutes: w.durationMinutes })),
    });
  }

  res.json({
    month,
    days,
    summary: streak.monthCompliance(workouts, scheduledDays, month, today),
  });
}));

module.exports = router;
