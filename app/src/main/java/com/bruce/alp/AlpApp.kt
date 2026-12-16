package com.bruce.alp

import android.app.Application
import com.bruce.alp.data.remote.TokenStore
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.reminder.ReminderNotifier
import com.bruce.alp.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Class Application dipakai OS setiap proses aplikasi dibuat, termasuk saat
 * alarm membangunkan aplikasi yang sudah ditutup (Activity tidak ada).
 * Karena itu repository dan channel notifikasi disiapkan di sini, bukan di MainActivity.
 */
class AlpApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        ScheduleRepository.init(this)
        TokenStore.init(this)
        ReminderNotifier.createChannel(this)

        // Setiap jadwal atau pengaturan berubah, semua alarm dipasang ulang.
        val scheduler = ReminderScheduler(this)
        appScope.launch {
            combine(ScheduleRepository.schedules, ScheduleRepository.settings) { _, _ -> }
                .collect { scheduler.syncAll() }
        }
    }
}
