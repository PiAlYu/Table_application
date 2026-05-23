package com.example.tableapplication.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tableapplication.R
import com.example.tableapplication.ui.viewmodel.ScheduleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ScheduleViewModel,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Schedule) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == MainTab.Schedule) {
            viewModel.refresh()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(id = R.string.open_settings)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAdmin) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = stringResource(id = R.string.open_admin)
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == MainTab.Schedule,
                    onClick = { selectedTab = MainTab.Schedule },
                    label = { Text(text = stringResource(id = R.string.schedule_tab)) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.Coloring,
                    onClick = { selectedTab = MainTab.Coloring },
                    label = { Text(text = stringResource(id = R.string.coloring_tab)) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null
                        )
                    }
                )
            }
        }
    ) { padding ->
        MainContent(
            selectedTab = selectedTab,
            contentPadding = padding,
            uiState = uiState,
            onRefresh = viewModel::refresh,
            onDaySelected = viewModel::setSelectedDay,
            onImportanceFilter = viewModel::setImportanceFilter,
            onUpdateImportance = viewModel::updateImportance,
            onUpdateNotify = viewModel::updateNotify,
            onApplyNotifyRange = viewModel::applyNotifyByRange,
            onClearError = viewModel::clearError
        )
    }
}

@Composable
private fun MainContent(
    selectedTab: MainTab,
    contentPadding: PaddingValues,
    uiState: com.example.tableapplication.ui.viewmodel.ScheduleUiState,
    onRefresh: () -> Unit,
    onDaySelected: (Int) -> Unit,
    onImportanceFilter: (Float) -> Unit,
    onUpdateImportance: (com.example.tableapplication.domain.model.ScheduleEntry, Float) -> Unit,
    onUpdateNotify: (com.example.tableapplication.domain.model.ScheduleEntry, Boolean) -> Unit,
    onApplyNotifyRange: (Float, Float) -> Unit,
    onClearError: () -> Unit
) {
    when (selectedTab) {
        MainTab.Schedule -> ScheduleTab(
            contentPadding = contentPadding,
            state = uiState,
            onRefresh = onRefresh,
            onDaySelected = onDaySelected,
            onImportanceFilter = onImportanceFilter,
            onClearError = onClearError
        )

        MainTab.Coloring -> ColoringTab(
            contentPadding = contentPadding,
            state = uiState,
            onUpdateImportance = onUpdateImportance,
            onUpdateNotify = onUpdateNotify,
            onApplyNotifyRange = onApplyNotifyRange,
            onSetFilter = onImportanceFilter,
            onClearError = onClearError
        )
    }
}

private enum class MainTab {
    Schedule,
    Coloring
}
