package com.example.tableapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tableapplication.data.preferences.SettingsStore
import com.example.tableapplication.data.repository.ScheduleRepository
import com.example.tableapplication.domain.model.ScheduleEntry
import com.example.tableapplication.notifications.AlarmScheduler
import com.example.tableapplication.ui.util.currentDayIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: ScheduleRepository,
    private val settingsStore: SettingsStore,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        viewModelScope.launch {
            settingsStore.settingsFlow
                .map { it.selectedGroup }
                .distinctUntilChanged()
                .collect { group ->
                    _uiState.update {
                        it.copy(
                            selectedGroup = group,
                            entries = if (group.isBlank()) emptyList() else it.entries
                        )
                    }
                    observeJob?.cancel()
                    if (group.isBlank()) return@collect

                    observeJob = launch {
                        repository.observeSchedules(group).collect { entries ->
                            _uiState.update { state ->
                                state.copy(
                                    entries = entries.sortedWith(
                                        compareBy<ScheduleEntry> { it.dayOfWeek }.thenBy { it.startTime }
                                    )
                                )
                            }
                            alarmScheduler.reschedule(entries.filter { it.notify })
                        }
                    }
                    refresh()
                }
        }
    }

    fun refresh() {
        val group = _uiState.value.selectedGroup
        if (group.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.refreshSchedules(group)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun setSelectedDay(day: Int) {
        _uiState.update { it.copy(selectedDay = day.coerceIn(0, 6)) }
    }

    fun setImportanceFilter(value: Float) {
        _uiState.update { it.copy(filterThreshold = value.coerceIn(0f, 1f)) }
    }

    fun updateImportance(entry: ScheduleEntry, importance: Float) {
        viewModelScope.launch {
            val result = repository.updateSchedule(entry.copy(importance = importance.coerceIn(0f, 1f)))
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun updateNotify(entry: ScheduleEntry, notify: Boolean) {
        viewModelScope.launch {
            val result = repository.updateSchedule(entry.copy(notify = notify))
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun applyNotifyByRange(min: Float, max: Float) {
        val group = _uiState.value.selectedGroup
        if (group.isBlank()) return

        viewModelScope.launch {
            val result = repository.applyNotifyByImportance(
                group = group,
                minImportance = min.coerceIn(0f, 1f),
                maxImportance = max.coerceIn(0f, 1f)
            )
            if (result.isSuccess) {
                refresh()
            } else {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

data class ScheduleUiState(
    val selectedGroup: String = "",
    val entries: List<ScheduleEntry> = emptyList(),
    val selectedDay: Int = currentDayIndex(),
    val filterThreshold: Float = 0f,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
