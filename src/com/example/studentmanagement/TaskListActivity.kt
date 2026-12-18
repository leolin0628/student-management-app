// TaskListActivity.kt
package com.example.studentmanagement

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagement.db.DatabaseHelper

class TaskListActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskAdapter
    private lateinit var taskList: MutableList<Task> // Use Task data class instead of String
    private lateinit var dbHelper: DatabaseHelper
    private var studentName: String? = null
    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)

        dbHelper = DatabaseHelper(this)

        // Get the selected date and student name passed from the previous activity
        selectedDate = intent.getStringExtra("SELECTED_DATE") ?: "未知日期"
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "未知学生"

        // Set the selected date at the top of the screen
        val dateTextView = findViewById<TextView>(R.id.tv_date)
        dateTextView.text = selectedDate

        // Retrieve tasks for the selected date and student from the database
        taskList = getTasksForDate(selectedDate!!)

        // Set up RecyclerView
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_tasks)
        recyclerView.layoutManager = LinearLayoutManager(this)
        taskAdapter = TaskAdapter(taskList) { task ->
            deleteTask(task) // Handle task deletion
        }
        recyclerView.adapter = taskAdapter

        // Handle the back button
        findViewById<Button>(R.id.btn_back).setOnClickListener {
            finish()  // Go back to the previous screen
        }

        // Handle the edit button
        findViewById<Button>(R.id.bt_edt).setOnClickListener {
            showAddTaskDialog() // Show dialog to add new task
        }
    }

    // TaskListActivity.kt (showAddTaskDialog method)
    private fun showAddTaskDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val taskInput = dialogView.findViewById<EditText>(R.id.edit_task_description)

        val alertDialog = AlertDialog.Builder(this, R.style.WhiteAlertDialogTheme) // 使用自定义样式
            .setTitle("添加任务")
            .setView(dialogView)
            .setPositiveButton("添加") { dialog, _ ->
                val taskDescription = taskInput.text.toString().trim()
                if (taskDescription.isNotEmpty()) {
                    addTaskToDatabase(taskDescription)
                    dialog.dismiss()
                } else {
                    Log.d("TaskListActivity", "任务描述不能为空")
                }
            }
            .setNegativeButton("取消") { dialog, _ -> dialog.dismiss() }
            .create()

        alertDialog.show()
    }

    // Add a new task to the database
    private fun addTaskToDatabase(description: String) {
        val db = dbHelper.writableDatabase
        val insertQuery = "INSERT INTO ${DatabaseHelper.TABLE_TASK} (${DatabaseHelper.TASK_DESCRIPTION}, ${DatabaseHelper.TASK_DATE}, ${DatabaseHelper.TASK_WEEKDAY}, ${DatabaseHelper.STUDENT_NAME}) VALUES ('$description', '$selectedDate', '', '$studentName')"
        db.execSQL(insertQuery)
        db.close()

        // Refresh the task list after adding the new task
        taskList.add(Task(0, description)) // Adding task to the list with an assumed ID
        taskAdapter.notifyDataSetChanged()
    }

    // Fetch tasks for the selected date and student from the database
    private fun getTasksForDate(date: String): MutableList<Task> {
        val tasks = mutableListOf<Task>()
        val db = dbHelper.readableDatabase

        // Query tasks based on both date and student name
        val cursor = db.rawQuery(
            "SELECT ${DatabaseHelper.TASK_ID}, ${DatabaseHelper.TASK_DESCRIPTION} FROM ${DatabaseHelper.TABLE_TASK} WHERE ${DatabaseHelper.TASK_DATE} = ? AND ${DatabaseHelper.STUDENT_NAME} = ?",
            arrayOf(date, studentName)
        )

        if (cursor.moveToFirst()) {
            do {
                val taskId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_ID))
                val taskDescription = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_DESCRIPTION))
                tasks.add(Task(taskId, taskDescription))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()

        return tasks
    }

    // Delete the task from the database and refresh the list
    private fun deleteTask(task: Task) {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_TASK, "${DatabaseHelper.TASK_ID} = ?", arrayOf(task.id.toString()))
        db.close()

        // Refresh the task list after deletion
        taskList.remove(task)
        taskAdapter.notifyDataSetChanged()
    }
}
