// AddTaskActivity.kt
package com.example.studentmanagement

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentmanagement.db.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var taskContainer: LinearLayout
    private val taskList = mutableListOf<String>()  // Used to store task data
    private lateinit var dbHelper: DatabaseHelper
    private var studentName: String? = null  // Current student's name
    private var selectedDate: String = ""    // Selected date
    private var selectedWeekday: String = "" // Selected weekday

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        dbHelper = DatabaseHelper(this)

        // Get the student's name passed from StudentDetailActivity
        studentName = intent.getStringExtra("STUDENT_NAME")

        taskContainer = findViewById(R.id.task_container)

        findViewById<Button>(R.id.btn_add_task).setOnClickListener {
            addTaskInputField()
        }

        findViewById<Button>(R.id.btn_complete).setOnClickListener {
            if (taskContainer.childCount > 0) {
                showDatePicker() // Show date picker when complete is clicked
            } else {
                Toast.makeText(this, "请先添加任务", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btn_back).setOnClickListener {
            finish()
        }
    }

    private fun addTaskInputField() {
        val taskInput = EditText(this)
        taskInput.hint = "输入任务"
        taskInput.setHintTextColor(Color.GRAY)
        taskInput.setTextColor(Color.BLACK)
        taskInput.setBackgroundResource(R.drawable.edit_text_background)
        taskInput.setPadding(50, 50, 50, 50)
        taskInput.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        taskContainer.addView(taskInput)
    }

    private fun collectTasks() {
        taskList.clear()
        for (i in 0 until taskContainer.childCount) {
            val taskInput = taskContainer.getChildAt(i) as EditText
            val taskText = taskInput.text.toString().trim()
            if (taskText.isNotEmpty()) {
                taskList.add(taskText)
            }
        }

        if (taskList.isNotEmpty()) {
            saveTasksToDatabase()
            setResult(Activity.RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "请添加至少一个任务", Toast.LENGTH_SHORT).show()
        }
    }

    // Show date picker dialog
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
                selectedWeekday = SimpleDateFormat("EEEE", Locale.CHINA).format(calendar.time) // Ensure the format matches the database values like "周一"
                collectTasks() // Collect tasks after selecting the date
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun saveTasksToDatabase() {
        val db = dbHelper.writableDatabase

        for (task in taskList) {
            val insertQuery = "INSERT INTO ${DatabaseHelper.TABLE_TASK} (${DatabaseHelper.TASK_DESCRIPTION}, ${DatabaseHelper.TASK_DATE}, ${DatabaseHelper.TASK_WEEKDAY}, ${DatabaseHelper.STUDENT_NAME}) VALUES ('$task', '$selectedDate', '$selectedWeekday', '$studentName')"
            db.execSQL(insertQuery)
        }
        db.close()
    }
}
