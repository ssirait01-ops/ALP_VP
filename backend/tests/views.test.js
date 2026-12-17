const test = require('node:test');
const assert = require('node:assert/strict');
const { toSchedule } = require('../src/views/scheduleView');
const { toUser, toPublicUser } = require('../src/views/userView');
const friendView = require('../src/views/friendView');

const user = (id, username) => ({ id, username, bio: '', photoUrl: null, goal: 'MAINTAIN', level: 'BEGINNER', favoriteGym: '', email: 'x@y.z' });

test('toSchedule membuang awalan userId dari id', () => {
  const view = toSchedule({
    id: 'u1_7', userId: 'u1', name: 'Push', days: 'MONDAY,FRIDAY', time: '18:00',
    exercises: [{ position: 1, name: 'B', sets: 3, reps: 8, exerciseId: null }, { position: 0, name: 'A', sets: 3, reps: 8, exerciseId: null }],
    isActive: true, reminderEnabled: true, updatedAt: new Date(0),
  });
  assert.equal(view.id, '7');
  assert.deepEqual(view.days, ['MONDAY', 'FRIDAY']);
  assert.deepEqual(view.exercises.map((e) => e.name), ['A', 'B']);
});

test('toUser dan toPublicUser tidak membocorkan email', () => {
  assert.equal(toUser(user('1', 'a')).email, undefined);
  assert.equal(toPublicUser(user('1', 'a')).email, undefined);
});

test('leaderboard diurutkan poin minggu ini lalu sesi', () => {
  const row = (id, name, weekPoints, sessions) => ({
    user: user(id, name), totalPoints: 0, pointsLevel: 1, weekPoints, sessionsThisWeek: sessions, currentStreak: 0, lastWorkoutDate: null,
  });
  const view = friendView.dashboard({
    today: '2026-12-17', weekStart: '2026-12-14', followersCount: 0, feedRows: [], meId: '1',
    stats: [row('1', 'me', 10, 1), row('2', 'budi', 25, 2), row('3', 'ani', 10, 3)],
  });
  assert.deepEqual(view.leaderboard.map((r) => r.username), ['budi', 'ani', 'me']);
  assert.equal(view.leaderboard[2].isMe, true);
  assert.equal(view.followingCount, 2);
});
