const prisma = require('../db');

const key = (followerId, followingId) => ({ followerId_followingId: { followerId, followingId } });

const countFollowers = (userId) => prisma.follow.count({ where: { followingId: userId } });
const countFollowing = (userId) => prisma.follow.count({ where: { followerId: userId } });
const find = (followerId, followingId) => prisma.follow.findUnique({ where: key(followerId, followingId) });

const listFollowing = (followerId) => prisma.follow.findMany({
  where: { followerId },
  include: { following: true },
  orderBy: { createdAt: 'desc' },
});

const followingIds = async (followerId) => {
  const rows = await prisma.follow.findMany({ where: { followerId }, select: { followingId: true } });
  return new Set(rows.map((row) => row.followingId));
};

const follow = (followerId, followingId) => prisma.follow.upsert({
  where: key(followerId, followingId),
  create: { followerId, followingId },
  update: {},
});

const unfollow = (followerId, followingId) => prisma.follow.deleteMany({ where: { followerId, followingId } });

module.exports = { countFollowers, countFollowing, find, listFollowing, followingIds, follow, unfollow };
