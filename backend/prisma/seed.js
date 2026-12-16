// Mengisi data demo: npm run seed
// Login demo: demo@alp.test / password123
const bcrypt = require('bcryptjs');
const prisma = require('../src/db');

async function main() {
  const email = 'demo@alp.test';
  await prisma.user.deleteMany({ where: { email } });

  const user = await prisma.user.create({
    data: {
      email,
      username: 'demo_user',
      passwordHash: await bcrypt.hash('password123', 10),
      bio: 'Akun demo untuk pengujian.',
      goal: 'BULKING',
      level: 'INTERMEDIATE',
      favoriteGym: 'Home Gym',
    },
  });

  const schedules = [
    {
      name: 'Push (Dorong)',
      days: 'MONDAY',
      exercises: [
        { name: 'Barbell Bench Press', sets: 4, reps: 8 },
        { name: 'Dumbbell Shoulder Press', sets: 3, reps: 10 },
      ],
    },
    {
      name: 'Pull (Tarik)',
      days: 'WEDNESDAY',
      exercises: [
        { name: 'Lat Pulldown', sets: 4, reps: 10 },
        { name: 'Barbell Bent Over Row', sets: 3, reps: 8 },
      ],
    },
    {
      name: 'Legs (Kaki)',
      days: 'FRIDAY',
      exercises: [
        { name: 'Barbell Squat', sets: 4, reps: 8 },
        { name: 'Leg Press', sets: 3, reps: 10 },
      ],
    },
  ];

  for (const item of schedules) {
    await prisma.schedule.create({
      data: {
        userId: user.id,
        name: item.name,
        days: item.days,
        time: '18:00',
        exercises: { create: item.exercises.map((e, position) => ({ position, ...e })) },
      },
    });
  }

  console.log('Seed selesai. Login: demo@alp.test / password123');
}

main()
  .catch((error) => {
    console.error(error);
    process.exitCode = 1;
  })
  .finally(() => prisma.$disconnect());
