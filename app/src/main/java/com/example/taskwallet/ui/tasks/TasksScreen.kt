package com.example.taskwallet.ui.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskwallet.data.Task
import com.example.taskwallet.ui.glassmorphism.GlassCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun TasksScreen(
    viewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val navigator = rememberListDetailPaneScaffoldNavigator<Task>()
    val scope = rememberCoroutineScope()

    NavigableListDetailPaneScaffold(
        navigator = navigator,
        listPane = {
            AnimatedPane {
                TaskListContent(
                    tasks = tasks,
                    onTaskClick = { task ->
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, task)
                        }
                    },
                    onAddTask = {
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, null)
                        }
                    },
                    onToggleCompletion = { viewModel.toggleTaskCompletion(it) }
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val selectedTask = navigator.currentDestination?.contentKey
                TaskDetailContent(
                    task = selectedTask,
                    onSave = { title, desc ->
                        scope.launch {
                            if (selectedTask == null) {
                                viewModel.addTask(title, desc)
                            } else {
                                viewModel.updateTask(selectedTask.copy(title = title, description = desc))
                            }
                            navigator.navigateBack()
                        }
                    },
                    onDelete = {
                        scope.launch {
                            if (selectedTask != null) {
                                viewModel.deleteTask(selectedTask)
                                navigator.navigateBack()
                            }
                        }
                    },
                    onBack = {
                        scope.launch {
                            navigator.navigateBack()
                        }
                    }
                )
            }
        }
    )
}

@Composable
fun TaskListContent(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    onAddTask: () -> Unit,
    onToggleCompletion: (Task) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Thinking",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
            color = Color.White
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                QuickAddCard(onClick = onAddTask)
            }
            items(tasks) { task ->
                TaskGridItemCard(
                    task = task,
                    onClick = { onTaskClick(task) },
                    onToggle = { onToggleCompletion(task) }
                )
            }
        }
    }
}

@Composable
fun QuickAddCard(onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Quick Add",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun TaskGridItemCard(
    task: Task,
    onClick: () -> Unit,
    onToggle: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = if (task.isCompleted) Color.White.copy(alpha = 0.3f) else Color(0xFFFF9500),
                    modifier = Modifier.size(16.dp)
                )
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.size(24.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color(0xFF34C759),
                        uncheckedColor = Color.White.copy(alpha = 0.3f)
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                color = if (task.isCompleted) Color.White.copy(alpha = 0.4f) else Color.White
            )
            if (task.description.isNotEmpty()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 2,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.4f)
                )
                Text(
                    text = if (task.isCompleted) "Done" else "Active",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (task.isCompleted) Color.White.copy(alpha = 0.4f) else Color(0xFF34C759),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TaskDetailContent(
    task: Task?,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    var title by remember(task) { mutableStateOf(task?.title ?: "") }
    var description by remember(task) { mutableStateOf(task?.description ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Row {
                if (task != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF453A))
                    }
                }
                IconButton(onClick = { if (title.isNotBlank()) onSave(title, description) }) {
                    Icon(Icons.Default.Check, contentDescription = "Save", tint = Color(0xFF34C759))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        TextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Task Title", style = MaterialTheme.typography.headlineSmall, color = Color.White.copy(alpha = 0.5f)) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(Modifier.height(8.dp))

        TextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("Notes", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}
