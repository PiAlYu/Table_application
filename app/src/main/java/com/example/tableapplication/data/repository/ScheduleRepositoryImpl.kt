package com.example.tableapplication.data.repository

import com.example.tableapplication.data.local.AppDatabase
import com.example.tableapplication.data.local.ScheduleDao
import com.example.tableapplication.data.mapper.toDomain
import com.example.tableapplication.data.mapper.toEntity
import com.example.tableapplication.data.remote.ScheduleApi
import com.example.tableapplication.data.remote.dto.ScheduleCreateRequest
import com.example.tableapplication.data.remote.dto.ScheduleUpdateRequest
import com.example.tableapplication.domain.model.ScheduleDraft
import com.example.tableapplication.domain.model.ScheduleEntry
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
    private val api: ScheduleApi,
    private val dao: ScheduleDao,
    private val database: AppDatabase
) : ScheduleRepository {

    override fun observeSchedules(group: String): Flow<List<ScheduleEntry>> {
        return dao.observeByGroup(group).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshSchedules(group: String): Result<Unit> = runCatching {
        val remote = api.getSchedules(group)
        database.withTransaction {
            dao.deleteByGroup(group)
            dao.upsertAll(remote.map { it.toEntity() })
        }
    }

    override suspend fun fetchGroups(): Result<List<String>> = runCatching {
        api.getGroups()
    }

    override suspend fun createSchedule(draft: ScheduleDraft): Result<ScheduleEntry> = runCatching {
        val created = api.createSchedule(
            ScheduleCreateRequest(
                groupName = draft.groupName,
                dayOfWeek = draft.dayOfWeek,
                startTime = draft.startTime,
                subject = draft.subject,
                importance = draft.importance,
                notify = if (draft.notify) 1 else 0
            )
        )
        dao.upsert(created.toEntity())
        created.toEntity().toDomain()
    }

    override suspend fun updateSchedule(entry: ScheduleEntry): Result<ScheduleEntry> = runCatching {
        val updated = api.updateSchedule(
            id = entry.id,
            request = ScheduleUpdateRequest(
                groupName = entry.groupName,
                dayOfWeek = entry.dayOfWeek,
                startTime = entry.startTime,
                subject = entry.subject,
                importance = entry.importance,
                notify = if (entry.notify) 1 else 0
            )
        )
        dao.upsert(updated.toEntity())
        updated.toEntity().toDomain()
    }

    override suspend fun deleteSchedule(id: Int): Result<Unit> = runCatching {
        api.deleteSchedule(id)
        dao.deleteByRemoteId(id)
    }

    override suspend fun applyNotifyByImportance(
        group: String,
        minImportance: Float,
        maxImportance: Float
    ): Result<Unit> = runCatching {
        val entries = dao.getByGroup(group)
        entries.forEach { entity ->
            val shouldNotify = entity.importance in minImportance..maxImportance
            if (entity.notify != shouldNotify) {
                val updated = api.updateSchedule(
                    id = entity.remoteId,
                    request = ScheduleUpdateRequest(
                        groupName = entity.groupName,
                        dayOfWeek = entity.dayOfWeek,
                        startTime = entity.startTime,
                        subject = entity.subject,
                        importance = entity.importance,
                        notify = if (shouldNotify) 1 else 0
                    )
                )
                dao.upsert(updated.toEntity())
            }
        }
    }

    override suspend fun getLocalNotified(group: String): List<ScheduleEntry> {
        return dao.getNotifiedByGroup(group).map { it.toDomain() }
    }
}
