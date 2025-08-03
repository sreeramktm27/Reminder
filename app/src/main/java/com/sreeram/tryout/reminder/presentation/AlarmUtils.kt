package com.sreeram.tryout.reminder.presentation

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import com.google.gson.Gson
import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.presentation.receiver.ReminderReceiver

object AlarmUtils {

    const val REMINDER_ALARM = "ReminderAlarm"
    const val DONE = "Done"
    const val CANCEL = "Cancel"


    fun setupAlarm(context: Context, reminder: Reminder) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(REMINDER_ALARM, Gson().toJson(reminder))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.timeInMillis.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                reminder.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun cancelAlarm(context: Context, reminder: Reminder) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(REMINDER_ALARM, Gson().toJson(reminder))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.timeInMillis.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            alarmManager.cancel(
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun setupPeriodicAlarm(context: Context, reminder: Reminder){
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(REMINDER_ALARM, Gson().toJson(reminder))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.timeInMillis.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intervalMillis = 2 * 60 * 1000L
        try {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                reminder.timeInMillis,
                intervalMillis,
                pendingIntent
            )
        }catch (e: SecurityException){
            e.printStackTrace()
        }
    }


}