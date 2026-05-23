package com.example.tableapplication.data.mapper

import com.example.tableapplication.data.local.ScheduleEntity
import com.example.tableapplication.data.remote.dto.ScheduleDto
import com.example.tableapplication.domain.model.ScheduleDraft
import com.example.tableapplication.domain.model.ScheduleEntry

fun ScheduleDto.toEntity(): ScheduleEntity = ScheduleEntity(
    remoteId = id,
    groupName = groupName,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    subject = subject,
    importance = importance,
    notify = notify == 1
)

fun ScheduleEntity.toDomain(): ScheduleEntry = ScheduleEntry(
    id = remoteId,
    groupName = groupName,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    subject = subject,
    importance = importance,
    notify = notify
)

fun ScheduleEntry.toEntity(localId: Long = 0): ScheduleEntity = ScheduleEntity(
    localId = localId,
    remoteId = id,
    groupName = groupName,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    subject = subject,
    importance = importance,
    notify = notify
)

fun ScheduleDraft.toEntry(id: Int): ScheduleEntry = ScheduleEntry(
    id = id,
    groupName = groupName,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    subject = subject,
    importance = importance,
    notify = notify
)
