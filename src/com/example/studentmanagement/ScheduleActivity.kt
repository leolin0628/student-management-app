package com.example.studentmanagement

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class ScheduleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)

        // 设置每个按钮的点击事件
        findViewById<Button>(R.id.btn_monday).setOnClickListener { openDaySchedule("星期一") }
        findViewById<Button>(R.id.btn_tuesday).setOnClickListener { openDaySchedule("星期二") }
        findViewById<Button>(R.id.btn_wednesday).setOnClickListener { openDaySchedule("星期三") }
        findViewById<Button>(R.id.btn_thursday).setOnClickListener { openDaySchedule("星期四") }
        findViewById<Button>(R.id.btn_friday).setOnClickListener { openDaySchedule("星期五") }
        findViewById<Button>(R.id.btn_saturday).setOnClickListener { openDaySchedule("星期六") }
        findViewById<Button>(R.id.btn_sunday).setOnClickListener { openDaySchedule("星期日") }

        // 返回按钮处理
        findViewById<Button>(R.id.btn_back).setOnClickListener {
            finish() // 返回到前一个页面
        }
    }

    private fun openDaySchedule(day: String) {
        val intent = Intent(this, DayScheduleActivity::class.java)
        intent.putExtra("SELECTED_DAY", day)
        startActivity(intent)
    }
}

