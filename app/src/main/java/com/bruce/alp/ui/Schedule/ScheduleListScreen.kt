package com.bruce.alp.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.components.SecondaryButton

@Composable
fun ScheduleListRoute(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRecommend: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ScheduleListViewModel = viewModel(),
) {
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()

    ScheduleListScreen(
        schedules = schedules,
        onBack = onBack,
        onAdd = onAdd,
        onRecommend = onRecommend,
        onEdit = onEdit,
        onOpenSettings = onOpenSettings,
        onActiveChange = viewModel::onActiveChange,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleListScreen(
    schedules: List<WorkoutSchedule>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRecommend: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onActiveChange: (String, Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.schedule_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.reminder_settings_title),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (schedules.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.schedule_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(schedules, key = { it.id }) { schedule ->
                ScheduleCard(
                    schedule = schedule,
                    onClick = { onEdit(schedule.id) },
                    onActiveChange = { onActiveChange(schedule.id, it) },
                )
            }
            item {
                PrimaryButton(
                    text = stringResource(R.string.schedule_add),
                    onClick = onAdd,
                    leadingIcon = Icons.Filled.Add,
                )
            }
            item {
                SecondaryButton(
                    text = "Rekomendasi program",
                    onClick = onRecommend,
                )
            }
        }
    }
}

@Composable
private fun ScheduleCard(
    schedule: WorkoutSchedule,
    onClick: () -> Unit,
    onActiveChange: (Boolean) -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = schedule.time.toDisplay(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(76.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(schedule.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = schedule.days.sorted().joinToString(" · ") { it.shortLabel },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = schedule.isActive, onCheckedChange = onActiveChange)
        }
    }
}
