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
import com.example.teacherscheduler.R
import com.example.teacherscheduler.data.Repository
import com.example.teacherscheduler.databinding.ActivityAddEditClassBinding
import com.example.teacherscheduler.model.Class
import com.example.teacherscheduler.util.EnhancedNotificationHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddEditClassActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditClassBinding
    private lateinit var repository: Repository
    private lateinit var notificationHelper: EnhancedNotificationHelper

    private var editingClass: Class? = null

    private var startDate = Calendar.getInstance()
    private var endDate = Calendar.getInstance()
    private var startTime = Calendar.getInstance()
    private var endTime = Calendar.getInstance()

    private var selectedReminderMinutes: Int = 15

    companion object {
        const val EXTRA_CLASS_ID = "extra_class_id"

        fun newIntent(context: Context, classId: Long? = null): Intent {
            return Intent(context, AddEditClassActivity::class.java).apply {
                classId?.let { putExtra(EXTRA_CLASS_ID, it) }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditClassBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(this)
        notificationHelper = EnhancedNotificationHelper(this)

        setupToolbar()
        loadClassData()
        setupDateTimePickers()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadClassData() {
        val classId = intent.getLongExtra(EXTRA_CLASS_ID, -1)

        if (classId != -1L) {
            lifecycleScope.launch {
                editingClass = repository.getClassById(classId)
                editingClass?.let { populateFields(it) }
            }
        } else {
            setDefaultDateTime()
        }
    }

    private fun populateFields(classItem: Class) {
        binding.editSubject.setText(classItem.subject)
        binding.editDepartment.setText(classItem.department)
        binding.editRoomNumber.setText(classItem.roomNumber)

        startDate.time = classItem.startDate
        endDate.time = classItem.endDate
        startTime.time = classItem.startTime
        endTime.time = classItem.endTime

        updateDateTimeDisplays()
    }

    private fun setDefaultDateTime() {
        val now = Calendar.getInstance()
        startDate.time = now.time
        endDate.time = now.time
        startTime.time = now.time
        endTime.add(Calendar.HOUR_OF_DAY, 1)

        updateDateTimeDisplays()
    }

    private fun setupDateTimePickers() {

        binding.buttonDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    startDate.set(year, month, day)
                    endDate.set(year, month, day)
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
                { _, hour, minute ->
                    startTime.set(Calendar.HOUR_OF_DAY, hour)
                    startTime.set(Calendar.MINUTE, minute)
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
                { _, hour, minute ->
                    endTime.set(Calendar.HOUR_OF_DAY, hour)
                    endTime.set(Calendar.MINUTE, minute)
                    updateDateTimeDisplays()
                },
                endTime.get(Calendar.HOUR_OF_DAY),
                endTime.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun updateDateTimeDisplays() {
        val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        binding.buttonDate.text = dateFormat.format(startDate.time)
        binding.buttonStartTime.text = timeFormat.format(startTime.time)
        binding.buttonEndTime.text = timeFormat.format(endTime.time)
    }

    private fun setupButtons() {

        binding.buttonSave.setOnClickListener {
            saveClass()
        }

        binding.buttonCancel.setOnClickListener {
            finish()
        }

        binding.buttonDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun saveClass() {

        val subject = binding.editSubject.text.toString().trim()
        val department = binding.editDepartment.text.toString().trim()
        val roomNumber = binding.editRoomNumber.text.toString().trim()

        if (subject.isEmpty() || department.isEmpty() || roomNumber.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val classItem = Class(
            id = editingClass?.id ?: 0,
            subject = subject,
            department = department,
            roomNumber = roomNumber,
            startDate = startDate.time,
            endDate = endDate.time,
            startTime = startTime.time,
            endTime = endTime.time,
            isRecurring = false,
            reminderMinutes = selectedReminderMinutes,
            notificationsEnabled = true   // ✅ IMPORTANT
        )

        lifecycleScope.launch {
            try {

                if (editingClass != null) {
                    repository.updateClass(classItem)
                } else {
                    repository.insertClass(classItem)
                }

                // 🔥 TEST notification
                notificationHelper.showInstantNotification(
                    "Class Added",
                    "Your class is scheduled"
                )

                // 🔥 REAL notification
                lifecycleScope.launch {
                    try {

                        val newId = if (editingClass != null) {
                            repository.updateClass(classItem)
                            classItem.id
                        } else {
                            repository.insertClass(classItem)
                        }

                        val updatedClass = classItem.copy(id = newId)

                        // TEST
                        notificationHelper.showInstantNotification(
                            "Class Added",
                            "Your class is scheduled"
                        )

                        // REAL
                        notificationHelper.scheduleClassNotifications(updatedClass)

                        Toast.makeText(this@AddEditClassActivity, "Saved!", Toast.LENGTH_SHORT).show()

                        setResult(RESULT_OK)
                        finish()

                    } catch (e: Exception) {
                        Toast.makeText(this@AddEditClassActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

                Toast.makeText(this@AddEditClassActivity, "Saved!", Toast.LENGTH_SHORT).show()

                setResult(RESULT_OK)
                finish()

            } catch (e: Exception) {
                Toast.makeText(this@AddEditClassActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation() {
        editingClass?.let {
            AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete this class?")
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        repository.deleteClass(it)
                        finish()
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
}