package com.planner.daily.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.planner.daily.data.AppThemeMode
import com.planner.daily.data.entity.CategoryEntity
import com.planner.daily.ui.components.ColorPicker
import com.planner.daily.ui.components.IconPicker
import com.planner.daily.ui.components.SectionHeader
import com.planner.daily.ui.theme.CategoryPalette
import com.planner.daily.ui.viewmodel.PlannerViewModel
import com.planner.daily.util.IconUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: PlannerViewModel) {
    val themeMode by viewModel.themeMode.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val context = LocalContext.current

    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.shareExport.collect { intent ->
            context.startActivity(Intent.createChooser(intent, "Экспорт данных"))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            SectionHeader("Настройки", "Персонализация и данные")
        }

        item {
            ThemeSection(
                selected = themeMode,
                onSelect = viewModel::setThemeMode
            )
        }

        item {
            ExportSection(onExport = viewModel::exportData)
        }

        item {
            WidgetInfoSection()
        }

        item {
            CategoriesSection(
                categories = categories,
                onAdd = {
                    editingCategory = CategoryEntity(
                        name = "",
                        colorArgb = CategoryPalette.first(),
                        iconName = "label"
                    )
                },
                onEdit = { editingCategory = it },
                onDelete = viewModel::deleteCategory
            )
        }
    }

    editingCategory?.let { category ->
        ModalBottomSheet(
            onDismissRequest = { editingCategory = null },
            sheetState = sheetState
        ) {
            CategoryEditorSheet(
                category = category,
                onSave = { updated ->
                    viewModel.saveCategory(updated)
                    editingCategory = null
                },
                onDelete = {
                    viewModel.deleteCategory(category)
                    editingCategory = null
                },
                onDismiss = { editingCategory = null }
            )
        }
    }
}

@Composable
private fun ThemeSection(
    selected: AppThemeMode,
    onSelect: (AppThemeMode) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Тема оформления", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selected == AppThemeMode.LIGHT,
                    onClick = { onSelect(AppThemeMode.LIGHT) },
                    label = { Text("Светлая") }
                )
                FilterChip(
                    selected = selected == AppThemeMode.DARK,
                    onClick = { onSelect(AppThemeMode.DARK) },
                    label = { Text("Тёмная") }
                )
            }
        }
    }
}

@Composable
private fun ExportSection(onExport: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Экспорт данных", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Сохраните все задачи, заметки и копилки в JSON-файл.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Экспортировать")
            }
        }
    }
}

@Composable
private fun WidgetInfoSection() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.Widgets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Column {
                Text("Виджет задач", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Добавьте виджет «Задачи на сегодня» на главный экран: долгое нажатие на рабочий стол → Виджеты → Планировщик. Виджет показывает до 3 активных задач на сегодня.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoriesSection(
    categories: List<CategoryEntity>,
    onAdd: () -> Unit,
    onEdit: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Категории", style = MaterialTheme.typography.titleMedium)
            FilledTonalIconButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Добавить категорию")
            }
        }

        if (categories.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    "Категорий пока нет. Добавьте первую для группировки задач.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            categories.forEach { category ->
                CategoryRow(
                    category = category,
                    onClick = { onEdit(category) },
                    onDelete = { onDelete(category) }
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(
    category: CategoryEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                IconUtils.iconFor(category.iconName),
                contentDescription = null,
                tint = Color(category.colorArgb),
                modifier = Modifier.size(28.dp)
            )
            Text(
                category.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CategoryEditorSheet(
    category: CategoryEntity,
    onSave: (CategoryEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(category.id) { mutableStateOf(category.name) }
    var colorArgb by remember(category.id) { mutableStateOf(category.colorArgb) }
    var iconName by remember(category.id) { mutableStateOf(category.iconName) }

    val isNew = category.id == 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isNew) "Новая категория" else "Редактировать категорию",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("Цвет", style = MaterialTheme.typography.labelLarge)
        ColorPicker(selectedColor = colorArgb, onColorSelected = { colorArgb = it })

        Text("Иконка", style = MaterialTheme.typography.labelLarge)
        IconPicker(selectedIcon = iconName, onIconSelected = { iconName = it })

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
                    if (name.isBlank()) return@Button
                    onSave(
                        category.copy(
                            name = name.trim(),
                            colorArgb = colorArgb,
                            iconName = iconName
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                enabled = name.isNotBlank()
            ) {
                Text("Сохранить")
            }
        }
    }
}
