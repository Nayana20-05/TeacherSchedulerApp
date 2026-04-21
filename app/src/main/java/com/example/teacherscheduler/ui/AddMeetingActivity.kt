package com.example.teacherscheduler.ui
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import com.example.teacherscheduler.R
class AddMeetingActivity : AppCompatActivity() {

    private lateinit var startTxt: TextView
    private lateinit var endTxt: TextView

    private val startCal = Calendar.getInstance()
    private val endCal = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_meeting)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnEnd = findViewById<Button>(R.id.btnEnd)

        startTxt = findViewById(R.id.txtStart)
        endTxt = findViewById(R.id.txtEnd)

        btnStart.setOnClickListener {
            showStartPicker()
        }

        btnEnd.setOnClickListener {
            showEndPicker()
        }
    }

    private fun showStartPicker() {
        val h = startCal.get(Calendar.HOUR_OF_DAY)
        val m = startCal.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, hour, min ->
            startCal.set(Calendar.HOUR_OF_DAY, hour)
            startCal.set(Calendar.MINUTE, min)
            startTxt.text = "$hour:$min"
        }, h, m, false).show()
    }

    private fun showEndPicker() {
        val h = endCal.get(Calendar.HOUR_OF_DAY)
        val m = endCal.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, hour, min ->
            endCal.set(Calendar.HOUR_OF_DAY, hour)
            endCal.set(Calendar.MINUTE, min)
            endTxt.text = "$hour:$min"
        }, h, m, false).show()
    }
}