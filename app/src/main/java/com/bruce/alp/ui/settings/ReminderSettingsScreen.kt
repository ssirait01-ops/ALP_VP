package com.bruce.alp.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.MessageStyle
import com.bruce.alp.data.model.ReminderSettings
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.reminder.ReminderNotifier
import com.bruce.alp.reminder.ReminderType
import java.time.LocalTime

class ReminderSettingsViewModel : ViewModel() {
    val settings = ScheduleRepository.settings

    fun updateBeforeWorkout(enabled: Boolean) {
        ScheduleRepository.updateSettings(settings.value.copy(beforeWorkoutEnabled = enabled))
    }

    fun updateStartWorkout(enabled: Boolean) {
        ScheduleRepository.updateSettings(settings.value.copy(startWorkoutEnabled = enabled))
    }

    fun updateMissedWorkout(enabled: Boolean) {
        ScheduleRepository.updateSettings(settings.value.copy(missedWorkoutEnabled = enabled))
    }

    fun updateMessageStyle(style: MessageStyle) {
        ScheduleRepository.updateSettings(settings.value.copy(messageStyle = style))
    }
}

@Composable
fun ReminderSettingsRoute(
    onBack: () -> Unit,
    viewModel: ReminderSettingsViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ReminderSettingsScreen(
        settings = settings,
        onBack = onBack,
        onBeforeWorkoutChange = viewModel::updateBeforeWorkout,
        onStartWorkoutChange = viewModel::updateStartWorkout,
        onMissedWorkoutChange = viewModel::updateMissedWorkout,
        onMessageStyleChange = viewModel::updateMessageStyle,
        onTestNotification = {
            if (ReminderNotifier.canNotify(context)) {
                val sample = WorkoutSchedule(
                    id = "test",
                    name = "Tes Notifikasi",
                    days = emptySet(),
                    time = LocalTime.now(),
                )
                ReminderNotifier.show(context, sample, ReminderType.AT_START, settings.messageStyle)
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.permission_notification_off),
                    Toast.LENGTH_LONG,
                ).show()
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSettingsScreen(
    settings: ReminderSettings,
    onBack: () -> Unit,
    onBeforeWorkoutChange: (Boolean) -> Unit,
    onStartWorkoutChange: (Boolean) -> Unit,
    onMissedWorkoutChange: (Boolean) -> Unit,
    onMessageStyleChange: (MessageStyle) -> Unit,
    onTestNotification: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reminder_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_before_toggle), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.reminder_before_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.beforeWorkoutEnabled, onCheckedChange = onBeforeWorkoutChange)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_start_toggle), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.reminder_start_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.startWorkoutEnabled, onCheckedChange = onStartWorkoutChange)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_missed_toggle), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.reminder_missed_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.missedWorkoutEnabled, onCheckedChange = onMissedWorkoutChange)
            }

            HorizontalDivider()

            Text(stringResource(R.string.reminder_style_title), style = MaterialTheme.typography.titleMedium)
            MessageStyle.entries.forEach { style ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = settings.messageStyle == style,
                        onClick = { onMessageStyleChange(style) },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (style) {
                            MessageStyle.SANTAI -> stringResource(R.string.style_santai)
                            MessageStyle.TEGAS -> stringResource(R.string.style_tegas)
                            MessageStyle.LUCU -> stringResource(R.string.style_lucu)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            HorizontalDivider()

            OutlinedButton(
                onClick = onTestNotification,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.test_notification))
            }
        }
    }
}

@Composable
fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { _ -> }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
