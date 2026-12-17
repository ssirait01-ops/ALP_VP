const prisma = require('../db');

async function total(userId) {
  const result = await prisma.pointEntry.aggregate({ where: { userId }, _sum: { points: true } });
  return result._sum.points || 0;
}

const list = (userId, limit) => prisma.pointEntry.findMany({
  where: { userId },
  orderBy: [{ date: 'desc' }, { createdAt: 'desc' }],
  take: limit,
});

async function totalsByUser(userIds, sinceDate) {
  const rows = await prisma.pointEntry.groupBy({
    by: ['userId'],
    where: { userId: { in: userIds }, ...(sinceDate && { date: { gte: sinceDate } }) },
    _sum: { points: true },
  });
  return new Map(rows.map((row) => [row.userId, row._sum.points || 0]));
}

module.exports = { total, list, totalsByUser };
