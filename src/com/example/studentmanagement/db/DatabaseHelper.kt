// DatabaseHelper.kt
package com.example.studentmanagement.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // 创建学生表
        db.execSQL(
            "CREATE TABLE $TABLE_STUDENT (" +
                    "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "$COLUMN_NAME TEXT," +
                    "$COLUMN_CLASS TEXT," +
                    "$COLUMN_TIME TEXT," +
                    "$COLUMN_DATE TEXT," +
                    "$COLUMN_WEEKDAY TEXT" +
                    ")"
        )

        // 创建任务表
        db.execSQL(
            "CREATE TABLE $TABLE_TASK (" +
                    "$TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "$TASK_DESCRIPTION TEXT," +
                    "$TASK_DATE TEXT," +
                    "$TASK_WEEKDAY TEXT," +
                    "$STUDENT_NAME TEXT" + // 可选，用于关联任务与学生
                    ")"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 删除旧表并创建新表
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASK")
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME = "student_management.db"
        const val DATABASE_VERSION = 3  // Incremented version number

        const val TABLE_STUDENT = "student"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_CLASS = "class"
        const val COLUMN_TIME = "time"
        const val COLUMN_DATE = "date"
        const val COLUMN_WEEKDAY = "weekday"

        const val TABLE_TASK = "task"
        const val TASK_ID = "id"
        const val TASK_DESCRIPTION = "description"
        const val TASK_DATE = "date"
        const val TASK_WEEKDAY = "weekday"
        const val STUDENT_NAME = "student_name"
    }
}
