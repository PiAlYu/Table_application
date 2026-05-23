package com.example.tableapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Query(
        """
        SELECT * FROM schedule_entries
        WHERE group_name = :group
        ORDER BY day_of_week, start_time
        """
    )
    fun observeByGroup(group: String): Flow<List<ScheduleEntity>>

    @Query(
        """
        SELECT * FROM schedule_entries
        WHERE group_name = :group
        ORDER BY day_of_week, start_time
        """
    )
    suspend fun getByGroup(group: String): List<ScheduleEntity>

    @Query("DELETE FROM schedule_entries WHERE group_name = :group")
    suspend fun deleteByGroup(group: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<ScheduleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ScheduleEntity)

    @Query("DELETE FROM schedule_entries WHERE remote_id = :remoteId")
    suspend fun deleteByRemoteId(remoteId: Int)

    @Query("SELECT * FROM schedule_entries WHERE group_name = :group AND notify = 1")
    suspend fun getNotifiedByGroup(group: String): List<ScheduleEntity>
}
