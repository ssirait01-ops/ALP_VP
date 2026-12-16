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
    // Pola rute sesi: scheduleId opsional (tanpa scheduleId = sesi demo dari tab Gerakan).
    const val WORKOUT_SESSION_ROUTE = "workout_session?scheduleId={scheduleId}"
    const val SCHEDULE_DETAIL = "schedule_detail/{scheduleId}"

    const val ARG_USERNAME = "username"
    const val ARG_EXERCISE_ID = "exerciseId"

    const val SCHEDULE_ADD = "schedule_add"
    const val SCHEDULE_RECOMMEND = "schedule_recommend"
    const val SCHEDULE_EDIT = "schedule_edit/{scheduleId}"
    const val REMINDER_SETTINGS = "reminder_settings"
    const val ARG_SCHEDULE_ID = "scheduleId"

    // Fitur progres, kalender, poin & streak
    const val PROGRESS = "progress"
    const val CALENDAR = "calendar"
    const val POINTS_STREAK = "points_streak"

    fun scheduleEdit(id: String): String = "schedule_edit/${Uri.encode(id)}"

    fun userProfile(username: String): String = "user/${Uri.encode(username)}"

    fun scheduleDetail(id: String): String = "schedule_detail/${Uri.encode(id)}"

    fun workoutSession(scheduleId: String): String = "workout_session?scheduleId=${Uri.encode(scheduleId)}"

    fun exerciseDetail(exerciseId: String): String = "exercise/${Uri.encode(exerciseId)}"
}
