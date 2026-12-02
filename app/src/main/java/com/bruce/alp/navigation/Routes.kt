package com.bruce.alp.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val USER_PROFILE = "user/{username}"

    // Tab navbar bawah
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val EXERCISES = "exercises"
    const val FRIENDS = "friends"

    // Panduan gerakan dan sesi latihan
    const val EXERCISE_DETAIL = "exercise/{exerciseId}"
    const val WORKOUT_SESSION = "workout_session"

    const val ARG_USERNAME = "username"
    const val ARG_EXERCISE_ID = "exerciseId"

    fun userProfile(username: String): String = "user/${Uri.encode(username)}"

    fun exerciseDetail(exerciseId: String): String = "exercise/${Uri.encode(exerciseId)}"
}
