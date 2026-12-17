/** Bentuk JSON jadwal. Awalan "<userId>_" pada id dibuang agar sama dengan id di aplikasi. */
function toSchedule(schedule) {
  const exercises = [...(schedule.exercises || [])]
    .sort((a, b) => a.position - b.position)
    .map((e) => ({ name: e.name, sets: e.sets, reps: e.reps, exerciseId: e.exerciseId }));

  const prefix = `${schedule.userId}_`;
  const id = schedule.userId && schedule.id.startsWith(prefix) ? schedule.id.slice(prefix.length) : schedule.id;
  return {
    id,
    name: schedule.name,
    days: schedule.days ? schedule.days.split(',') : [],
    time: schedule.time,
    exercises,
    isActive: schedule.isActive,
    reminderEnabled: schedule.reminderEnabled,
    updatedAtMillis: schedule.updatedAt.getTime(),
  };
}

module.exports = { toSchedule };
