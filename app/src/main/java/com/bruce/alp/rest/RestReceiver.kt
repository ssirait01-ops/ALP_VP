package com.bruce.alp.rest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Dipanggil AlarmManager saat waktu istirahat habis, termasuk saat aplikasi sudah ditutup. */
class RestReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Layar sesi sedang dilihat: pop up di layar sudah memberi tahu, tidak perlu notifikasi.
        if (RestSessionState.isUserWatchingSession) return
        RestNotifier.showFinished(context)
    }
}
