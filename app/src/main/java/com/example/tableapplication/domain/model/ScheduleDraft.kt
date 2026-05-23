package com.example.tableapplication.domain.model

data class ScheduleDraft(
    val groupName: String,
    val dayOfWeek: Int,
    val startTime: String,
    val subject: String,
    val importance: Float = 0.5f,
    val notify: Boolean = false
)
