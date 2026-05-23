package com.example.tableapplication.data.repository

import com.example.tableapplication.domain.model.ScheduleDraft
import com.example.tableapplication.domain.model.ScheduleEntry
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun observeSchedules(group: String): Flow<List<ScheduleEntry>>
    suspend fun refreshSchedules(group: String): Result<Unit>
    suspend fun fetchGroups(): Result<List<String>>
    suspend fun createSchedule(draft: ScheduleDraft): Result<ScheduleEntry>
    suspend fun updateSchedule(entry: ScheduleEntry): Result<ScheduleEntry>
    suspend fun deleteSchedule(id: Int): Result<Unit>
    suspend fun applyNotifyByImportance(
        group: String,
        minImportance: Float,
        maxImportance: Float
    ): Result<Unit>
    suspend fun getLocalNotified(group: String): List<ScheduleEntry>
}
