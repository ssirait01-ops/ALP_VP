package com.bruce.alp.ui.schedule

import androidx.lifecycle.ViewModel
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.StateFlow

class ScheduleListViewModel : ViewModel() {

    val schedules: StateFlow<List<WorkoutSchedule>> = ScheduleRepository.schedules

    fun onActiveChange(id: String, active: Boolean) {
        ScheduleRepository.setActive(id, active)
    }
}
