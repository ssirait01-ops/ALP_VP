package com.bruce.alp.data.repository

import com.bruce.alp.data.remote.ApiClient
import com.bruce.alp.data.remote.ApiException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Satu baris peringkat mingguan (termasuk diri sendiri). */
data class LeaderboardRow(
    val rank: Int,
    val username: String,
    val photoUrl: String?,
    val isMe: Boolean,
    val weekPoints: Int,
    val sessionsThisWeek: Int,
    val currentStreak: Int,
    val totalPoints: Int,
)

/** Teman yang diikuti beserta statistik latihannya. */
data class FriendStat(
    val username: String,
    val photoUrl: String?,
    val bio: String,
    val goal: String,
    val level: String,
    val favoriteGym: String,
    val totalPoints: Int,
    val pointsLevel: Int,
    val weekPoints: Int,
    val sessionsThisWeek: Int,
    val currentStreak: Int,
    val lastWorkoutDate: String?,
)

/** Aktivitas latihan terbaru dari teman. */
data class FeedItem(
    val username: String,
    val photoUrl: String?,
    val workoutName: String,
    val date: String,
    val durationMinutes: Int,
    val pointsEarned: Int,
)

data class FriendsDashboard(
    val weekStart: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val leaderboard: List<LeaderboardRow> = emptyList(),
    val friends: List<FriendStat> = emptyList(),
    val feed: List<FeedItem> = emptyList(),
)

/** Hasil pencarian akun. */
data class SearchUser(
    val username: String,
    val photoUrl: String?,
    val bio: String,
    val isFollowing: Boolean,
)

/** Endpoint teman (api/friends): dashboard teman, cari akun, follow, dan unfollow. */
object FriendsRepository {

    suspend fun dashboard(): FriendsDashboard {
        val json = ApiClient.request("GET", "friends/dashboard")
            ?: throw ApiException("Server tidak mengirim data.")
        try {
            return FriendsDashboard(
                weekStart = json.optString("weekStart"),
                followersCount = json.optInt("followersCount"),
                followingCount = json.optInt("followingCount"),
                leaderboard = json.list("leaderboard") {
                    LeaderboardRow(
                        rank = it.optInt("rank"),
                        username = it.getString("username"),
                        photoUrl = it.photo(),
                        isMe = it.optBoolean("isMe"),
                        weekPoints = it.optInt("weekPoints"),
                        sessionsThisWeek = it.optInt("sessionsThisWeek"),
                        currentStreak = it.optInt("currentStreak"),
                        totalPoints = it.optInt("totalPoints"),
                    )
                },
                friends = json.list("friends") {
                    val user = it.getJSONObject("user")
                    FriendStat(
                        username = user.getString("username"),
                        photoUrl = user.photo(),
                        bio = user.optString("bio"),
                        goal = user.optString("goal"),
                        level = user.optString("level"),
                        favoriteGym = user.optString("favoriteGym"),
                        totalPoints = it.optInt("totalPoints"),
                        pointsLevel = it.optInt("pointsLevel", 1),
                        weekPoints = it.optInt("weekPoints"),
                        sessionsThisWeek = it.optInt("sessionsThisWeek"),
                        currentStreak = it.optInt("currentStreak"),
                        lastWorkoutDate = if (it.isNull("lastWorkoutDate")) null else it.optString("lastWorkoutDate"),
                    )
                },
                feed = json.list("feed") {
                    val user = it.getJSONObject("user")
                    val workout = it.getJSONObject("workout")
                    FeedItem(
                        username = user.getString("username"),
                        photoUrl = user.photo(),
                        workoutName = workout.optString("name"),
                        date = workout.optString("date"),
                        durationMinutes = workout.optInt("durationMinutes"),
                        pointsEarned = workout.optInt("pointsEarned"),
                    )
                },
            )
        } catch (e: JSONException) {
            throw ApiException("Respons server tidak bisa dibaca.")
        }
    }

    suspend fun search(query: String): List<SearchUser> {
        val q = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        val json = ApiClient.request("GET", "friends/search?q=$q")
            ?: throw ApiException("Server tidak mengirim data.")
        try {
            return json.list("users") {
                SearchUser(
                    username = it.getString("username"),
                    photoUrl = it.photo(),
                    bio = it.optString("bio"),
                    isFollowing = it.optBoolean("isFollowing"),
                )
            }
        } catch (e: JSONException) {
            throw ApiException("Respons server tidak bisa dibaca.")
        }
    }

    /** Follow ([follow] = true) atau unfollow. Profil target dari server ikut diperbarui di repository lokal. */
    suspend fun setFollowing(username: String, follow: Boolean) {
        val path = "friends/${java.net.URLEncoder.encode(username, "UTF-8")}/follow"
        val json = ApiClient.request(if (follow) "POST" else "DELETE", path)
        json?.optJSONObject("user")?.let { DummyUserRepository.upsertUser(AuthRepository.parseUser(it)) }
        // Jumlah following milik sendiri berubah, jadi profil sendiri disegarkan.
        runCatching {
            ApiClient.request("GET", "me")?.optJSONObject("user")
                ?.let { DummyUserRepository.updateCurrentUser(AuthRepository.parseUser(it)) }
        }
    }

    private fun <T> JSONObject.list(key: String, parse: (JSONObject) -> T): List<T> {
        val array: JSONArray = optJSONArray(key) ?: return emptyList()
        return List(array.length()) { parse(array.getJSONObject(it)) }
    }

    private fun JSONObject.photo(): String? =
        if (isNull("photoUrl")) null else optString("photoUrl").ifBlank { null }
}
