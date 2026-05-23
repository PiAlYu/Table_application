package com.example.tableapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
fun ColoringTab(
    contentPadding: PaddingValues,
    state: ScheduleUiState,
    onUpdateImportance: (ScheduleEntry, Float) -> Unit,
    onUpdateNotify: (ScheduleEntry, Boolean) -> Unit,
    onApplyNotifyRange: (Float, Float) -> Unit,
    onSetFilter: (Float) -> Unit,
    onClearError: () -> Unit
) {
    val days = stringArrayResource(id = R.array.days_short)
    var selectedImportance by remember { mutableFloatStateOf(0.5f) }
    var notifyByColorEnabled by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var minRange by remember { mutableFloatStateOf(0.35f) }
    var maxRange by remember { mutableFloatStateOf(0.75f) }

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

        ImportanceGradientBar(
            value = selectedImportance,
            onValueChange = {
                selectedImportance = it
                onSetFilter(it)
            }
        )
        Text(
            text = stringResource(id = R.string.select_color_hint),
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(id = R.string.notify_by_color))
            Switch(
                checked = notifyByColorEnabled,
                onCheckedChange = { notifyByColorEnabled = it }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showRangeDialog = true }) {
                Text(text = stringResource(id = R.string.importance_range))
            }
            Button(
                enabled = notifyByColorEnabled,
                onClick = { onApplyNotifyRange(minRange, maxRange) }
            ) {
                Text(text = stringResource(id = R.string.apply_notifications))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.entries, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .background(importanceToColor(entry.importance))
                            )
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "${days[entry.dayOfWeek]} ${entry.startTime}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = entry.subject,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.importance) + ": " + "%.2f".format(entry.importance),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = entry.importance,
                            onValueChange = { onUpdateImportance(entry, it) },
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
                                onCheckedChange = { onUpdateNotify(entry, it) }
                            )
                        }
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

    if (showRangeDialog) {
        AlertDialog(
            onDismissRequest = { showRangeDialog = false },
            title = { Text(text = stringResource(id = R.string.color_picker_dialog)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = stringResource(id = R.string.from_value, minRange))
                    ImportanceGradientBar(
                        value = minRange,
                        onValueChange = {
                            minRange = it.coerceAtMost(maxRange)
                        }
                    )
                    Text(text = stringResource(id = R.string.to_value, maxRange))
                    ImportanceGradientBar(
                        value = maxRange,
                        onValueChange = {
                            maxRange = it.coerceAtLeast(minRange)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRangeDialog = false }) {
                    Text(text = stringResource(id = R.string.apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangeDialog = false }) {
                    Text(text = stringResource(id = R.string.cancel))
                }
            }
        )
    }
}
