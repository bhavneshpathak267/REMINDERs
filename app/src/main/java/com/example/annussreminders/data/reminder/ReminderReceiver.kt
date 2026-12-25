package com.example.annussreminders.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.annussreminders.MainActivity
import com.example.annussreminders.R
import com.example.annussreminders.data.local.AppDatabase
import com.example.annussreminders.domain.model.toDomainModel
import com.example.annussreminders.domain.model.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: return
        val title = intent.getStringExtra(EXTRA_NOTE_TITLE) ?: "Note Reminder"
        val body = intent.getStringExtra(EXTRA_NOTE_BODY) ?: ""
        val isTodo = intent.getBooleanExtra("extra_is_todo_reminder", false)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Note Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for active note reminders"
            }
            notificationManager.createNotificationChannel(channel)
        }

        if (isTodo) {
            // Post normal notification for To-Do tasks
            val contentIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                noteId.hashCode(),
                contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(noteId.hashCode(), notification)
            return
        }

        // For Note reminders: Handle Repeating logic & start AlarmSoundService + AlarmActivity
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val entity = db.noteDao().getNoteById(noteId)
                if (entity != null) {
                    val note = entity.toDomainModel()
                    val scheduler = ReminderScheduler(context)

                    when (note.repeatRule) {
                        "DAILY" -> {
                            val nextTime = (note.reminderTimeMillis ?: System.currentTimeMillis()) + (24 * 60 * 60 * 1000L)
                            val updated = note.copy(
                                reminderEnabled = true,
                                reminderTimeMillis = nextTime,
                                isCompletedReminder = false,
                                updatedAt = System.currentTimeMillis()
                            )
                            db.noteDao().upsertNote(updated.toEntity())
                            scheduler.schedule(updated)
                        }
                        "WEEKLY" -> {
                            val nextTime = (note.reminderTimeMillis ?: System.currentTimeMillis()) + (7 * 24 * 60 * 60 * 1000L)
                            val updated = note.copy(
                                reminderEnabled = true,
                                reminderTimeMillis = nextTime,
                                isCompletedReminder = false,
                                updatedAt = System.currentTimeMillis()
                            )
                            db.noteDao().upsertNote(updated.toEntity())
                            scheduler.schedule(updated)
                        }
                        else -> {
                            // Don't auto-mark done on alarm fire; wait for user action in AlarmActivity/Notification
                        }
                    }
                }
            } catch (e: Exception) {
                // Graceful catch
            } finally {
                pendingResult.finish()
            }
        }

        // Start AlarmSoundService
        val serviceIntent = Intent(context, AlarmSoundService::class.java).apply {
            putExtra(AlarmSoundService.EXTRA_TITLE, title)
            putExtra(AlarmSoundService.EXTRA_BODY, body)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        // Launch AlarmActivity as Full-Screen Intent
        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmActivity.EXTRA_NOTE_ID, noteId)
            putExtra(AlarmActivity.EXTRA_TITLE, title)
            putExtra(AlarmActivity.EXTRA_BODY, body)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            noteId.hashCode(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val markDoneIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_MARK_DONE
            putExtra(ReminderActionReceiver.EXTRA_NOTE_ID, noteId)
        }
        val markDonePendingIntent = PendingIntent.getBroadcast(
            context,
            (noteId + "_done").hashCode(),
            markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(0, "Dismiss", markDonePendingIntent)
            .build()

        notificationManager.notify(noteId.hashCode(), notification)
    }

    companion object {
        const val CHANNEL_ID = "note_reminders_channel"
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NOTE_TITLE = "extra_note_title"
        const val EXTRA_NOTE_BODY = "extra_note_body"
    }
}
