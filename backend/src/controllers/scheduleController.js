const scheduleModel = require('../models/scheduleModel');
const { HttpError } = require('../utils/httpError');
const v = require('../utils/validate');
const { toSchedule } = require('../views/scheduleView');

async function findOwnedOrFail(id, userId) {
  const schedule = await scheduleModel.findOwned(id, userId);
  if (!schedule) throw new HttpError(404, 'Jadwal tidak ditemukan.');
  return schedule;
}

async function list(req, res) {
  const schedules = await scheduleModel.listForUser(req.user.id);
  res.json({ schedules: schedules.map(toSchedule) });
}

async function create(req, res) {
  const body = v.scheduleBody(req.body);
  if (body.id) {
    const existing = await scheduleModel.findOwned(body.id, req.user.id);
    if (existing) return res.json({ schedule: toSchedule(await scheduleModel.replace(existing, body)) });
  }
  const schedule = await scheduleModel.create(req.user.id, body, body.id);
  return res.status(201).json({ schedule: toSchedule(schedule) });
}

async function show(req, res) {
  res.json({ schedule: toSchedule(await findOwnedOrFail(req.params.id, req.user.id)) });
}

async function upsert(req, res) {
  const body = v.scheduleBody(req.body);
  const existing = await scheduleModel.findOwned(req.params.id, req.user.id);
  if (existing) return res.json({ schedule: toSchedule(await scheduleModel.replace(existing, body)) });

  v.scheduleId(req.params.id);
  const schedule = await scheduleModel.create(req.user.id, body, req.params.id);
  return res.status(201).json({ schedule: toSchedule(schedule) });
}

async function setActive(req, res) {
  const existing = await findOwnedOrFail(req.params.id, req.user.id);
  const body = v.requireObject(req.body);
  if (typeof body.isActive !== 'boolean') throw new HttpError(400, 'isActive harus true/false.');
  const schedule = await scheduleModel.setActive(existing.id, body.isActive);
  res.json({ schedule: toSchedule(schedule) });
}

async function remove(req, res) {
  const existing = await findOwnedOrFail(req.params.id, req.user.id);
  await scheduleModel.remove(existing.id);
  res.status(204).end();
}

module.exports = { list, create, show, upsert, setActive, remove };
