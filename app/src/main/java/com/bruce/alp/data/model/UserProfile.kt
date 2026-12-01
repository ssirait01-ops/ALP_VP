package com.bruce.alp.data.model

/**
 * Model profil pengguna. Semua data masih dummy dan disimpan di memori
 * (lihat DummyUserRepository), jadi nanti gampang diganti dengan API asli.
 */
data class UserProfile(
    val username: String,
    val bio: String = "",
    val photoUrl: String? = null,
    val goal: GymGoal = GymGoal.MAINTAIN,
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val favoriteGym: String = "",
    val postsCount: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val currentStreak: Int = 0,
    val isFollowing: Boolean = false,
)

enum class GymGoal {
    BULKING,
    CUTTING,
    MAINTAIN,
}

enum class FitnessLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
}
