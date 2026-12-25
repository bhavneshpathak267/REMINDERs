package com.example.annussreminders.ui.notes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.annussreminders.domain.viewmodels.NotesViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: String?,
    viewModel: NotesViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val availableLabels = listOf("General", "Work", "Personal", "Ideas")
    val repeatOptions = listOf("NONE", "DAILY", "WEEKLY")

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            // Permission denied handling
        }
    }

    LaunchedEffect(noteId) {
        viewModel.loadNoteForEditing(noteId)
    }

    LaunchedEffect(editorState.errorMessage) {
        val error = editorState.errorMessage
        if (!error.isNullOrEmpty()) {
            snackbarHostState.showSnackbar(error)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (editorState.id == null) "New Note" else "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onPinToggle(!editorState.isPinned) }) {
                        Icon(
                            imageVector = if (editorState.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (editorState.isPinned) "Unpin" else "Pin",
                            tint = if (editorState.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (editorState.id != null) {
                        IconButton(onClick = {
                            editorState.id?.let { id ->
                                viewModel.deleteNote(id)
                                onNavigateBack()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Note",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.saveNote(onSaved = onNavigateBack) }) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save Note"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Title Input
            OutlinedTextField(
                value = editorState.title,
                onValueChange = viewModel::onTitleChanged,
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Body Input
            OutlinedTextField(
                value = editorState.body,
                onValueChange = viewModel::onBodyChanged,
                label = { Text("Note content...") },
                minLines = 5,
                maxLines = 12,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Label Selector
            Text("Label", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                availableLabels.forEach { lbl ->
                    FilterChip(
                        selected = editorState.label.equals(lbl, ignoreCase = true),
                        onClick = { viewModel.onLabelChanged(lbl) },
                        label = { Text(lbl) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Raised Elevated Card for Reminder Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "Inline Reminder",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Set Reminder",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (editorState.reminderEnabled) "Reminder active" else "Receive alarm & notification",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = editorState.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (!hasPermission) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                viewModel.onReminderToggle(enabled)
                            }
                        )
                    }

                    if (editorState.reminderEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))

                        val reminderTimeMillis = editorState.reminderTimeMillis ?: System.currentTimeMillis()
                        val formattedDate = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()).format(Date(reminderTimeMillis))
                        val formattedTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(reminderTimeMillis))

                        // Active reminder summary pill
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Scheduled for: $formattedDate at $formattedTime",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Pick Date"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = formattedDate, style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Pick Time"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = formattedTime, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Repeat Rule", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeatOptions.forEach { rule ->
                                FilterChip(
                                    selected = editorState.repeatRule.equals(rule, ignoreCase = true),
                                    onClick = { viewModel.onRepeatRuleChanged(rule) },
                                    label = { Text(rule) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Material 3 DatePicker Dialog with SelectableDates (past dates disabled)
    if (showDatePicker) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = editorState.reminderTimeMillis ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = calendar.timeInMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val todayStart = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    return utcTimeMillis >= todayStart - 86400000L
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val newCalendar = Calendar.getInstance().apply {
                                timeInMillis = selectedMillis
                                val currentCal = Calendar.getInstance().apply {
                                    timeInMillis = editorState.reminderTimeMillis ?: System.currentTimeMillis()
                                }
                                set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                                set(Calendar.SECOND, 0)
                            }
                            viewModel.onReminderTimeSet(newCalendar.timeInMillis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Device-aware TimePicker Dialog (12h/24h + Manual Input Toggle)
    if (showTimePicker) {
        DeviceAwareTimePickerDialog(
            initialTimeMillis = editorState.reminderTimeMillis ?: System.currentTimeMillis(),
            onDismissRequest = { showTimePicker = false },
            onConfirm = { hour, minute ->
                val newCalendar = Calendar.getInstance().apply {
                    timeInMillis = editorState.reminderTimeMillis ?: System.currentTimeMillis()
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                }
                viewModel.onReminderTimeSet(newCalendar.timeInMillis)
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceAwareTimePickerDialog(
    initialTimeMillis: Long,
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)

    val calendar = Calendar.getInstance().apply { timeInMillis = initialTimeMillis }
    var hour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }
    var isPm by remember { mutableStateOf(hour >= 12) }

    var isInputMode by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = is24Hour
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Time")
                TextButton(onClick = { isInputMode = !isInputMode }) {
                    Text(if (isInputMode) "Use Dial" else "Manual Input")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isInputMode) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = if (is24Hour) hour.toString() else {
                                val h12 = if (hour % 12 == 0) 12 else hour % 12
                                h12.toString()
                            },
                            onValueChange = {
                                val parsed = it.toIntOrNull() ?: 0
                                if (is24Hour && parsed in 0..23) {
                                    hour = parsed
                                } else if (!is24Hour && parsed in 1..12) {
                                    hour = if (isPm) {
                                        if (parsed == 12) 12 else parsed + 12
                                    } else {
                                        if (parsed == 12) 0 else parsed
                                    }
                                }
                            },
                            label = { Text("Hour") },
                            singleLine = true,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(":", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = minute.toString(),
                            onValueChange = {
                                val parsed = it.toIntOrNull() ?: 0
                                if (parsed in 0..59) minute = parsed
                            },
                            label = { Text("Minute") },
                            singleLine = true,
                            modifier = Modifier.width(90.dp)
                        )
                        if (!is24Hour) {
                            Column {
                                TextButton(onClick = { isPm = false; if (hour >= 12) hour -= 12 }) {
                                    Text("AM", fontWeight = if (!isPm) FontWeight.Bold else FontWeight.Normal)
                                }
                                TextButton(onClick = { isPm = true; if (hour < 12) hour += 12 }) {
                                    Text("PM", fontWeight = if (isPm) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                } else {
                    TimePicker(state = timePickerState)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val finalHour = if (isInputMode) hour else timePickerState.hour
                    val finalMinute = if (isInputMode) minute else timePickerState.minute
                    onConfirm(finalHour, finalMinute)
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
