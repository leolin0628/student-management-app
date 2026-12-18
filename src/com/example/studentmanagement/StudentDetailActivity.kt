// StudentDetailActivity.kt
package com.example.studentmanagement

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagement.db.DatabaseHelper

class StudentDetailActivity : AppCompatActivity() {

    private lateinit var dateAdapter: DateAdapter
    private var dateList: MutableList<String> = mutableListOf() // Initialize dateList to an empty list
    private lateinit var dbHelper: DatabaseHelper
    private var studentName: String? = null
    private var studentClass: String? = null

    companion object {
        const val REQUEST_CODE_ADD_TASK = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_detail)

        dbHelper = DatabaseHelper(this)

        // Get the student name and class passed from the previous activity
        studentName = intent.getStringExtra("STUDENT_NAME")
        studentClass = intent.getStringExtra("STUDENT_CLASS")

        // Set the student's name and class
        findViewById<TextView>(R.id.tv_student_name).text = "学生姓名: $studentName"
        findViewById<TextView>(R.id.tv_student_class).text = "年级: $studentClass"

        // Initialize the RecyclerView
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_dates)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize the date adapter
        dateAdapter = DateAdapter(dateList) { date ->
            openTaskListActivity(date)  // Open task list when a date is clicked
        }
        recyclerView.adapter = dateAdapter

        // Add task button click listener
        findViewById<Button>(R.id.btn_add_item).setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            intent.putExtra("STUDENT_NAME", studentName) // Pass the student's name to AddTaskActivity
            startActivityForResult(intent, REQUEST_CODE_ADD_TASK)
        }

        // Back button click listener
        findViewById<Button>(R.id.btn_back).setOnClickListener {
            finish()  // Return to the previous screen
        }

        // Delete button click listener
        findViewById<Button>(R.id.btn_backsc).setOnClickListener {
            showDeleteConfirmationDialog() // Show the delete confirmation dialog
        }

        // Load initial data
        refreshData()
    }

    // Refresh data when the activity resumes
    override fun onResume() {
        super.onResume()
        refreshData()
    }

    // Method to refresh the data and update the RecyclerView
    private fun refreshData() {
        // Clear the current list and reload data from the database
        dateList.clear()
        dateList.addAll(getTaskDatesFromDatabase())

        // Reinitialize the adapter to ensure data is displayed correctly
        dateAdapter.notifyDataSetChanged() // Notify the adapter that the data has changed
    }

    // Show the delete confirmation dialog
    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("删除学生")
            .setMessage("确定要删除该学生及其所有相关信息吗？")
            .setPositiveButton("删除") { dialog, _ ->
                deleteStudentFromDatabase()
                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // Delete the student and their related tasks from the database
    private fun deleteStudentFromDatabase() {
        val db = dbHelper.writableDatabase

        // Delete tasks related to the student
        db.delete(DatabaseHelper.TABLE_TASK, "${DatabaseHelper.STUDENT_NAME} = ?", arrayOf(studentName))

        // Delete the student information
        db.delete(DatabaseHelper.TABLE_STUDENT, "${DatabaseHelper.COLUMN_NAME} = ?", arrayOf(studentName))

        db.close()

        // Close the activity after deletion
        finish()
    }

    // Fetch the task dates associated with the student from the database
    private fun getTaskDatesFromDatabase(): MutableList<String> {
        val dates = mutableListOf<String>()
        val db = dbHelper.readableDatabase

        println("Querying tasks for student: $studentName")

        val cursor = db.rawQuery(
            "SELECT DISTINCT ${DatabaseHelper.TASK_DATE} FROM ${DatabaseHelper.TABLE_TASK} WHERE ${DatabaseHelper.STUDENT_NAME} = ?",
            arrayOf(studentName)
        )

        if (cursor.moveToFirst()) {
            do {
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_DATE))
                println("Found task date: $date") // Log each date found
                dates.add(date)
            } while (cursor.moveToNext())
        } else {
            println("No tasks found for student: $studentName") // Log if no data is found
        }

        cursor.close()
        db.close()

        return dates
    }

    // Open the task list activity and pass the selected date
    private fun openTaskListActivity(date: String) {
        val intent = Intent(this, TaskListActivity::class.java)
        intent.putExtra("SELECTED_DATE", date)
        intent.putExtra("STUDENT_NAME", studentName) // Pass the student's name to TaskListActivity
        startActivity(intent)
    }
}
