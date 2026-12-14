package com.repoforge.taskmanager

import android.app.Application
import com.repoforge.taskmanager.data.TaskDatabase
import com.repoforge.taskmanager.data.TaskRepository

class TaskApplication : Application() {
    val database by lazy { TaskDatabase.getDatabase(this) }
    val repository by lazy { TaskRepository(database.taskDao()) }
}
