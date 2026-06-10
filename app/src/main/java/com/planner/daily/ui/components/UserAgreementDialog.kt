package com.planner.daily.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun UserAgreementDialog(onAccept: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Пользовательское соглашение", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(
                    "Добро пожаловать в «Планировщик»!\n\n" +
                    "1. Приложение предназначено для личного планирования. Данные хранятся локально.\n\n" +
                    "2. Мы не собираем и не передаём персональные данные третьим лицам.\n\n" +
                    "3. Приложение предоставляется «как есть». Делайте резервные копии.\n\n" +
                    "4. Копилки носят информационный характер и не являются банковским сервисом.\n\n" +
                    "Нажимая «Принимаю», вы соглашаетесь с условиями.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = { Button(onClick = onAccept) { Text("Принимаю") } },
        dismissButton = { TextButton(onClick = onDecline) { Text("Отклонить") } }
    )
}
