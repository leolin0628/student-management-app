package com.example.studentmanagement

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SearchAdapter(
    private val studentList: List<Student>,
    private val onItemClick: (Student) -> Unit // 添加点击事件监听器
) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return SearchViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val student = studentList[position]
        holder.nameTextView.text = student.name
        holder.classTextView.text = student.studentClass

        // 设置点击事件
        holder.itemView.setOnClickListener {
            onItemClick(student)
        }
    }

    override fun getItemCount() = studentList.size

    class SearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.tv_student_name)
        val classTextView: TextView = itemView.findViewById(R.id.tv_student_class)
    }
}

