const prisma = require('../db');

const findById = (id) => prisma.user.findUnique({ where: { id } });
const findByEmail = (email) => prisma.user.findUnique({ where: { email } });
const findByUsername = (username) => prisma.user.findUnique({ where: { username } });

const findByEmailOrUsername = (email, username) => prisma.user.findFirst({
  where: { OR: [{ email }, { username }] },
  select: { email: true },
});

const isUsernameTaken = async (username, exceptId) => {
  const found = await prisma.user.findFirst({
    where: { username, NOT: { id: exceptId } },
    select: { id: true },
  });
  return Boolean(found);
};

const create = (data) => prisma.user.create({ data });
const update = (id, data) => prisma.user.update({ where: { id }, data });

const search = (excludeId, query, take = 20) => prisma.user.findMany({
  where: { id: { not: excludeId }, ...(query && { username: { contains: query } }) },
  orderBy: { createdAt: 'desc' },
  take,
});

module.exports = {
  findById, findByEmail, findByUsername, findByEmailOrUsername, isUsernameTaken, create, update, search,
};
