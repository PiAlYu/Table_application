package com.example.tableapplication.data.remote

import com.example.tableapplication.data.remote.dto.ScheduleCreateRequest
import com.example.tableapplication.data.remote.dto.ScheduleDto
import com.example.tableapplication.data.remote.dto.ScheduleUpdateRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ScheduleApi {

    @GET("schedules")
    suspend fun getSchedules(@Query("group") group: String): List<ScheduleDto>

    @GET("groups")
    suspend fun getGroups(): List<String>

    @POST("schedules")
    suspend fun createSchedule(@Body request: ScheduleCreateRequest): ScheduleDto

    @PUT("schedules/{id}")
    suspend fun updateSchedule(
        @Path("id") id: Int,
        @Body request: ScheduleUpdateRequest
    ): ScheduleDto

    @DELETE("schedules/{id}")
    suspend fun deleteSchedule(@Path("id") id: Int)
}
