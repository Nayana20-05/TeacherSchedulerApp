package com.example.teacherscheduler.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.activity.viewModels
import com.example.teacherscheduler.R
import com.example.teacherscheduler.databinding.ActivityAddEditMeetingBinding
import com.example.teacherscheduler.model.Meeting
import com.example.teacherscheduler.util.EnhancedNotificationHelper
import com.example.teacherscheduler.viewmodel.MeetingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class AddEditMeetingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditMeetingBinding
    private lateinit var notificationHelper: EnhancedNotificationHelper
    private val viewModel: MeetingViewModel by viewModels()

    private var editingMeeting: Meeting? = null
    private var startDate = Calendar.getInstance()
    private var endDate = Calendar.getInstance()
    private var startTime = Calendar.getInstance()
    private var endTime = Calendar.getInstance()

    companion object {
        const val EXTRA_MEETING_ID = "extra_meeting_id"

        fun newIntent(context: Context, meetingId: Long? = null): Intent {
            return Intent(context, AddMeetingActivity::class.java).apply {
                meetingId?.let { putExtra(EXTRA_MEETING_ID, it) }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Notification permission
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        binding = ActivityAddEditMeetingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notificationHelper = EnhancedNotificationHelper(this)

        setupToolbar()
        loadMeetingData()
        setupDateTimePickers()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadMeetingData() {
        val meetingId = intent.getLongExtra(EXTRA_MEETING_ID, -1)
        if (meetingId != -1L) {
            binding.toolbarTitle.text = getString(R.string.edit_meeting)
        } else {
            binding.toolbarTitle.text = getString(R.string.add_meeting)
            setDefaultDateTime()
        }
    }

    private fun setDefaultDateTime() {
        val now = Calendar.getInstance()
        startDate.time = now.time
        endDate.time = now.time

        startTime.set(Calendar.MINUTE, 0)
        endTime.time = startTime.time
        endTime.add(Calendar.HOUR_OF_DAY, 1)

        updateDateTimeDisplays()
    }

    private fun setupDateTimePickers() {
        binding.buttonStartDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    startDate.set(y, m, d)
                    updateDateTimeDisplays()
                },
                startDate.get(Calendar.YEAR),
                startDate.get(Calendar.MONTH),
                startDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.buttonStartTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, min ->
                    startTime.set(Calendar.HOUR_OF_DAY, h)
                    startTime.set(Calendar.MINUTE, min)
                    updateDateTimeDisplays()
                },
                startTime.get(Calendar.HOUR_OF_DAY),
                startTime.get(Calendar.MINUTE),
                false
            ).show()
        }

        binding.buttonEndTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, min ->
                    endTime.set(Calendar.HOUR_OF_DAY, h)
                    endTime.set(Calendar.MINUTE, min)
                    updateDateTimeDisplays()
                },
                endTime.get(Calendar.HOUR_OF_DAY),
                endTime.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun updateDateTimeDisplays() {
        val df = SimpleDateFormat("EEE, MMM dd", Locale.getDefault())
        val tf = SimpleDateFormat("hh:mm a", Locale.getDefault())

        binding.buttonStartDate.text = df.format(startDate.time)
        binding.buttonStartTime.text = tf.format(startTime.time)
        binding.buttonEndTime.text = tf.format(endTime.time)
    }

    private fun setupButtons() {
        binding.buttonSave.setOnClickListener { saveMeeting() }
        binding.buttonCancel.setOnClickListener { finish() }
    }

    private fun saveMeeting() {
        val meeting = Meeting(
            id = 0,
            title = binding.editTitle.text.toString(),
            withWhom = binding.editWithWhom.text.toString(),
            location = binding.editLocation.text.toString(),
            notes = binding.editNotes.text.toString(),
            startDate = startDate.time,
            endDate = endDate.time,
            startTime = startTime.time,
            endTime = endTime.time,
            isActive = true,
            notificationsEnabled = binding.switchNotifications.isChecked,
            reminderMinutes = 15
        )

        lifecycleScope.launch {
            viewModel.insertMeeting(meeting)

            if (meeting.notificationsEnabled) {
                notificationHelper.scheduleMeetingNotifications(meeting)
            }

            Toast.makeText(this@AddEditMeetingActivity, "Meeting saved", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }
    }
}