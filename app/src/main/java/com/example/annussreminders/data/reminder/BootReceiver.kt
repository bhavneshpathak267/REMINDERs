package com.example.annussreminders.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.annussreminders.data.local.AppDatabase
import com.example.annussreminders.domain.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val scope = CoroutineScope(Dispatchers.IO)
            scope.launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val noteEntities = db.noteDao().getAllNotes().first()
                    val scheduler = ReminderScheduler(context)
                    val now = System.currentTimeMillis()

                    for (entity in noteEntities) {
                        if (entity.reminderEnabled && !entity.isCompletedReminder && entity.reminderTimeMillis != null && entity.reminderTimeMillis > now) {
                            val note = Note(
                                id = entity.id,
                                title = entity.title,
                                body = entity.body,
                                reminderEnabled = entity.reminderEnabled,
                                reminderTimeMillis = entity.reminderTimeMillis,
                                isCompletedReminder = entity.isCompletedReminder,
                                updatedAt = entity.updatedAt
                            )
                            scheduler.schedule(note)
                        }
                    }
                } catch (e: Exception) {
                    // Graceful catch on boot rescheduling
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
