package com.bruce.alp.rest

/**
 * Status sederhana dalam satu proses aplikasi. Kalau layar sesi sedang dilihat pengguna,
 * pop up di layar sudah cukup, jadi notifikasi istirahat tidak perlu muncul.
 * Saat proses dimatikan, nilainya kembali false, sehingga notifikasi tetap muncul.
 */
object RestSessionState {
    @Volatile
    var appVisible: Boolean = false

    @Volatile
    var sessionOpen: Boolean = false

    val isUserWatchingSession: Boolean
        get() = appVisible && sessionOpen
}
