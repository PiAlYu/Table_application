package com.example.tableapplication.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.tableapplication.domain.model.ScheduleEntry
import java.util.Calendar

class AlarmScheduler(
    private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val prefs = context.getSharedPreferences("schedule_alarms", Context.MODE_PRIVATE)

    fun reschedule(entries: List<ScheduleEntry>) {
        cancelAll()
        entries.filter { it.notify }.forEach { schedule(it) }
    }

    fun cancelAll() {
        val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
        ids.forEach { rawId ->
            val id = rawId.toIntOrNull() ?: return@forEach
            val pendingIntent = createPendingIntent(id, "", "", PendingIntent.FLAG_NO_CREATE)
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
        prefs.edit().putStringSet(KEY_IDS, emptySet()).apply()
    }

    private fun schedule(entry: ScheduleEntry) {
        val triggerAt = computeNextTrigger(entry.dayOfWeek, entry.startTime) ?: return
        val pendingIntent = createPendingIntent(
            requestCode = entry.id,
            subject = entry.subject,
            startTime = entry.startTime,
            flags = PendingIntent.FLAG_UPDATE_CURRENT
        ) ?: return

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY * 7,
            pendingIntent
        )

        val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().toMutableSet()
        ids.add(entry.id.toString())
        prefs.edit().putStringSet(KEY_IDS, ids).apply()
    }

    private fun computeNextTrigger(dayOfWeek: Int, startTime: String): Long? {
        val parts = startTime.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null

        val targetDay = toCalendarDay(dayOfWeek)
        val now = Calendar.getInstance()
        val lessonTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        while (lessonTime.get(Calendar.DAY_OF_WEEK) != targetDay || lessonTime.before(now)) {
            lessonTime.add(Calendar.DAY_OF_YEAR, 1)
        }

        lessonTime.add(Calendar.MINUTE, -15)
        if (lessonTime.before(now)) {
            lessonTime.add(Calendar.DAY_OF_YEAR, 7)
        }
        return lessonTime.timeInMillis
    }

    private fun toCalendarDay(day: Int): Int = when (day) {
        0 -> Calendar.MONDAY
        1 -> Calendar.TUESDAY
        2 -> Calendar.WEDNESDAY
        3 -> Calendar.THURSDAY
        4 -> Calendar.FRIDAY
        5 -> Calendar.SATURDAY
        6 -> Calendar.SUNDAY
        else -> Calendar.MONDAY
    }

    private fun createPendingIntent(
        requestCode: Int,
        subject: String,
        startTime: String,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SUBJECT, subject)
            putExtra(EXTRA_START_TIME, startTime)
        }

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_SUBJECT = "extra_subject"
        const val EXTRA_START_TIME = "extra_start_time"
        private const val KEY_IDS = "ids"
    }
}
