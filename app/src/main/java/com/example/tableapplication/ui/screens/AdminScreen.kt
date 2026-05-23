package com.example.tableapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tableapplication.R
import com.example.tableapplication.ui.util.resolveUiMessage
import com.example.tableapplication.domain.model.ScheduleEntry
import com.example.tableapplication.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val days = stringArrayResource(id = R.array.days_full)
    var dayExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.admin_mode)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = state.groupName,
                onValueChange = viewModel::onGroupChange,
                label = { Text(text = stringResource(id = R.string.group)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Box {
                OutlinedTextField(
                    value = days[state.dayOfWeek],
                    onValueChange = {},
                    label = { Text(text = stringResource(id = R.string.day_of_week)) },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { dayExpanded = !dayExpanded }) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = dayExpanded,
                    onDismissRequest = { dayExpanded = false }
                ) {
                    days.forEachIndexed { index, day ->
                        DropdownMenuItem(
                            text = { Text(day) },
                            onClick = {
                                viewModel.onDayChange(index)
                                dayExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.startTime,
                onValueChange = viewModel::onStartTimeChange,
                label = { Text(text = stringResource(id = R.string.start_time)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = state.subject,
                onValueChange = viewModel::onSubjectChange,
                label = { Text(text = stringResource(id = R.string.subject)) },
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = stringResource(id = R.string.importance) + ": " + "%.2f".format(state.importance))
            Slider(
                value = state.importance,
                onValueChange = viewModel::onImportanceChange,
                valueRange = 0f..1f
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(id = R.string.notify))
                Switch(
                    checked = state.notify,
                    onCheckedChange = viewModel::onNotifyChange
                )
            }

            Button(
                onClick = viewModel::addSchedule,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.add_pair))
            }

            Text(
                text = stringResource(id = R.string.admin_entries),
                style = MaterialTheme.typography.titleMedium
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.entries, key = { it.id }) { entry ->
                    AdminEntryCard(
                        entry = entry,
                        onDelete = { viewModel.deleteSchedule(entry.id) },
                        onUpdate = viewModel::updateSchedule
                    )
                }
            }

            state.errorMessage?.let { error ->
                Text(
                    text = stringResource(id = R.string.error_prefix, resolveUiMessage(error)),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AdminEntryCard(
    entry: ScheduleEntry,
    onDelete: () -> Unit,
    onUpdate: (ScheduleEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = entry.startTime, style = MaterialTheme.typography.titleSmall)
                    Text(text = entry.subject, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                }
            }
            Text(text = stringResource(id = R.string.importance) + ": " + "%.2f".format(entry.importance))
            Slider(
                value = entry.importance,
                onValueChange = { onUpdate(entry.copy(importance = it)) },
                valueRange = 0f..1f
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stringResource(id = R.string.notify))
                Switch(
                    checked = entry.notify,
                    onCheckedChange = { checked ->
                        onUpdate(entry.copy(notify = checked))
                    }
                )
            }
        }
    }
}
