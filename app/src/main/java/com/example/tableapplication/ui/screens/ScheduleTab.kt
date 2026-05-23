package com.example.tableapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tableapplication.R
import com.example.tableapplication.domain.model.ScheduleEntry
import com.example.tableapplication.ui.components.ImportanceGradientBar
import com.example.tableapplication.ui.util.importanceToColor
import com.example.tableapplication.ui.util.resolveUiMessage
import com.example.tableapplication.ui.viewmodel.ScheduleUiState

@Composable
fun ScheduleTab(
    contentPadding: PaddingValues,
    state: ScheduleUiState,
    onRefresh: () -> Unit,
    onDaySelected: (Int) -> Unit,
    onImportanceFilter: (Float) -> Unit,
    onClearError: () -> Unit
) {
    val days = stringArrayResource(id = R.array.days_short)
    var showFilterDialog by remember { mutableStateOf(false) }
    var filterDraft by remember(state.filterThreshold) { mutableFloatStateOf(state.filterThreshold) }

    val filtered = state.entries
        .filter { it.dayOfWeek == state.selectedDay }
        .filter { it.importance >= state.filterThreshold }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(12.dp)
    ) {
        if (state.selectedGroup.isBlank()) {
            Text(text = stringResource(id = R.string.no_group_selected))
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(0.62f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(days.indices.toList()) { day ->
                    FilterChip(
                        selected = state.selectedDay == day,
                        onClick = { onDaySelected(day) },
                        label = { Text(days[day]) }
                    )
                }
            }
            OutlinedButton(onClick = { showFilterDialog = true }) {
                Text(stringResource(id = R.string.filter))
            }
            Button(onClick = onRefresh) {
                Text(stringResource(id = R.string.refresh))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.selected_day, days[state.selectedDay]),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(id = R.string.importance_threshold) + ": " + "%.2f".format(state.filterThreshold),
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            state.isLoading -> {
                CircularProgressIndicator()
            }

            filtered.isEmpty() -> {
                Text(text = stringResource(id = R.string.no_entries))
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        ScheduleCard(entry = entry)
                    }
                }
            }
        }

        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.error_prefix, resolveUiMessage(error)),
                color = MaterialTheme.colorScheme.error
            )
            TextButton(onClick = onClearError) {
                Text(text = stringResource(id = R.string.cancel))
            }
        }
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text(text = stringResource(id = R.string.importance_threshold)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImportanceGradientBar(
                        value = filterDraft,
                        onValueChange = { filterDraft = it }
                    )
                    Text(text = "%.2f".format(filterDraft))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onImportanceFilter(filterDraft)
                        showFilterDialog = false
                    }
                ) {
                    Text(text = stringResource(id = R.string.apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFilterDialog = false }) {
                    Text(text = stringResource(id = R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ScheduleCard(entry: ScheduleEntry) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = importanceToColor(entry.importance).copy(alpha = 0.2f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth(0.82f)) {
                Text(text = entry.startTime, style = MaterialTheme.typography.titleMedium)
                Text(text = entry.subject, style = MaterialTheme.typography.bodyMedium)
            }
            if (entry.notify) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = stringResource(id = R.string.bell_content_description)
                )
            }
        }
    }
}
