package com.bruce.alp.data.repository

import com.bruce.alp.data.model.FitnessLevel
import com.bruce.alp.data.model.GymGoal
import com.bruce.alp.data.model.UserProfile
import com.bruce.alp.data.remote.ApiClient
import com.bruce.alp.data.remote.ApiException
import com.bruce.alp.data.remote.RemoteSync
import com.bruce.alp.data.remote.TokenStore
import org.json.JSONException
import org.json.JSONObject

/** Login dan register ke backend (POST /api/auth/login dan /api/auth/register). */
object AuthRepository {

    suspend fun login(email: String, password: String): UserProfile {
        authenticate(
            "auth/login",
            JSONObject().put("email", email.trim()).put("password", password),
        )
        // Jadwal, riwayat, poin, dan profil terbaru ditarik dari server.
        RemoteSync.onLoggedIn()
        return DummyUserRepository.currentUser.value
    }

    suspend fun register(email: String, username: String, password: String): UserProfile {
        val profile = authenticate(
            "auth/register",
            JSONObject()
                .put("email", email.trim())
                .put("username", username.trim())
                .put("password", password),
        )
        // Akun baru mulai kosong: jadwal contoh bawaan HP tidak ikut terbawa.
        ScheduleRepository.replaceAll(emptyList())
        DummyProgressRepository.replaceAll(emptyList(), emptyList())
        return profile
    }

    fun logout() {
        TokenStore.clear()
        // Data akun ini dibersihkan dari HP supaya akun berikutnya tidak mewarisinya.
        ScheduleRepository.replaceAll(emptyList())
        DummyProgressRepository.replaceAll(emptyList(), emptyList())
    }

    private suspend fun authenticate(path: String, body: JSONObject): UserProfile {
        val json = ApiClient.request("POST", path, body, token = null)
            ?: throw ApiException("Server tidak mengirim data.")
        try {
            TokenStore.save(json.getString("token"))
            val profile = parseUser(json.getJSONObject("user"))
            // Layar profil membaca DummyUserRepository, jadi diisi dengan user asli dari server.
            DummyUserRepository.signIn(profile)
            return profile
        } catch (e: JSONException) {
            throw ApiException("Respons server tidak bisa dibaca.")
        }
    }

    fun parseUser(json: JSONObject): UserProfile = UserProfile(
        username = json.getString("username"),
        bio = json.optString("bio", ""),
        photoUrl = if (json.isNull("photoUrl")) null else json.optString("photoUrl"),
        goal = runCatching { GymGoal.valueOf(json.optString("goal")) }.getOrDefault(GymGoal.MAINTAIN),
        level = runCatching { FitnessLevel.valueOf(json.optString("level")) }.getOrDefault(FitnessLevel.BEGINNER),
        favoriteGym = json.optString("favoriteGym", ""),
        postsCount = json.optInt("postsCount", 0),
        followersCount = json.optInt("followersCount", 0),
        followingCount = json.optInt("followingCount", 0),
        currentStreak = json.optInt("currentStreak", 0),
        isFollowing = json.optBoolean("isFollowing", false),
    )
}
