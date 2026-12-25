package com.example.annussreminders.data.reminder

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.annussreminders.data.local.AppDatabase
import com.example.annussreminders.domain.model.toDomainModel
import com.example.annussreminders.domain.model.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val actionType = intent.action ?: return
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: return

        // Stop alarm sound service when action is triggered
        try {
            val stopIntent = Intent(context, AlarmSoundService::class.java).apply {
                setAction(AlarmSoundService.ACTION_STOP)
            }
            context.stopService(stopIntent)
        } catch (e: Exception) {
            // Ignore
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(noteId.hashCode())

        val pendingResult = goAsync()
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val entity = db.noteDao().getNoteById(noteId)
                if (entity != null) {
                    val note = entity.toDomainModel()
                    val scheduler = ReminderScheduler(context)

                    when (actionType) {
                        ACTION_MARK_DONE -> {
                            val updated = note.copy(
                                reminderEnabled = false,
                                isCompletedReminder = true,
                                updatedAt = System.currentTimeMillis()
                            )
                            db.noteDao().upsertNote(updated.toEntity())
                            scheduler.cancel(noteId)
                        }
                        ACTION_SNOOZE_15M -> {
                            val snoozeTime = System.currentTimeMillis() + (15 * 60 * 1000L)
                            val updated = note.copy(
                                reminderEnabled = true,
                                reminderTimeMillis = snoozeTime,
                                isCompletedReminder = false,
                                updatedAt = System.currentTimeMillis()
                            )
                            db.noteDao().upsertNote(updated.toEntity())
                            scheduler.schedule(updated)
                        }
                    }
                }
            } catch (e: Exception) {
                // Graceful catch on action handling
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.example.annussreminders.ACTION_MARK_DONE"
        const val ACTION_SNOOZE_15M = "com.example.annussreminders.ACTION_SNOOZE_15M"
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}
