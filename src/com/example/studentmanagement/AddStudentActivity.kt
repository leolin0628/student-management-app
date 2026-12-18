// AddStudentActivity.kt
package com.example.studentmanagement

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentmanagement.db.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddStudentActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var selectedDate: String
    private lateinit var selectedWeekday: String
    private lateinit var selectedTime: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_student)

        dbHelper = DatabaseHelper(this)

        val nameInput = findViewById<EditText>(R.id.editTextName)
        val classInput = findViewById<EditText>(R.id.editTextClass)
        val timeButton = findViewById<Button>(R.id.buttonTimePicker)
        val addButton = findViewById<Button>(R.id.buttonAdd)

        timeButton.setOnClickListener {
            showDateTimePicker()
        }

        addButton.setOnClickListener {
            val name = nameInput.text.toString()
            val studentClass = classInput.text.toString()

            if (name.isNotBlank() && studentClass.isNotBlank() && ::selectedTime.isInitialized && ::selectedDate.isInitialized) {
                addStudentToDatabase(name, studentClass, selectedTime, selectedDate, selectedWeekday)
                Toast.makeText(this, "学生信息已添加", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "请填写所有信息", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()

        // 日期选择器
        val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            // 获取选中的星期几
            selectedWeekday = SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.time)
            selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

            // 时间选择器
            val timePicker = TimePickerDialog(this, { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)

                selectedTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)

                // 更新按钮显示
                findViewById<Button>(R.id.buttonTimePicker).text = "$selectedDate $selectedTime $selectedWeekday"
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true)

            timePicker.show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

        datePicker.show()
    }

    private fun addStudentToDatabase(name: String, studentClass: String, time: String, date: String, weekday: String) {
        val db = dbHelper.writableDatabase
        val insertQuery = "INSERT INTO ${DatabaseHelper.TABLE_STUDENT} (${DatabaseHelper.COLUMN_NAME}, ${DatabaseHelper.COLUMN_CLASS}, ${DatabaseHelper.COLUMN_TIME}, ${DatabaseHelper.COLUMN_DATE}, ${DatabaseHelper.COLUMN_WEEKDAY}) VALUES ('$name', '$studentClass', '$time', '$date', '$weekday')"
        db.execSQL(insertQuery)
        db.close()
    }
}
