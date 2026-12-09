package com.bruce.alp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.navigation.AppNavGraph
import com.bruce.alp.reminder.ReminderNotifier
import com.bruce.alp.reminder.ReminderScheduler
import com.bruce.alp.ui.theme.ALPTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ScheduleRepository.init(applicationContext)
        ExerciseRepository.init(applicationContext)
        ReminderNotifier.createChannel(applicationContext)

        val scheduler = ReminderScheduler(applicationContext)
        appScope.launch {
            combine(ScheduleRepository.schedules, ScheduleRepository.settings) { _, _ -> }
                .collect { scheduler.syncAll() }
        }

        setContent {
            ALPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavGraph()
                }
            }
        }
    }
}
