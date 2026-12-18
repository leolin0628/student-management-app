// MainActivity.kt
package com.example.studentmanagement

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagement.db.DatabaseHelper

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var adapter: StudentAdapter? = null
    private var studentList: MutableList<Student> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        val recyclerView: RecyclerView = findViewById(R.id.recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 初始化 studentList 和 adapter
        studentList = getStudentListFromDatabase().toMutableList()
        adapter = StudentAdapter(studentList) { student ->
            openSearchStudentActivity(student)
        }
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btn_add_student).setOnClickListener {
            val intent = Intent(this, AddStudentActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btn_timetable).setOnClickListener {
            val intent = Intent(this, ScheduleActivity::class.java)
            startActivity(intent)
        }
    }

    private fun getStudentListFromDatabase(): List<Student> {
        val studentList = mutableListOf<Student>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_STUDENT}", null)

        if (cursor.moveToFirst()) {
            do {
                // 确保获取的列名正确
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME))
                val studentClass = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS))
                val time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))

                studentList.add(Student(name, studentClass, time, date,""))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()

        return studentList
    }

    private fun openSearchStudentActivity(student: Student) {
        val intent = Intent(this, SearchStudentActivity::class.java)
        intent.putExtra("SELECTED_STUDENT", student.name)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // 刷新数据
        studentList.clear()
        studentList.addAll(getStudentListFromDatabase())
        adapter?.notifyDataSetChanged()  // 通知适配器数据已更改
    }
}
