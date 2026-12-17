/** Bentuk JSON akun yang dibaca aplikasi. */
function toUser(user, extra = {}) {
  return {
    id: user.id,
    username: user.username,
    bio: user.bio,
    photoUrl: user.photoUrl,
    goal: user.goal,
    level: user.level,
    favoriteGym: user.favoriteGym,
    postsCount: 0,
    followersCount: 0,
    followingCount: 0,
    currentStreak: 0,
    isFollowing: false,
    ...extra,
  };
}

/** Data akun yang aman dibagikan ke teman (tanpa email). */
function toPublicUser(user) {
  return {
    username: user.username,
    bio: user.bio,
    photoUrl: user.photoUrl,
    goal: user.goal,
    level: user.level,
    favoriteGym: user.favoriteGym,
  };
}

module.exports = { toUser, toPublicUser };
