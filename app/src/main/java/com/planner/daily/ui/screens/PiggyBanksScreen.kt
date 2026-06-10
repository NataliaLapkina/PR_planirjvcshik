package com.planner.daily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.planner.daily.data.entity.PiggyBankEntity
import com.planner.daily.ui.components.ColorPicker
import com.planner.daily.ui.components.EmptyStateCard
import com.planner.daily.ui.components.IconPicker
import com.planner.daily.ui.components.SectionHeader
import com.planner.daily.ui.theme.CategoryPalette
import com.planner.daily.ui.viewmodel.PlannerViewModel
import com.planner.daily.util.IconUtils
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PiggyBanksScreen(viewModel: PlannerViewModel) {
    val piggyBanks by viewModel.piggyBanks.collectAsState()

    var editingBank by remember { mutableStateOf<PiggyBankEntity?>(null) }
    var depositingBank by remember { mutableStateOf<PiggyBankEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val sortedBanks = remember(piggyBanks) {
        piggyBanks.sortedBy { it.sortOrder }
    }
    val moneyFormat = remember { DecimalFormat("#,##0.##") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingBank = PiggyBankEntity(
                    name = "",
                    targetAmount = 0.0,
                    colorArgb = CategoryPalette.first(),
                    iconName = "savings"
                )
            }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить копилку")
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
            SectionHeader("Копилки", "Копите на свои цели")

            Spacer(Modifier.height(16.dp))

            if (sortedBanks.isEmpty()) {
                EmptyStateCard("Копилок пока нет. Нажмите +, чтобы создать первую.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(sortedBanks, key = { it.id }) { bank ->
                        PiggyBankCard(
                            bank = bank,
                            moneyFormat = moneyFormat,
                            onClick = { editingBank = bank },
                            onDeposit = { depositingBank = bank }
                        )
                    }
                }
            }
        }
    }

    editingBank?.let { bank ->
        ModalBottomSheet(
            onDismissRequest = { editingBank = null },
            sheetState = sheetState
        ) {
            PiggyBankEditorSheet(
                bank = bank,
                onSave = { updated ->
                    viewModel.savePiggyBank(updated)
                    editingBank = null
                },
                onDelete = {
                    viewModel.deletePiggyBank(bank)
                    editingBank = null
                },
                onDismiss = { editingBank = null }
            )
        }
    }

    depositingBank?.let { bank ->
        DepositDialog(
            bankName = bank.name,
            onDismiss = { depositingBank = null },
            onConfirm = { amount ->
                viewModel.addToPiggyBank(bank.id, amount)
                depositingBank = null
            }
        )
    }
}

@Composable
private fun PiggyBankCard(
    bank: PiggyBankEntity,
    moneyFormat: DecimalFormat,
    onClick: () -> Unit,
    onDeposit: () -> Unit
) {
    val progress = if (bank.targetAmount > 0) {
        (bank.currentAmount / bank.targetAmount).coerceIn(0.0, 1.0)
    } else 0.0
    val isComplete = bank.targetAmount > 0 && bank.currentAmount >= bank.targetAmount
    val bankColor = Color(bank.colorArgb)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bankColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        IconUtils.iconFor(bank.iconName),
                        contentDescription = null,
                        tint = bankColor
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        bank.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (bank.description.isNotBlank()) {
                        Text(
                            bank.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                if (isComplete) {
                    Text(
                        "Цель достигнута!",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = bankColor,
                trackColor = bankColor.copy(alpha = 0.2f)
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${moneyFormat.format(bank.currentAmount)} / ${moneyFormat.format(bank.targetAmount)} ₽",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = bankColor
                )
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onDeposit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Пополнить")
            }
        }
    }
}

@Composable
private fun PiggyBankEditorSheet(
    bank: PiggyBankEntity,
    onSave: (PiggyBankEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(bank.id) { mutableStateOf(bank.name) }
    var targetText by remember(bank.id) {
        mutableStateOf(if (bank.targetAmount > 0) bank.targetAmount.toString() else "")
    }
    var description by remember(bank.id) { mutableStateOf(bank.description) }
    var colorArgb by remember(bank.id) { mutableStateOf(bank.colorArgb) }
    var iconName by remember(bank.id) { mutableStateOf(bank.iconName) }

    val isNew = bank.id == 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isNew) "Новая копилка" else "Редактировать копилку",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = targetText,
            onValueChange = { targetText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.replace(',', '.') },
            label = { Text("Целевая сумма (₽)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3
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
                    val target = targetText.toDoubleOrNull() ?: return@Button
                    if (name.isBlank() || target <= 0) return@Button
                    onSave(
                        bank.copy(
                            name = name.trim(),
                            targetAmount = target,
                            description = description.trim(),
                            colorArgb = colorArgb,
                            iconName = iconName
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                enabled = name.isNotBlank() && (targetText.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Сохранить")
            }
        }
    }
}

@Composable
private fun DepositDialog(
    bankName: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пополнить копилку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("«$bankName»", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.replace(',', '.')
                    },
                    label = { Text("Сумма (₽)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: return@TextButton
                    if (amount > 0) onConfirm(amount)
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Пополнить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
