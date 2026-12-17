package com.bruce.alp.rest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Dipanggil AlarmManager saat waktu istirahat habis, termasuk saat aplikasi sudah ditutup. */
class RestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (RestSessionState.isUserWatchingSession) return
        RestNotifier.showFinished(context)
    }
}
