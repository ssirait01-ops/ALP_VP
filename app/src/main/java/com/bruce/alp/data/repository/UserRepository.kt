package com.bruce.alp.data.repository

import com.bruce.alp.data.model.FitnessLevel
import com.bruce.alp.data.model.GymGoal
import com.bruce.alp.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Sumber data dummy untuk fitur akun & profil.
 *
 * Semua data hanya hidup selama proses aplikasi berjalan (tanpa database /
 * backend). Saat backend asli sudah ada, ganti isi fungsi-fungsi di sini
 * dengan panggilan repository/API — ViewModel tidak perlu diubah banyak.
 */
object DummyUserRepository {

    private val demoCurrentUser = UserProfile(
        username = "steven_lifts",
        bio = "Musim bulking, tanpa alasan untuk bolos. Fokus latihan compound dan asupan protein yang cukup. 🏋️",
        photoUrl = null,
        goal = GymGoal.BULKING,
        level = FitnessLevel.INTERMEDIATE,
        favoriteGym = "FitPlus Gym — Jakarta",
        postsCount = 24,
        followersCount = 1_248,
        followingCount = 186,
        currentStreak = 12,
    )

    private val demoOtherUsers = listOf(
        UserProfile(
            username = "rizky_pratama",
            bio = "Cutting perlahan. Hari push adalah hari terbaik dalam seminggu.",
            goal = GymGoal.CUTTING,
            level = FitnessLevel.ADVANCED,
            favoriteGym = "Barbell Society",
            postsCount = 48,
            followersCount = 3_402,
            followingCount = 210,
            currentStreak = 27,
        ),
        UserProfile(
            username = "dinda.fit",
            bio = "Maintain dan latihan mobilitas. Klub deadlift 100 kg. 💪",
            goal = GymGoal.MAINTAIN,
            level = FitnessLevel.INTERMEDIATE,
            favoriteGym = "Gym Nation Senayan",
            postsCount = 31,
            followersCount = 2_115,
            followingCount = 340,
            currentStreak = 9,
        ),
        UserProfile(
            username = "budi_strong",
            bio = "Pemula yang konsisten. Setiap set dihitung.",
            goal = GymGoal.BULKING,
            level = FitnessLevel.BEGINNER,
            favoriteGym = "Home Gym",
            postsCount = 6,
            followersCount = 128,
            followingCount = 94,
            currentStreak = 4,
        ),
    )

    private val _currentUser = MutableStateFlow(demoCurrentUser)
    val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

    private val _users = MutableStateFlow(
        (listOf(demoCurrentUser) + demoOtherUsers).associateBy { it.username },
    )
    val users: StateFlow<Map<String, UserProfile>> = _users.asStateFlow()

    /** Dummy login: selalu mengembalikan user demo utama. */
    fun login() {
        _currentUser.value = demoCurrentUser
        _users.update { it + (demoCurrentUser.username to demoCurrentUser) }
    }

    /** Dummy register: membuat profil baru di memori lalu langsung login. */
    fun register(username: String) {
        val newUser = UserProfile(
            username = username,
            bio = "",
            goal = GymGoal.MAINTAIN,
            level = FitnessLevel.BEGINNER,
            favoriteGym = "",
        )
        _currentUser.value = newUser
        _users.update { it + (newUser.username to newUser) }
    }

    /** Dipakai saat halaman edit profil menekan Simpan. */
    fun updateCurrentUser(profile: UserProfile) {
        val previousUsername = _currentUser.value.username
        _currentUser.value = profile
        _users.update { users ->
            (users - previousUsername) + (profile.username to profile)
        }
    }

    fun findUser(username: String): UserProfile? = _users.value[username]

    /** Menyimpan profil dari server (profil teman, hasil follow) ke daftar user lokal. */
    fun upsertUser(profile: UserProfile) {
        _users.update { it + (profile.username to profile) }
        if (profile.username == _currentUser.value.username) {
            _currentUser.value = profile.copy(isFollowing = false)
        }
    }

    /**
     * Dipakai setelah login/register ke server: profil asli menjadi user aktif dan
     * user dummy dibuang, supaya yang tampil hanya akun sungguhan.
     */
    fun signIn(profile: UserProfile) {
        _currentUser.value = profile
        _users.value = mapOf(profile.username to profile)
    }

    /** Username contoh untuk membuka halaman OtherUserProfileScreen. */
    fun previewUsernameFor(currentUsername: String): String? =
        _users.value.values.firstOrNull { it.username != currentUsername }?.username

    /** Toggle follow + sinkronkan jumlah following di profil sendiri. */
    fun toggleFollow(username: String) {
        val target = _users.value[username] ?: return
        if (target.username == _currentUser.value.username) return

        val nowFollowing = !target.isFollowing
        val updatedTarget = target.copy(
            isFollowing = nowFollowing,
            followersCount = (target.followersCount + if (nowFollowing) 1 else -1).coerceAtLeast(0),
        )
        _users.update { it + (username to updatedTarget) }

        val me = _currentUser.value
        _currentUser.value = me.copy(
            followingCount = (me.followingCount + if (nowFollowing) 1 else -1).coerceAtLeast(0),
        )
        _users.update { it + (me.username to _currentUser.value) }
    }
}
