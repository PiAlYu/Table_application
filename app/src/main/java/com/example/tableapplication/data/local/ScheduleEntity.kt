package com.example.tableapplication.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "schedule_entries",
    indices = [Index(value = ["remote_id"], unique = true)]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "local_id")
    val localId: Long = 0,
    @ColumnInfo(name = "remote_id")
    val remoteId: Int,
    @ColumnInfo(name = "group_name")
    val groupName: String,
    @ColumnInfo(name = "day_of_week")
    val dayOfWeek: Int,
    @ColumnInfo(name = "start_time")
    val startTime: String,
    @ColumnInfo(name = "subject")
    val subject: String,
    @ColumnInfo(name = "importance")
    val importance: Float = 0.5f,
    @ColumnInfo(name = "notify")
    val notify: Boolean = false
)
