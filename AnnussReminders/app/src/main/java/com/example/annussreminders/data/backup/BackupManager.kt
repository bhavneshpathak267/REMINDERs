package com.example.annussreminders.data.backup

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.annussreminders.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter

class BackupManager(
    private val context: Context
) {
    suspend fun exportBackup(): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            val db = AppDatabase.getDatabase(context)
            val notes = db.noteDao().getAllNotes().first()
            val todos = db.todoDao().getAllTodos().first()

            val backupJson = buildString {
                append("{\n")
                append("  \"app\": \"Annus's Reminders Backup\",\n")
                append("  \"timestamp\": ${System.currentTimeMillis()},\n")
                append("  \"notesCount\": ${notes.size},\n")
                append("  \"todosCount\": ${todos.size},\n")
                append("  \"notes\": [\n")
                notes.forEachIndexed { index, note ->
                    append("    {\n")
                    append("      \"id\": \"${note.id}\",\n")
                    append("      \"title\": \"${note.title.replace("\"", "\\\"")}\",\n")
                    append("      \"body\": \"${note.body.replace("\"", "\\\"").replace("\n", "\\n")}\",\n")
                    append("      \"reminderEnabled\": ${note.reminderEnabled},\n")
                    append("      \"reminderTimeMillis\": ${note.reminderTimeMillis},\n")
                    append("      \"isCompletedReminder\": ${note.isCompletedReminder},\n")
                    append("      \"isPinned\": ${note.isPinned},\n")
                    append("      \"label\": \"${note.label}\",\n")
                    append("      \"repeatRule\": \"${note.repeatRule}\",\n")
                    append("      \"updatedAt\": ${note.updatedAt}\n")
                    append("    }${if (index < notes.size - 1) "," else ""}\n")
                }
                append("  ],\n")
                append("  \"todos\": [\n")
                todos.forEachIndexed { index, todo ->
                    append("    {\n")
                    append("      \"id\": \"${todo.id}\",\n")
                    append("      \"title\": \"${todo.title.replace("\"", "\\\"")}\",\n")
                    append("      \"notes\": \"${todo.notes.replace("\"", "\\\"").replace("\n", "\\n")}\",\n")
                    append("      \"priority\": \"${todo.priority}\",\n")
                    append("      \"dueDateMillis\": ${todo.dueDateMillis},\n")
                    append("      \"category\": \"${todo.category}\",\n")
                    append("      \"isDone\": ${todo.isDone},\n")
                    append("      \"createdAt\": ${todo.createdAt}\n")
                    append("    }${if (index < todos.size - 1) "," else ""}\n")
                }
                append("  ]\n")
                append("}")
            }

            val cacheDir = File(context.cacheDir, "backups")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            val file = File(cacheDir, "annuss_reminders_backup_${System.currentTimeMillis()}.json")
            FileWriter(file).use { writer ->
                writer.write(backupJson)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Annus's Reminders Backup")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }
}
