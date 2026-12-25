package com.example.annussreminders

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.example.annussreminders.data.local.AppDatabase
import com.example.annussreminders.data.reminder.ReminderReceiver
import com.example.annussreminders.data.reminder.ReminderScheduler
import com.example.annussreminders.data.repository.AuthRepositoryImpl
import com.example.annussreminders.data.repository.NotesRepositoryImpl
import com.example.annussreminders.data.repository.TodoRepositoryImpl
import com.example.annussreminders.ui.navigation.AppNavGraph
import com.example.annussreminders.ui.theme.AnnussRemindersTheme

class MainActivity : ComponentActivity() {
    private val _pendingNoteId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        _pendingNoteId.value = intent?.getStringExtra(ReminderReceiver.EXTRA_NOTE_ID)

        val database = AppDatabase.getDatabase(applicationContext)
        val notesRepository = NotesRepositoryImpl(database.noteDao())
        val todoRepository = TodoRepositoryImpl(database.todoDao())
        val reminderScheduler = ReminderScheduler(applicationContext)
        val authRepository = AuthRepositoryImpl()

        setContent {
            AnnussRemindersTheme {
                val pendingNoteId by _pendingNoteId
                AppNavGraph(
                    authRepository = authRepository,
                    notesRepository = notesRepository,
                    todoRepository = todoRepository,
                    reminderScheduler = reminderScheduler,
                    initialNoteId = pendingNoteId,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val noteId = intent.getStringExtra(ReminderReceiver.EXTRA_NOTE_ID)
        if (!noteId.isNullOrEmpty()) {
            _pendingNoteId.value = noteId
        }
    }
}
