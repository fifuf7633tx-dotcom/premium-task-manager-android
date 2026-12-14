package com.repoforge.taskmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val dueDate: Long,
    val dueTime: String,
    val priority: String, // Low, Medium, High
    val category: String, // Personal, Work, Study, Shopping, Health, Other
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val repeatMode: String = "None" // None, Daily, Weekly, Monthly
)
