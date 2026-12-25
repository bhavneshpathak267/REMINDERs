package com.example.annussreminders.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.annussreminders.data.local.AppDatabase
import com.example.annussreminders.domain.model.toDomainModel
import com.example.annussreminders.domain.model.toEntity
import com.example.annussreminders.ui.theme.AnnussRemindersTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show when locked & turn screen on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Reminder Alarm"
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""

        setContent {
            AnnussRemindersTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AlarmScreen(
                        title = title,
                        body = body,
                        onDismiss = {
                            stopService(Intent(this, AlarmSoundService::class.java).apply {
                                action = AlarmSoundService.ACTION_STOP
                            })
                            dismissReminder(noteId)
                            finish()
                        },
                        onSnooze = {
                            stopService(Intent(this, AlarmSoundService::class.java).apply {
                                action = AlarmSoundService.ACTION_STOP
                            })
                            snoozeReminder(noteId)
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun dismissReminder(noteId: String) {
        if (noteId.isEmpty()) return
        val scheduler = ReminderScheduler(applicationContext)
        scheduler.cancel(noteId)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val entity = db.noteDao().getNoteById(noteId)
                if (entity != null) {
                    val note = entity.toDomainModel().copy(
                        reminderEnabled = false,
                        isCompletedReminder = true,
                        updatedAt = System.currentTimeMillis()
                    )
                    db.noteDao().upsertNote(note.toEntity())
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun snoozeReminder(noteId: String) {
        if (noteId.isEmpty()) return
        val scheduler = ReminderScheduler(applicationContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val entity = db.noteDao().getNoteById(noteId)
                if (entity != null) {
                    val note = entity.toDomainModel()
                    val snoozeTime = System.currentTimeMillis() + (10 * 60 * 1000L) // +10 minutes
                    val updated = note.copy(
                        reminderEnabled = true,
                        reminderTimeMillis = snoozeTime,
                        isCompletedReminder = false,
                        updatedAt = System.currentTimeMillis()
                    )
                    db.noteDao().upsertNote(updated.toEntity())
                    scheduler.schedule(updated)
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_alarm_note_id"
        const val EXTRA_TITLE = "extra_alarm_title"
        const val EXTRA_BODY = "extra_alarm_body"
    }
}

@Composable
fun AlarmScreen(
    title: String,
    body: String,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF831843), // Rich Rose
            Color(0xFF3B0764), // Deep Purple
            Color(0xFF1E1B4B)  // Midnight Blue
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⏰ Reminder Alert",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFFFDE047),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        if (body.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onSnooze,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4338CA)
                )
            ) {
                Text("Snooze 10m", style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE11D48)
                )
            ) {
                Text("Dismiss", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
