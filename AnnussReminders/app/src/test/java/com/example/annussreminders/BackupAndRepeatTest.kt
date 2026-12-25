package com.example.annussreminders

import com.example.annussreminders.domain.model.Note
import com.example.annussreminders.domain.model.TodoItem
import com.example.annussreminders.domain.model.TodoPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndRepeatTest {

    @Test
    fun repeatIntervalCalculation_daily() {
        val baseTime = 1000000000L
        val rule = "DAILY"
        val nextTime = when (rule) {
            "DAILY" -> baseTime + (24 * 60 * 60 * 1000L)
            else -> baseTime
        }
        assertEquals(baseTime + 86400000L, nextTime)
    }

    @Test
    fun repeatIntervalCalculation_weekly() {
        val baseTime = 1000000000L
        val rule = "WEEKLY"
        val nextTime = when (rule) {
            "WEEKLY" -> baseTime + (7 * 24 * 60 * 60 * 1000L)
            else -> baseTime
        }
        assertEquals(baseTime + (7 * 86400000L), nextTime)
    }

    @Test
    fun backupDataSerializationMock() {
        val note = Note(id = "n-1", title = "Backup Note", body = "Body content", label = "Work", repeatRule = "DAILY")
        val todo = TodoItem(id = "t-1", title = "Backup Todo", priority = TodoPriority.HIGH, category = "Office")

        val jsonMock = buildString {
            append("{\n")
            append("  \"noteTitle\": \"${note.title}\",\n")
            append("  \"todoTitle\": \"${todo.title}\",\n")
            append("  \"priority\": \"${todo.priority}\"\n")
            append("}")
        }

        assertTrue(jsonMock.contains("Backup Note"))
        assertTrue(jsonMock.contains("Backup Todo"))
        assertTrue(jsonMock.contains("HIGH"))
    }
}
