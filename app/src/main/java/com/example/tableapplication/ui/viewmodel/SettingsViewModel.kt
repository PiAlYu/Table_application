package com.example.tableapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tableapplication.data.preferences.SettingsStore
import com.example.tableapplication.data.repository.ScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
    private val repository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = settingsStore.settingsFlow.first()
            _uiState.update {
                it.copy(
                    serverUrl = settings.serverUrl,
                    readKey = settings.readKey,
                    writeKey = settings.writeKey,
                    selectedGroup = settings.selectedGroup
                )
            }
            loadGroups()
        }
    }

    fun onServerUrlChange(serverUrl: String) {
        _uiState.update { it.copy(serverUrl = serverUrl) }
    }

    fun onReadKeyChange(readKey: String) {
        _uiState.update { it.copy(readKey = readKey) }
    }

    fun onWriteKeyChange(writeKey: String) {
        _uiState.update { it.copy(writeKey = writeKey) }
    }

    fun onGroupSelect(group: String) {
        _uiState.update { it.copy(selectedGroup = group) }
    }

    fun saveSettings() {
        viewModelScope.launch {
            val current = _uiState.value
            settingsStore.saveAll(
                serverUrl = current.serverUrl.trim(),
                readKey = current.readKey.trim(),
                writeKey = current.writeKey.trim(),
                selectedGroup = current.selectedGroup.trim()
            )
            _uiState.update { it.copy(message = MESSAGE_SETTINGS_SAVED, errorMessage = null) }
        }
    }

    fun loadGroups() {
        viewModelScope.launch {
            val current = _uiState.value
            settingsStore.saveAll(
                serverUrl = current.serverUrl.trim(),
                readKey = current.readKey.trim(),
                writeKey = current.writeKey.trim(),
                selectedGroup = current.selectedGroup.trim()
            )

            _uiState.update { it.copy(isLoading = true, errorMessage = null, message = null) }
            val result = repository.fetchGroups()
            if (result.isSuccess) {
                val groups = result.getOrNull().orEmpty()
                val selected = when {
                    current.selectedGroup in groups -> current.selectedGroup
                    groups.isNotEmpty() -> groups.first()
                    else -> current.selectedGroup
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groups = groups,
                        selectedGroup = selected,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }

    companion object {
        const val MESSAGE_SETTINGS_SAVED = "settings_saved"
    }
}

data class SettingsUiState(
    val serverUrl: String = "",
    val readKey: String = "",
    val writeKey: String = "",
    val selectedGroup: String = "",
    val groups: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)
