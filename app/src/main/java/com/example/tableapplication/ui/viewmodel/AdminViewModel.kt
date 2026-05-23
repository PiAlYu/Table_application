package com.example.tableapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tableapplication.data.preferences.SettingsStore
import com.example.tableapplication.data.repository.ScheduleRepository
import com.example.tableapplication.domain.model.ScheduleDraft
import com.example.tableapplication.domain.model.ScheduleEntry
import com.example.tableapplication.ui.util.currentDayIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: ScheduleRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        viewModelScope.launch {
            val selectedGroup = settingsStore.settingsFlow.first().selectedGroup
            if (selectedGroup.isNotBlank()) {
                onGroupChange(selectedGroup)
            }
        }
    }

    fun onGroupChange(group: String) {
        _uiState.update { it.copy(groupName = group) }
        observeJob?.cancel()
        if (group.isBlank()) {
            _uiState.update { it.copy(entries = emptyList()) }
            return
        }
        observeJob = viewModelScope.launch {
            repository.observeSchedules(group).collect { entries ->
                _uiState.update {
                    it.copy(
                        entries = entries.sortedWith(
                            compareBy<ScheduleEntry> { item -> item.dayOfWeek }.thenBy { item -> item.startTime }
                        )
                    )
                }
            }
        }
        refresh()
    }

    fun onDayChange(dayOfWeek: Int) {
        _uiState.update { it.copy(dayOfWeek = dayOfWeek.coerceIn(0, 6)) }
    }

    fun onStartTimeChange(startTime: String) {
        _uiState.update { it.copy(startTime = startTime) }
    }

    fun onSubjectChange(subject: String) {
        _uiState.update { it.copy(subject = subject) }
    }

    fun onImportanceChange(importance: Float) {
        _uiState.update { it.copy(importance = importance.coerceIn(0f, 1f)) }
    }

    fun onNotifyChange(notify: Boolean) {
        _uiState.update { it.copy(notify = notify) }
    }

    fun addSchedule() {
        val state = _uiState.value
        if (state.groupName.isBlank()) {
            _uiState.update { it.copy(errorMessage = ERROR_GROUP_REQUIRED) }
            return
        }
        if (!state.startTime.matches(Regex("^([01]\\d|2[0-3]):([0-5]\\d)$"))) {
            _uiState.update { it.copy(errorMessage = ERROR_TIME_FORMAT) }
            return
        }
        if (state.subject.isBlank()) {
            _uiState.update { it.copy(errorMessage = ERROR_SUBJECT_REQUIRED) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createSchedule(
                ScheduleDraft(
                    groupName = state.groupName.trim(),
                    dayOfWeek = state.dayOfWeek,
                    startTime = state.startTime.trim(),
                    subject = state.subject.trim(),
                    importance = state.importance,
                    notify = state.notify
                )
            )

            _uiState.update {
                it.copy(
                    startTime = "",
                    subject = "",
                    importance = 0.5f,
                    notify = false,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun deleteSchedule(id: Int) {
        viewModelScope.launch {
            val result = repository.deleteSchedule(id)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun updateSchedule(entry: ScheduleEntry) {
        viewModelScope.launch {
            val result = repository.updateSchedule(entry)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun refresh() {
        val group = _uiState.value.groupName
        if (group.isBlank()) return

        viewModelScope.launch {
            val result = repository.refreshSchedules(group)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        const val ERROR_GROUP_REQUIRED = "group_required"
        const val ERROR_TIME_FORMAT = "time_format_error"
        const val ERROR_SUBJECT_REQUIRED = "subject_required"
    }
}

data class AdminUiState(
    val groupName: String = "",
    val dayOfWeek: Int = currentDayIndex(),
    val startTime: String = "",
    val subject: String = "",
    val importance: Float = 0.5f,
    val notify: Boolean = false,
    val entries: List<ScheduleEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
