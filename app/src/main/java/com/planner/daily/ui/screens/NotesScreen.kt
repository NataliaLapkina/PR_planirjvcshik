package com.planner.daily.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.planner.daily.data.entity.NoteEntity
import com.planner.daily.ui.components.EmptyStateCard
import com.planner.daily.ui.components.SectionHeader
import com.planner.daily.ui.viewmodel.PlannerViewModel
import com.planner.daily.util.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(viewModel: PlannerViewModel) {
    val notes by viewModel.notes.collectAsState()

    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val sortedNotes = remember(notes) {
        notes.sortedByDescending { it.updatedAt }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingNote = NoteEntity(
                    title = "",
                    content = "",
                    dateEpochDay = DateUtils.todayEpochDay()
                )
            }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить запись")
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
            SectionHeader("Дневник", "Ваши заметки и мысли")

            Spacer(Modifier.height(16.dp))

            if (sortedNotes.isEmpty()) {
                EmptyStateCard("Записей пока нет. Нажмите +, чтобы создать первую.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(sortedNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { editingNote = note }
                        )
                    }
                }
            }
        }
    }

    editingNote?.let { note ->
        ModalBottomSheet(
            onDismissRequest = { editingNote = null },
            sheetState = sheetState
        ) {
            NoteEditorSheet(
                note = note,
                onSave = { updated ->
                    viewModel.saveNote(updated)
                    editingNote = null
                },
                onDelete = {
                    viewModel.deleteNote(note)
                    editingNote = null
                },
                onDismiss = { editingNote = null }
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onClick: () -> Unit
) {
    val dateFormat = remember {
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale("ru"))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = note.title.ifBlank { "Без названия" },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                note.mood?.let { mood ->
                    Text(
                        text = mood,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${DateUtils.formatDate(note.dateEpochDay)} • ${dateFormat.format(Date(note.updatedAt))}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NoteEditorSheet(
    note: NoteEntity,
    onSave: (NoteEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(note.id) { mutableStateOf(note.title) }
    var content by remember(note.id) { mutableStateOf(note.content) }
    var mood by remember(note.id) { mutableStateOf(note.mood ?: "") }
    var dateEpochDay by remember(note.id) { mutableStateOf(note.dateEpochDay) }

    val isNew = note.id == 0L
    val moodOptions = listOf("😊", "😐", "😢", "😤", "🤔", "😴")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isNew) "Новая запись" else "Редактировать запись",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Заголовок") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Текст") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 10
        )

        Text("Настроение", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            moodOptions.forEach { option ->
                FilterChip(
                    selected = mood == option,
                    onClick = { mood = if (mood == option) "" else option },
                    label = { Text(option) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Дата записи", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { dateEpochDay -= 1 }) { Text("−") }
                Text(
                    DateUtils.formatDate(dateEpochDay),
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = { dateEpochDay += 1 }) { Text("+") }
            }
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
                    onSave(
                        note.copy(
                            title = title.trim(),
                            content = content.trim(),
                            mood = mood.takeIf { it.isNotBlank() },
                            dateEpochDay = dateEpochDay
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                enabled = title.isNotBlank() || content.isNotBlank()
            ) {
                Text("Сохранить")
            }
        }
    }
}
