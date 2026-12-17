const prisma = require('../db');
const streak = require('../domain/streak');
const points = require('../domain/points');

const list = (userId, limit) => prisma.workout.findMany({
  where: { userId },
  orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
  take: limit,
});

const listSince = (userId, fromDate) => prisma.workout.findMany({
  where: { userId, date: { gte: fromDate } },
  orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
});

const listAll = (userId) => prisma.workout.findMany({ where: { userId } });
const listDates = (userId) => prisma.workout.findMany({ where: { userId }, select: { date: true } });

async function sessionsByUser(userIds, sinceDate) {
  const rows = await prisma.workout.groupBy({
    by: ['userId'],
    where: { userId: { in: userIds }, date: { gte: sinceDate } },
    _count: { _all: true },
  });
  return new Map(rows.map((row) => [row.userId, row._count._all]));
}

async function lastDateByUser(userIds) {
  const rows = await prisma.workout.groupBy({
    by: ['userId'],
    where: { userId: { in: userIds } },
    _max: { date: true },
  });
  return new Map(rows.map((row) => [row.userId, row._max.date]));
}

const feedFor = (userIds, take) => prisma.workout.findMany({
  where: { userId: { in: userIds } },
  orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
  take,
  include: { user: { select: { username: true, photoUrl: true } } },
});

/**
 * Menyimpan sesi latihan beserta poinnya dalam satu transaksi.
 * Server yang menghitung poin sesi dan bonus streak.
 */
function record(userId, input, today) {
  const { scheduleId, name, date, durationMinutes, volumeKg, completedSets, totalSets } = input;

  return prisma.$transaction(async (tx) => {
    const schedules = await tx.schedule.findMany({ where: { userId, isActive: true }, select: { days: true } });
    const scheduledDays = new Set();
    schedules.forEach((s) => s.days.split(',').filter(Boolean).forEach((d) => scheduledDays.add(d)));

    const awarded = [points.sessionPoints(streak.isScheduled(date, scheduledDays))];

    const workout = await tx.workout.create({
      data: { userId, scheduleId, name, date, durationMinutes, volumeKg, completedSets, totalSets, pointsEarned: 0 },
    });

    const allWorkouts = await tx.workout.findMany({ where: { userId }, select: { date: true } });
    const info = streak.streakInfo(allWorkouts, scheduledDays, today);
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
}

module.exports = { list, listSince, listAll, listDates, sessionsByUser, lastDateByUser, feedFor, record };
