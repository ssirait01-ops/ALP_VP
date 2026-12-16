const test = require('node:test');
const assert = require('node:assert/strict');
const v = require('../src/utils/validate');

const base = { name: 'Push', days: ['MONDAY'], time: '18:00', exercises: [{ name: 'Bench', sets: 3, reps: 8 }] };

test('scheduleBody menerima id dari aplikasi', () => {
  assert.equal(v.scheduleBody({ ...base, id: 'abc-123_x.y' }).id, 'abc-123_x.y');
  assert.equal(v.scheduleBody(base).id, undefined);
});

test('scheduleBody menolak id dengan karakter aneh', () => {
  assert.throws(() => v.scheduleBody({ ...base, id: 'a/b' }), /id hanya boleh/);
  assert.throws(() => v.scheduleBody({ ...base, id: '' }), /id/);
});

test('scheduleId memeriksa id dari URL', () => {
  assert.equal(v.scheduleId('7'), '7');
  assert.throws(() => v.scheduleId('a b'), /id hanya boleh/);
});
