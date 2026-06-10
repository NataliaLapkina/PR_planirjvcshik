package com.planner.daily.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.planner.daily.data.entity.CategoryEntity
import com.planner.daily.data.entity.TaskEntity
import com.planner.daily.ui.components.CategoryChip
import com.planner.daily.ui.components.EmptyStateCard
import com.planner.daily.ui.components.SectionHeader
import com.planner.daily.ui.viewmodel.PlannerViewModel
import com.planner.daily.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: PlannerViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.tasksForSelectedDate.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingTask = TaskEntity(
                    title = "",
                    dateEpochDay = selectedDate
                )
            }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            SectionHeader("Задачи", DateUtils.formatDate(selectedDate))

            Spacer(Modifier.height(12.dp))
            DateSelector(
                selectedDate = selectedDate,
                onPrevious = { viewModel.selectDate(selectedDate - 1) },
                onNext = { viewModel.selectDate(selectedDate + 1) },
                onToday = { viewModel.selectDate(DateUtils.todayEpochDay()) }
            )

            Spacer(Modifier.height(16.dp))

            if (tasks.isEmpty()) {
                EmptyStateCard("На этот день задач нет. Нажмите +, чтобы добавить.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val category = categories.find { it.id == task.categoryId }
                        TaskCard(
                            task = task,
                            category = category,
                            onToggleComplete = { viewModel.toggleTaskComplete(task) },
                            onClick = { editingTask = task }
                        )
                    }
                }
            }
        }
    }

    editingTask?.let { task ->
        ModalBottomSheet(
            onDismissRequest = { editingTask = null },
            sheetState = sheetState
        ) {
            TaskEditorSheet(
                task = task,
                categories = categories,
                onSave = { updated ->
                    viewModel.saveTask(updated)
                    editingTask = null
                },
                onDelete = {
                    viewModel.deleteTask(task)
                    editingTask = null
                },
                onDismiss = { editingTask = null }
            )
        }
    }
}

@Composable
private fun DateSelector(
    selectedDate: Long,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    val isToday = selectedDate == DateUtils.todayEpochDay()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Предыдущий день")
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                DateUtils.formatDate(selectedDate),
                style = MaterialTheme.typography.titleMedium
            )
            if (!isToday) {
                TextButton(onClick = onToday) {
                    Text("Сегодня")
                }
            }
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Следующий день")
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    category: CategoryEntity?,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    task.timeMinutes?.let { minutes ->
                        Text(
                            DateUtils.formatTime(minutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (task.reminderEnabled) {
                        Text(
                            "Напоминание",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    category?.let { CategoryChip(it.name, it.colorArgb) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorSheet(
    task: TaskEntity,
    categories: List<CategoryEntity>,
    onSave: (TaskEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(task.id) { mutableStateOf(task.title) }
    var description by remember(task.id) { mutableStateOf(task.description) }
    var timeText by remember(task.id) {
        mutableStateOf(task.timeMinutes?.let { DateUtils.formatTime(it) } ?: "")
    }
    var categoryId by remember(task.id) { mutableStateOf(task.categoryId) }
    var reminderEnabled by remember(task.id) { mutableStateOf(task.reminderEnabled) }
    var expanded by remember { mutableStateOf(false) }

    val selectedCategory = categories.find { it.id == categoryId }
    val isNew = task.id == 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isNew) "Новая задача" else "Редактировать задачу",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4
        )

        OutlinedTextField(
            value = timeText,
            onValueChange = { timeText = it },
            label = { Text("Время (ЧЧ:ММ)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("09:30") }
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedCategory?.name ?: "Без категории",
                onValueChange = {},
                readOnly = true,
                label = { Text("Категория") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Без категории") },
                    onClick = {
                        categoryId = null
                        expanded = false
                    }
                )
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            categoryId = category.id
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Напоминание", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = reminderEnabled,
                onCheckedChange = { reminderEnabled = it }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isNew) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Удалить")
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text("Отмена")
            }
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val timeMinutes = timeText.trim().takeIf { it.isNotEmpty() }
                        ?.let { DateUtils.parseTime(it) }
                    onSave(
                        task.copy(
                            title = title.trim(),
                            description = description.trim(),
                            timeMinutes = timeMinutes,
                            categoryId = categoryId,
                            reminderEnabled = reminderEnabled
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                enabled = title.isNotBlank()
            ) {
                Text("Сохранить")
            }
        }
    }
}
