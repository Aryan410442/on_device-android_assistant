package com.example.llama

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import java.util.Calendar

class ReminderScheduler(
    private val context: Context
) {

    private fun getPendingIntent(
        title: String
    ): PendingIntent {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        intent.putExtra(
            "title",
            title
        )

        return PendingIntent.getBroadcast(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleReminder(
        hour: Int,
        minute: Int,
        title: String
    ) {

        val calendar = Calendar.getInstance()

        calendar.set(
            Calendar.HOUR_OF_DAY,
            hour
        )

        calendar.set(
            Calendar.MINUTE,
            minute
        )

        calendar.set(
            Calendar.SECOND,
            0
        )

        if (calendar.timeInMillis < System.currentTimeMillis()) {

            calendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )
        }

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        Log.d(
            "REMINDER_DEBUG",
            "Reminder = ${calendar.time}"
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            getPendingIntent(title)
        )
    }

    fun scheduleAfterMinutes(
        minutes: Int,
        title: String
    ) {

        val calendar = Calendar.getInstance()

        calendar.add(
            Calendar.MINUTE,
            minutes
        )

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            getPendingIntent(title)
        )
    }
}