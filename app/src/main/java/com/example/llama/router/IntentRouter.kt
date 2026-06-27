package com.example.llama.router

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.llama.AlarmScheduler
import com.example.llama.util.TimeParser

import java.util.Calendar
import android.os.Handler
import android.os.Looper
import com.example.llama.model.ParsedIntent
import com.example.llama.ReminderScheduler

class IntentRouter(
    private val context: Context
) {
    private fun showToast(message: String) {

        Handler(Looper.getMainLooper()).post {

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

        }
    }
    private val alarmScheduler =
        AlarmScheduler(context)

    private val reminderScheduler =
        ReminderScheduler(context)


    fun route(parsed: ParsedIntent){

        val intent = parsed.intent

        when (intent) {

            "set_alarm" ->
                handleAlarm(parsed)
            "set_remainder" ->
                handleReminder(parsed)

            else -> {

                Log.d(
                    "ROUTER",
                    "Unknown intent: $intent"
                )

            }
        }
    }

    private fun handleAlarm(
        parsed: ParsedIntent
    ) {

        val time = parsed.entities.time

        val date = parsed.entities.date

        val relativeTime = parsed.entities.relativeTime

        val repeat = parsed.entities.repeat

        // Relative alarm
        if (relativeTime.isNotBlank()) {

            val minutes =
                relativeTime
                    .replace("_minutes", "")
                    .replace("_minute", "")
                    .toInt()

            alarmScheduler.scheduleAfterMinutes(
                minutes
            )

            showToast("Alarm after $minutes minutes")

            return
        }

        val parsed =
            TimeParser.parse(time)

        val hour =
            parsed.hour

        val minute =
            parsed.minute

        if (date.equals("tomorrow", true)) {

            alarmScheduler.scheduleTomorrow(
                hour,
                minute
            )

            showToast("Tomorrow Alarm Set")

            return
        }

        if (repeat.equals("weekly", true)) {

            val dayOfWeek =
                when (date.lowercase()) {

                    "sunday" -> Calendar.SUNDAY
                    "monday" -> Calendar.MONDAY
                    "tuesday" -> Calendar.TUESDAY
                    "wednesday" -> Calendar.WEDNESDAY
                    "thursday" -> Calendar.THURSDAY
                    "friday" -> Calendar.FRIDAY
                    "saturday" -> Calendar.SATURDAY

                    else -> Calendar.MONDAY
                }

            alarmScheduler.scheduleWeekly(
                dayOfWeek,
                hour,
                minute
            )

            showToast("Weekly Alarm Set")

            return
        }

        alarmScheduler.scheduleAlarm(
            hour,
            minute
        )

        showToast("Alarm Set: $hour:$minute")
    }


    private fun handleReminder(
        parsed: ParsedIntent
    ) {

        val title =
            parsed.entities.title

        val relativeTime =
            parsed.entities.relativeTime

        val time =
            parsed.entities.time

        if (relativeTime.isNotBlank()) {

            val minutes =
                relativeTime
                    .replace("_minutes", "")
                    .replace("_minute", "")
                    .toInt()

            reminderScheduler.scheduleAfterMinutes(

                minutes,

                title

            )

            showToast(
                "Reminder set in $minutes minutes"
            )

            return
        }

        val parsedTime =
            TimeParser.parse(time)

        reminderScheduler.scheduleReminder(

            parsedTime.hour,

            parsedTime.minute,

            title

        )

        showToast(
            "Reminder Set"
        )
    }
}
