package com.sreeram.tryout.reminder.presentation.receiver

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.sreeram.tryout.reminder.CHANNEL_ID
import com.sreeram.tryout.reminder.R
import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.domain.use_case.UpdateReminderUseCase
import com.sreeram.tryout.reminder.presentation.AlarmUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var updateReminderUseCase: UpdateReminderUseCase

    private lateinit var mediaPlayer: MediaPlayer

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        // This method is called when the BroadcastReceiver is receiving an Intent broadcast.
        val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        mediaPlayer = MediaPlayer.create(context, alarmUri)
        val reminder = intent.getStringExtra(AlarmUtils.REMINDER_ALARM)
        reminder?.let {reminderJson ->
            val reminderData = Gson().fromJson(reminderJson, Reminder::class.java)

            val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = AlarmUtils.DONE
                putExtra(AlarmUtils.REMINDER_ALARM, reminderJson)
            }

            val donePendingIntent = PendingIntent.getBroadcast(
                context,
                reminderData.timeInMillis.toInt(),
                doneIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val cancelIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = AlarmUtils.CANCEL
                putExtra(AlarmUtils.REMINDER_ALARM, reminderJson)
            }

            val cancelPendingIntent = PendingIntent.getBroadcast(
                context,
                reminderData.timeInMillis.toInt(),
                cancelIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            when(intent.action){
                AlarmUtils.DONE, AlarmUtils.CANCEL ->{
                    runBlocking {
                        updateReminderUseCase(
                            reminderData.copy(isTaken = true)
                        )
                        AlarmUtils.cancelAlarm(context, reminderData)
                    }
                }
                else ->{
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                                .setSmallIcon(R.drawable.ic_launcher_foreground)
                                .setContentTitle("Reminder")
                                .setContentText(reminderData.name)
                                .addAction(R.drawable.outline_check_24, "Done", donePendingIntent)
                                .addAction(R.drawable.outline_cancel_24, "Cancel", cancelPendingIntent)
                                .build()

                            NotificationManagerCompat.from(context).notify(1, notification)
                        }
                    }else{
                        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                            .setSmallIcon(R.drawable.ic_launcher_foreground)
                            .setContentTitle("Reminder")
                            .setContentText(reminderData.name)
                            .addAction(R.drawable.outline_check_24, "Done", donePendingIntent)
                            .addAction(R.drawable.outline_cancel_24, "Cancel", cancelPendingIntent)
                            .build()

                        NotificationManagerCompat.from(context).notify(1, notification)
                    }

                    mediaPlayer.setOnCompletionListener {
                        mediaPlayer.release()
                    }
                    mediaPlayer.start()
                }
            }
        }
    }
}