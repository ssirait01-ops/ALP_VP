package com.bruce.alp.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val USER_PROFILE = "user/{username}"

    const val ARG_USERNAME = "username"

    const val SCHEDULE = "schedule"
    const val SCHEDULE_ADD = "schedule_add"
    const val SCHEDULE_EDIT = "schedule_edit/{scheduleId}"
    const val REMINDER_SETTINGS = "reminder_settings"
    const val ARG_SCHEDULE_ID = "scheduleId"

    fun scheduleEdit(id: String): String = "schedule_edit/${Uri.encode(id)}"

    fun userProfile(username: String): String = "user/${Uri.encode(username)}"
}
