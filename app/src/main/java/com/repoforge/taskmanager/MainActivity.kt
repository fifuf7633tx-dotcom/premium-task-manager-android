package com.repoforge.taskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.repoforge.taskmanager.data.TaskEntity
import com.repoforge.taskmanager.ui.theme.TaskManagerTheme
import com.repoforge.taskmanager.ui.viewmodel.TaskViewModel
import java.util.Date

class MainActivity : ComponentActivity() {
    private val taskViewModel: TaskViewModel by viewModels {
        TaskViewModel.Factory((application as TaskApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaskManagerTheme {
                MainScreen(taskViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: TaskViewModel) {
    val navController = rememberNavController()
    var showAddTaskDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Premium Task Manager") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val items = listOf(
                    Triple("home", "Home", Icons.Default.Home),
                    Triple("tasks", "Tasks", Icons.Default.List),
                    Triple("calendar", "Calendar", Icons.Default.DateRange),
                    Triple("stats", "Stats", Icons.Default.Info),
                    Triple("settings", "Settings", Icons.Default.Settings)
                )

                items.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddTaskDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(viewModel) }
            composable("tasks") { TasksScreen(viewModel) }
            composable("calendar") { CalendarScreen(viewModel) }
            composable("stats") { StatsScreen(viewModel) }
            composable("settings") { SettingsScreen() }
        }

        if (showAddTaskDialog) {
            AddTaskDialog(
                onDismiss = { showAddTaskDialog = false },
                onSave = { title, desc, priority, category ->
                    viewModel.addTask(
                        TaskEntity(
                            title = title,
                            description = desc,
                            dueDate = Date().time,
                            dueTime = "12:00 PM",
                            priority = priority,
                            category = category
                        )
                    )
                    showAddTaskDialog = false
                }
            )
        }
    }
}

@Composable
fun HomeScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState()
    val completedCount = tasks.count { it.isCompleted }
    val pendingCount = tasks.size - completedCount

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Welcome Back!", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Today's Overview", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Tasks: ${tasks.size}")
                Text("Completed: $completedCount")
                Text("Pending: $pendingCount")
            }
        }
    }
}

@Composable
fun TasksScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "All Tasks", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (tasks.isEmpty()) {
            Text("No tasks found. Click '+' to add one!")
        } else {
            androidx.compose.foundation.lazy.LazyColumn {
                items(tasks.size) { index ->
                    val task = tasks[index]
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = task.title, style = MaterialTheme.typography.titleMedium)
                                Text(text = task.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { checked ->
                                    viewModel.updateTask(task.copy(isCompleted = checked))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(viewModel: TaskViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Calendar View", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Monthly calendar & scheduled tasks overview.")
    }
}

@Composable
fun StatsScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState()
    val completed = tasks.count { it.isCompleted }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Productivity Statistics", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Completed Tasks History: $completed / ${tasks.size}")
    }
}

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Theme: System Default")
        Text("Notifications: Enabled")
        Text("Backup & Restore: Local Storage")
    }
}

@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onSave: (String, String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var category by remember { mutableStateOf("Personal") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Task") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(title, description, priority, category)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
