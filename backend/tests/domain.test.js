const test = require('node:test');
const assert = require('node:assert/strict');
const dates = require('../src/utils/dates');
const streak = require('../src/domain/streak');
const points = require('../src/domain/points');
const progress = require('../src/domain/progress');
const v = require('../src/utils/validate');

// 2026-12-14 adalah hari Senin.
const MON_WED_FRI = new Set(['MONDAY', 'WEDNESDAY', 'FRIDAY']);

test('dates: hari dalam minggu dan awal minggu', () => {
  assert.equal(dates.dayOfWeek('2026-12-14'), 'MONDAY');
  assert.equal(dates.dayOfWeek('2026-12-20'), 'SUNDAY');
  assert.equal(dates.mondayOf('2026-12-20'), '2026-12-14');
  assert.equal(dates.mondayOf('2026-12-14'), '2026-12-14');
  assert.equal(dates.addDays('2026-12-31', 1), '2027-01-01');
});

test('streak: hari istirahat tidak memutus streak', () => {
  const completed = new Set(['2026-12-09', '2026-12-11', '2026-12-14']); // Rab, Jum, Sen
  assert.equal(streak.currentStreak(completed, MON_WED_FRI, '2026-12-14'), 3);
});

test('streak: satu hari terjadwal terlewat memutus streak', () => {
  const completed = new Set(['2026-12-09', '2026-12-14']); // Jum 11 terlewat
  assert.equal(streak.currentStreak(completed, MON_WED_FRI, '2026-12-14'), 1);
});

test('streak: sesi hari ini yang belum dikerjakan tidak memutus streak', () => {
  const completed = new Set(['2026-12-09', '2026-12-11']);
  assert.equal(streak.currentStreak(completed, MON_WED_FRI, '2026-12-14'), 2);
});

test('streak: tanpa hari terjadwal hasilnya 0', () => {
  assert.equal(streak.currentStreak(new Set(['2026-12-14']), new Set(), '2026-12-14'), 0);
});

test('streak: longest streak', () => {
  const completed = new Set(['2026-11-30', '2026-12-02', '2026-12-04', '2026-12-09', '2026-12-11']);
  // Sen 30/11, Rab 2, Jum 4 -> 3; Sen 7 terlewat; Rab 9, Jum 11 -> 2.
  assert.equal(streak.longestStreak(completed, MON_WED_FRI, '2026-12-14'), 3);
});

test('streak: kepatuhan bulanan tidak menghitung hari ini yang belum selesai', () => {
  const workouts = [{ date: '2026-12-02' }, { date: '2026-12-04' }];
  const result = streak.monthCompliance(workouts, MON_WED_FRI, '2026-12', '2026-12-07');
  // Terjadwal sebelum 7 Des: Sen... 2 (Rab), 4 (Jum) -> keduanya selesai.
  assert.equal(result.completedSessions, 2);
  assert.equal(result.missedSessions, 0);
  assert.equal(result.compliance, 1);
});

test('streak: status minggu berjalan', () => {
  const week = streak.statusesForWeek(new Set(['2026-12-14']), MON_WED_FRI, '2026-12-16');
  assert.equal(week.length, 7);
  assert.equal(week[0].status, 'COMPLETED'); // Sen
  assert.equal(week[1].status, 'REST'); // Sel
  assert.equal(week[2].status, 'SCHEDULED'); // Rab (hari ini, belum selesai)
  assert.equal(week[4].status, 'SCHEDULED'); // Jum
});

test('points: level dan progres', () => {
  assert.equal(points.levelInfo(0).level, 'PEMULA');
  assert.equal(points.levelInfo(200).level, 'KONSISTEN');
  assert.equal(points.levelInfo(999).level, 'ATLET');
  const max = points.levelInfo(1500);
  assert.equal(max.level, 'LEGENDA');
  assert.equal(max.nextLevelMinPoints, null);
  assert.equal(max.progress, 1);
  assert.equal(points.levelInfo(100).progress, 0.5);
});

test('points: bonus streak', () => {
  assert.deepEqual(points.streakBonuses(6), []);
  assert.equal(points.streakBonuses(7)[0].reason, 'STREAK_BONUS_7');
  assert.deepEqual(points.streakBonuses(30).map((b) => b.reason), ['MILESTONE_30']); // 30 bukan kelipatan 7
  assert.equal(points.streakBonuses(210).length, 2); // kelipatan 7 dan 30
});

test('progress: ringkasan dan agregasi mingguan', () => {
  const workouts = [
    { date: '2026-12-14', durationMinutes: 60, volumeKg: 5000 },
    { date: '2026-12-08', durationMinutes: 50, volumeKg: 4000 },
  ];
  const weekly = progress.weeklyProgress(workouts, 2, '2026-12-16');
  assert.equal(weekly.length, 2);
  assert.equal(weekly[1].sessions, 1);
  assert.equal(weekly[0].volumeKg, 4000);
  const sum = progress.summary(workouts, 4);
  assert.equal(sum.totalMinutes, 110);
  assert.equal(sum.averageSessionsPerWeek, 0.5);
});

test('validate: body jadwal', () => {
  const ok = v.scheduleBody({
    name: ' Push ',
    days: ['MONDAY', 'MONDAY', 'FRIDAY'],
    time: '18:00',
    exercises: [{ name: 'Bench Press', sets: 3, reps: 10, exerciseId: null }],
  });
  assert.equal(ok.name, 'Push');
  assert.deepEqual(ok.days, ['MONDAY', 'FRIDAY']);
  assert.throws(() => v.scheduleBody({ name: 'x', days: [], time: '18:00' }), /hari/);
  assert.throws(() => v.scheduleBody({ name: 'x', days: ['MONDAY'], time: '25:00' }), /Jam/);
  assert.throws(() => v.scheduleBody({ name: 'x', days: ['FUNDAY'], time: '18:00' }), /Hari/);
  assert.throws(
    () => v.scheduleBody({ name: 'x', days: ['MONDAY'], time: '18:00', exercises: [{ name: 'a', sets: 0, reps: 5 }] }),
    /sets/,
  );
});

test('validate: auth', () => {
  assert.equal(v.email(' A@B.com '), 'a@b.com');
  assert.throws(() => v.email('bukan-email'), /email/i);
  assert.throws(() => v.password('123'), /6/);
  assert.throws(() => v.username('a b'), /Username/);
  assert.equal(v.date('2026-12-14'), '2026-12-14');
  assert.throws(() => v.date('14-12-2026'), /YYYY-MM-DD/);
});
