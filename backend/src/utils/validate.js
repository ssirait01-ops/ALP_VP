const { HttpError } = require('./httpError');

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
const GOALS = ['BULKING', 'CUTTING', 'MAINTAIN'];
const LEVELS = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'];

const EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const TIME_PATTERN = /^([01]\d|2[0-3]):[0-5]\d$/;
const DATE_PATTERN = /^\d{4}-\d{2}-\d{2}$/;
const ID_PATTERN = /^[A-Za-z0-9._-]+$/;

function bad(message) {
  return new HttpError(400, message);
}

function isObject(value) {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}

function requireObject(body) {
  if (!isObject(body)) throw bad('Body harus berupa objek JSON.');
  return body;
}

/** String wajib, di-trim, dengan batas panjang. */
function requiredString(value, label, { min = 1, max = 100 } = {}) {
  if (typeof value !== 'string') throw bad(`${label} wajib diisi.`);
  const trimmed = value.trim();
  if (trimmed.length < min) throw bad(`${label} wajib diisi.`);
  if (trimmed.length > max) throw bad(`${label} maksimal ${max} karakter.`);
  return trimmed;
}

/** String opsional: undefined dibiarkan, selain itu divalidasi. */
function optionalString(value, label, { max = 200 } = {}) {
  if (value === undefined) return undefined;
  if (typeof value !== 'string') throw bad(`${label} harus berupa teks.`);
  const trimmed = value.trim();
  if (trimmed.length > max) throw bad(`${label} maksimal ${max} karakter.`);
  return trimmed;
}

function intInRange(value, label, min, max) {
  if (!Number.isInteger(value) || value < min || value > max) {
    throw bad(`${label} harus bilangan bulat ${min}-${max}.`);
  }
  return value;
}

function oneOf(value, label, allowed) {
  if (!allowed.includes(value)) throw bad(`${label} harus salah satu dari: ${allowed.join(', ')}.`);
  return value;
}

function email(value) {
  const text = requiredString(value, 'Email', { max: 120 }).toLowerCase();
  if (!EMAIL_PATTERN.test(text)) throw bad('Format email tidak valid.');
  return text;
}

function password(value) {
  if (typeof value !== 'string' || value.length === 0) throw bad('Password wajib diisi.');
  if (value.length < 6) throw bad('Password minimal 6 karakter.');
  if (value.length > 100) throw bad('Password terlalu panjang.');
  return value;
}

function username(value) {
  const text = requiredString(value, 'Username', { min: 3, max: 30 });
  if (!/^[A-Za-z0-9._]+$/.test(text)) {
    throw bad('Username hanya boleh huruf, angka, titik, dan garis bawah.');
  }
  return text;
}

function date(value, label = 'Tanggal') {
  if (typeof value !== 'string' || !DATE_PATTERN.test(value) || Number.isNaN(Date.parse(`${value}T00:00:00Z`))) {
    throw bad(`${label} harus berformat YYYY-MM-DD.`);
  }
  return value;
}

/** Id jadwal dari URL (PUT yang membuat jadwal baru). */
function scheduleId(value) {
  const id = requiredString(value, 'id', { max: 100 });
  if (!ID_PATTERN.test(id)) throw bad('id hanya boleh huruf, angka, titik, minus, dan garis bawah.');
  return id;
}

/** Isi jadwal (dipakai untuk membuat dan mengganti jadwal). */
function scheduleBody(body) {
  requireObject(body);
  const name = requiredString(body.name, 'Nama jadwal', { max: 80 });

  if (!Array.isArray(body.days) || body.days.length === 0) throw bad('Pilih minimal satu hari.');
  const days = [...new Set(body.days)];
  days.forEach((day) => oneOf(day, 'Hari', DAYS));

  if (typeof body.time !== 'string' || !TIME_PATTERN.test(body.time)) {
    throw bad('Jam harus berformat 24 jam HH:mm, mis. 18:00.');
  }

  const rawExercises = body.exercises === undefined ? [] : body.exercises;
  if (!Array.isArray(rawExercises)) throw bad('exercises harus berupa array.');
  if (rawExercises.length > 50) throw bad('Maksimal 50 gerakan per jadwal.');
  const exercises = rawExercises.map((item, index) => {
    const label = `Gerakan #${index + 1}`;
    if (!isObject(item)) throw bad(`${label} tidak valid.`);
    let exerciseId = null;
    if (item.exerciseId !== undefined && item.exerciseId !== null) {
      exerciseId = requiredString(item.exerciseId, `${label}: exerciseId`, { max: 100 });
    }
    return {
      name: requiredString(item.name, `${label}: nama`, { max: 120 }),
      sets: intInRange(item.sets, `${label}: sets`, 1, 20),
      reps: intInRange(item.reps, `${label}: reps`, 1, 500),
      exerciseId,
    };
  });

  const result = { name, days, time: body.time, exercises };
  if (body.id !== undefined && body.id !== null) {
    const id = requiredString(body.id, 'id', { max: 100 });
    if (!ID_PATTERN.test(id)) throw bad('id hanya boleh huruf, angka, titik, minus, dan garis bawah.');
    result.id = id;
  }
  if (body.isActive !== undefined) {
    if (typeof body.isActive !== 'boolean') throw bad('isActive harus true/false.');
    result.isActive = body.isActive;
  }
  if (body.reminderEnabled !== undefined) {
    if (typeof body.reminderEnabled !== 'boolean') throw bad('reminderEnabled harus true/false.');
    result.reminderEnabled = body.reminderEnabled;
  }
  return result;
}

module.exports = {
  DAYS,
  GOALS,
  LEVELS,
  requireObject,
  requiredString,
  optionalString,
  intInRange,
  oneOf,
  email,
  password,
  username,
  date,
  scheduleId,
  scheduleBody,
};
