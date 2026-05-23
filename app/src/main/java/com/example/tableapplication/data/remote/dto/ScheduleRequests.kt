package com.example.tableapplication.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ScheduleCreateRequest(
    @SerializedName("group_name")
    val groupName: String,
    @SerializedName("day_of_week")
    val dayOfWeek: Int,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("subject")
    val subject: String,
    @SerializedName("importance")
    val importance: Float = 0.5f,
    @SerializedName("notify")
    val notify: Int = 0
)

data class ScheduleUpdateRequest(
    @SerializedName("group_name")
    val groupName: String,
    @SerializedName("day_of_week")
    val dayOfWeek: Int,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("subject")
    val subject: String,
    @SerializedName("importance")
    val importance: Float,
    @SerializedName("notify")
    val notify: Int
)
