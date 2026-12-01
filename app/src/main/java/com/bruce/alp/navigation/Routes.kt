package com.bruce.alp.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val USER_PROFILE = "user/{username}"

    const val ARG_USERNAME = "username"

    fun userProfile(username: String): String = "user/${Uri.encode(username)}"
}
