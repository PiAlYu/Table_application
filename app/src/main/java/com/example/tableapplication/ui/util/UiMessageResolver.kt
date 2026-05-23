package com.example.tableapplication.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.tableapplication.R

@Composable
fun resolveUiMessage(message: String): String {
    return when (message) {
        "settings_saved" -> stringResource(id = R.string.settings_saved)
        "group_required" -> stringResource(id = R.string.group_required)
        "time_format_error" -> stringResource(id = R.string.time_format_error)
        "subject_required" -> stringResource(id = R.string.subject_required)
        else -> message
    }
}
