package com.example.myapplication.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.ExpenseUiState

@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    onAddExpense: (String, Int) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onDetails: (Long) -> Unit,
    onStatistics: () -> Unit,
    onLoad: () -> Unit,
    onFail: () -> Unit,
    onCancel: () -> Unit,
    onClearMessage: () -> Unit,
    onSearch: (String) -> Unit,
    onSort: (String) -> Unit,
    onReset: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Учёт расходов", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Button(onClick = onStatistics, modifier = Modifier.fillMaxWidth()) {
            Text("Статистика")
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLoad, enabled = !state.isLoading) { Text("Загрузить") }
            Button(onClick = onFail, enabled = !state.isLoading) { Text("Проверить ошибку") }
        }

        if (state.isLoading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(onClick = onCancel) { Text("Отмена") }
        }

        state.loadMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(message, modifier = Modifier.weight(1f))
                TextButton(onClick = onClearMessage) { Text("Очистить") }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { onSearch(it) },
            label = { Text("Поиск по названию") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onSort("default") }) { Text("По порядку") }
            Button(onClick = { onSort("asc") }) { Text("Сумма ↑") }
            Button(onClick = { onSort("desc") }) { Text("Сумма ↓") }
            Button(onClick = { onSort("name") }) { Text("А-Я") }
        }

        Spacer(Modifier.height(8.dp))

        Button(onClick = onReset) {
            Text("Сбросить поиск и сортировку")
        }

        Spacer(Modifier.height(8.dp))

        val filtered = state.expenses.filter {
            it.title.contains(state.searchQuery, ignoreCase = true)
        }

        val sorted = when (state.sortType) {
            "asc" -> filtered.sortedBy { it.amount }
            "desc" -> filtered.sortedByDescending { it.amount }
            "name" -> filtered.sortedBy { it.title }
            else -> filtered
        }

        Text("Найдено: ${sorted.size}")
        Text("Сумма: ${sorted.sumOf { it.amount }}")

        Spacer(Modifier.height(8.dp))

        if (sorted.isEmpty()) {
            Text("Расходы не найдены")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(sorted) { expense ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${expense.title} - ${expense.amount} руб.")
                            Row {
                                Button(onClick = { onDetails(expense.id) }) { Text("Подробнее") }
                                Spacer(Modifier.width(4.dp))
                                Button(onClick = { onDeleteExpense(expense.id) }) { Text("Удалить") }
                            }
                        }
                    }
                }
            }
        }
    }
}