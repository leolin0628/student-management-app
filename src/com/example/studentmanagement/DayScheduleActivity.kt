// DayScheduleActivity.kt
package com.example.studentmanagement

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagement.db.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class DayScheduleActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_day_schedule)

        dbHelper = DatabaseHelper(this)

        // 获取传递过来的星期几信息
        val day = intent.getStringExtra("SELECTED_DAY") ?: "未知"
        Log.d("DayScheduleActivity", "Selected day: $day") // 日志输出选择的周几

        // 设置顶部标题
        val titleTextView = findViewById<TextView>(R.id.tv_day_title)
        titleTextView.text = "$day 课程安排"

        // 初始化RecyclerView
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_schedule)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 查询所有任务并进行过滤
        val scheduleList = getAllSchedules().filter { schedule ->
            // 判断任务日期的星期几是否匹配所选的周几
            isDateMatchingWeekday(schedule.time, day)
        }

        if (scheduleList.isEmpty()) {
            Log.d("DayScheduleActivity", "No schedules found for $day")
        } else {
            Log.d("DayScheduleActivity", "Schedules found: ${scheduleList.size}")
        }
        recyclerView.adapter = ScheduleAdapter(scheduleList)

        // 强制显示滚动条
        recyclerView.isVerticalScrollBarEnabled = true
    }

    // 获取所有任务数据
    // DayScheduleActivity.kt
    private fun getAllSchedules(): List<Schedule> {
        val scheduleList = mutableListOf<Schedule>()
        val db = dbHelper.readableDatabase

        // Query all tasks
        val cursor = db.rawQuery(
            "SELECT ${DatabaseHelper.TASK_DESCRIPTION}, ${DatabaseHelper.TASK_DATE}, ${DatabaseHelper.STUDENT_NAME} FROM ${DatabaseHelper.TABLE_TASK}",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val taskDescription = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_DESCRIPTION)) ?: "无描述"
                val taskDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_DATE)) ?: "无日期"
                val studentName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.STUDENT_NAME)) ?: "未知学生" // Handling null case

                // Log each task information
                Log.d("DayScheduleActivity", "Found task: $taskDescription on $taskDate for $studentName")

                // Create Schedule object and add to the list
                scheduleList.add(Schedule(taskDate,studentName))
            } while (cursor.moveToNext())
        } else {
            Log.d("DayScheduleActivity", "No tasks found in the database.")
        }

        cursor.close()
        db.close()

        return scheduleList
    }


    // 判断日期是否与所选的周几匹配
    // DayScheduleActivity.kt
    private fun isDateMatchingWeekday(date: String, selectedWeekday: String): Boolean {
        return try {
            // Define the date format matching your database (yyyy-MM-dd)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            // Parse the stored date
            val taskDate = dateFormat.parse(date)

            // Convert parsed date to the weekday name, ensuring it's in the same format as selectedWeekday
            val taskWeekday = SimpleDateFormat("EEEE", Locale.CHINA).format(taskDate)

            // Log the conversion for debugging
            Log.d("DayScheduleActivity", "Parsed date: $date is a $taskWeekday, matching against selected: $selectedWeekday")

            // Compare the weekday from the parsed date to the selected weekday
            taskWeekday == selectedWeekday
        } catch (e: Exception) {
            Log.e("DayScheduleActivity", "Error parsing date: $date", e)
            false
        }
    }

}
