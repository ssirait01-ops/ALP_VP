const express = require('express');
const prisma = require('../db');
const { wrap } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { toSchedule } = require('../services/serializers');

const router = express.Router();
router.use(requireAuth);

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
function storedId(userId, id) {
  return `${userId}_${id}`;
}

async function findOwned(id, userId) {
  return prisma.schedule.findFirst({
    where: { userId, id: { in: [id, storedId(userId, id)] } },
    include,
  });
}

async function findOwnedOrFail(id, userId) {
  const schedule = await findOwned(id, userId);
  if (!schedule) throw new HttpError(404, 'Jadwal tidak ditemukan.');
  return schedule;
}

async function updateSchedule(existing, body) {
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

function createSchedule(userId, body, id) {
  return prisma.schedule.create({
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
}

// GET /api/schedules
router.get('/', wrap(async (req, res) => {
  const schedules = await prisma.schedule.findMany({
    where: { userId: req.user.id },
    include,
    orderBy: { createdAt: 'asc' },
  });
  res.json({ schedules: schedules.map(toSchedule) });
}));

// POST /api/schedules  { id?, name, days[], time, exercises[], isActive?, reminderEnabled? }
// Bila [id] sudah ada untuk akun ini, jadwal itu diperbarui (aman dipanggil dua kali).
router.post('/', wrap(async (req, res) => {
  const body = v.scheduleBody(req.body);
  if (body.id) {
    const existing = await findOwned(body.id, req.user.id);
    if (existing) return res.json({ schedule: toSchedule(await updateSchedule(existing, body)) });
  }
  const schedule = await createSchedule(req.user.id, body, body.id);
  return res.status(201).json({ schedule: toSchedule(schedule) });
}));

// GET /api/schedules/:id
router.get('/:id', wrap(async (req, res) => {
  res.json({ schedule: toSchedule(await findOwnedOrFail(req.params.id, req.user.id)) });
}));

// PUT /api/schedules/:id  (mengganti seluruh isi jadwal, termasuk daftar gerakan; dibuat bila belum ada)
router.put('/:id', wrap(async (req, res) => {
  const body = v.scheduleBody(req.body);
  const existing = await findOwned(req.params.id, req.user.id);
  if (existing) return res.json({ schedule: toSchedule(await updateSchedule(existing, body)) });

  v.scheduleId(req.params.id);
  const schedule = await createSchedule(req.user.id, body, req.params.id);
  return res.status(201).json({ schedule: toSchedule(schedule) });
}));

// PATCH /api/schedules/:id/active  { isActive }
router.patch('/:id/active', wrap(async (req, res) => {
  const existing = await findOwnedOrFail(req.params.id, req.user.id);
  const body = v.requireObject(req.body);
  if (typeof body.isActive !== 'boolean') throw new HttpError(400, 'isActive harus true/false.');
  const schedule = await prisma.schedule.update({
    where: { id: existing.id },
    data: { isActive: body.isActive },
    include,
  });
  res.json({ schedule: toSchedule(schedule) });
}));

// DELETE /api/schedules/:id
router.delete('/:id', wrap(async (req, res) => {
  const existing = await findOwnedOrFail(req.params.id, req.user.id);
  await prisma.schedule.delete({ where: { id: existing.id } });
  res.status(204).end();
}));

module.exports = router;
