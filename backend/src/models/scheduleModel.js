const prisma = require('../db');

const include = { exercises: true };

function exerciseRows(exercises) {
  return exercises.map((e, index) => ({
    position: index,
    name: e.name,
    sets: e.sets,
    reps: e.reps,
    exerciseId: e.exerciseId,
  }));
}

/**
 * Id dari aplikasi (mis. "1" atau UUID) bisa sama di dua akun, sedangkan id di database harus unik.
 * Karena itu id dari aplikasi disimpan sebagai "<userId>_<id>"; jadwal buatan server memakai id cuid biasa.
 */
const storedId = (userId, id) => `${userId}_${id}`;

const listForUser = (userId) => prisma.schedule.findMany({
  where: { userId },
  include,
  orderBy: { createdAt: 'asc' },
});

const findOwned = (id, userId) => prisma.schedule.findFirst({
  where: { userId, id: { in: [id, storedId(userId, id)] } },
  include,
});

const create = (userId, body, id) => prisma.schedule.create({
  data: {
    ...(id && { id: storedId(userId, id) }),
    userId,
    name: body.name,
    days: body.days.join(','),
    time: body.time,
    isActive: body.isActive ?? true,
    reminderEnabled: body.reminderEnabled ?? true,
    exercises: { create: exerciseRows(body.exercises) },
  },
  include,
});

async function replace(existing, body) {
  const [, schedule] = await prisma.$transaction([
    prisma.scheduleExercise.deleteMany({ where: { scheduleId: existing.id } }),
    prisma.schedule.update({
      where: { id: existing.id },
      data: {
        name: body.name,
        days: body.days.join(','),
        time: body.time,
        ...(body.isActive !== undefined && { isActive: body.isActive }),
        ...(body.reminderEnabled !== undefined && { reminderEnabled: body.reminderEnabled }),
        exercises: { create: exerciseRows(body.exercises) },
      },
      include,
    }),
  ]);
  return schedule;
}

const setActive = (id, isActive) => prisma.schedule.update({ where: { id }, data: { isActive }, include });
const remove = (id) => prisma.schedule.delete({ where: { id } });

/** Hari-hari latihan = gabungan hari dari semua jadwal aktif milik user. */
async function getScheduledDays(userId) {
  const schedules = await prisma.schedule.findMany({
    where: { userId, isActive: true },
    select: { days: true },
  });
  const days = new Set();
  schedules.forEach((s) => s.days.split(',').filter(Boolean).forEach((d) => days.add(d)));
  return days;
}

module.exports = { listForUser, findOwned, create, replace, setActive, remove, getScheduledDays };
