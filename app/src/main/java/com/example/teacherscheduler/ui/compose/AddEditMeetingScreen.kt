package com.example.teacherscheduler.ui.compose

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.teacherscheduler.model.Meeting
import com.example.teacherscheduler.ui.compose.components.*
import com.example.teacherscheduler.ui.theme.*
import com.example.teacherscheduler.viewmodel.MeetingViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMeetingScreen(
    meeting: Meeting? = null,
    onSave: (Meeting) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val viewModel: MeetingViewModel = hiltViewModel()

    var title by remember { mutableStateOf(meeting?.title ?: "") }
    var withWhom by remember { mutableStateOf(meeting?.withWhom ?: "") }
    var location by remember { mutableStateOf(meeting?.location ?: "") }
    var notes by remember { mutableStateOf(meeting?.notes ?: "") }
    var selectedDate by remember { mutableStateOf(meeting?.startDate ?: Date()) }
    var startTime by remember { mutableStateOf(meeting?.startTime ?: Date()) }
    var endTime by remember { mutableStateOf(meeting?.endTime ?: Date()) }
    var notificationsEnabled by remember { mutableStateOf(meeting?.notificationsEnabled ?: true) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    val isEditing = meeting != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Meeting" else "Add Meeting") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = withWhom,
                onValueChange = { withWhom = it },
                label = { Text("With Whom") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth()
            )
            // ✅ Start Time
            Text(
                text = "Start: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(startTime)}"
            )

            Button(onClick = { showStartTimePicker = true }) {
                Text("Set Start Time")
            }

// ✅ End Time
            Text(
                text = "End: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(endTime)}"
            )

            Button(onClick = { showEndTimePicker = true }) {
                Text("Set End Time")
            }

            Button(
                onClick = {
                    if (title.isNotBlank() && withWhom.isNotBlank()) {

                        val newMeeting = Meeting(
                            title = title,
                            withWhom = withWhom,
                            location = location,
                            notes = notes,
                            startDate = selectedDate,
                            endDate = selectedDate,
                            date = selectedDate,
                            startTime = startTime,
                            endTime = endTime,
                            notificationsEnabled = notificationsEnabled,
                            isActive = true
                        )

                        viewModel.insertMeeting(newMeeting)

                        Toast.makeText(context, "Meeting saved", Toast.LENGTH_SHORT).show()
                        onSave(newMeeting)

                    } else {
                        Toast.makeText(context, "Fill required fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Update Meeting" else "Add Meeting")
            }
        }
    }
    if (showStartTimePicker) {
        val cal = Calendar.getInstance().apply { time = startTime }
        if (showEndTimePicker) {
            val cal = Calendar.getInstance().apply { time = endTime }

            val state = rememberTimePickerState(
                initialHour = cal.get(Calendar.HOUR_OF_DAY),
                initialMinute = cal.get(Calendar.MINUTE)
            )

            AlertDialog(
                onDismissRequest = { showEndTimePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val newCal = Calendar.getInstance()
                        newCal.set(Calendar.HOUR_OF_DAY, state.hour)
                        newCal.set(Calendar.MINUTE, state.minute)

                        endTime = newCal.time   // 🔥 IMPORTANT

                        showEndTimePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showEndTimePicker = false }) {
                        Text("Cancel")
                    }
                },
                text = { TimePicker(state = state) }
            )
        }
        val state = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE)
        )


        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val newCal = Calendar.getInstance()
                    newCal.set(Calendar.HOUR_OF_DAY, state.hour)
                    newCal.set(Calendar.MINUTE, state.minute)
                    startTime = newCal.time
                    showStartTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = { TimePicker(state = state) }
        )
    if (showEndTimePicker) {
        val cal = Calendar.getInstance().apply { time = endTime }
        val state = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE)
        )

        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val newCal = Calendar.getInstance()
                    newCal.set(Calendar.HOUR_OF_DAY, state.hour)
                    newCal.set(Calendar.MINUTE, state.minute)
                    endTime = newCal.time
                    showEndTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = { TimePicker(state = state) }
        )
    }
}}