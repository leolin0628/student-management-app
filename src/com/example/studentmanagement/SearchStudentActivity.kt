// SearchStudentActivity.kt
package com.example.studentmanagement

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagement.db.DatabaseHelper

class SearchStudentActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var searchAdapter: SearchAdapter
    private lateinit var studentList: List<Student>  // Original student data
    private lateinit var filteredList: MutableList<Student>  // Filtered student data for search

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_student)

        dbHelper = DatabaseHelper(this)

        // Initialize data
        studentList = getStudentList()
        filteredList = studentList.toMutableList()

        // Set up RecyclerView
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_students)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize SearchAdapter and set click listener
        searchAdapter = SearchAdapter(filteredList) { student ->
            openStudentDetailActivity(student)
        }
        recyclerView.adapter = searchAdapter

        // Search bar listener
        val searchEditText = findViewById<EditText>(R.id.editTextSearch)
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Back button listener
        findViewById<Button>(R.id.btn_back).setOnClickListener {
            finish()  // Return to the previous screen
        }
    }

    // Refresh data when the activity resumes
    override fun onResume() {
        super.onResume()
        refreshData()  // Call refreshData to reload the student list
    }

    // Refresh student data and update the RecyclerView
    private fun refreshData() {
        // Reload data from the database
        studentList = getStudentList()
        filteredList.clear()
        filteredList.addAll(studentList)
        searchAdapter.notifyDataSetChanged() // Notify adapter of data change
    }

    // Filter search results based on user input
    private fun filter(text: String) {
        filteredList.clear()
        if (text.isEmpty()) {
            filteredList.addAll(studentList)
        } else {
            for (student in studentList) {
                if (student.name.contains(text, ignoreCase = true)) {
                    filteredList.add(student)
                }
            }
        }
        searchAdapter.notifyDataSetChanged()
    }

    // Open the student detail activity
    private fun openStudentDetailActivity(student: Student) {
        val intent = Intent(this, StudentDetailActivity::class.java)
        intent.putExtra("STUDENT_NAME", student.name)
        intent.putExtra("STUDENT_CLASS", student.studentClass)
        startActivity(intent)
    }

    // Get the list of students from the database
    private fun getStudentList(): List<Student> {
        val studentList = mutableListOf<Student>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_STUDENT}", null)

        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME))
                val studentClass = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS))
                val time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                val weekday = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WEEKDAY))

                // Create a Student object based on the database fields
                studentList.add(Student(name, studentClass, time, date, weekday))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()

        return studentList
    }
}
