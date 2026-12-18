package com.example.myapplication.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ExpenseUiState

@Composable
fun StatisticsScreen(
    state: ExpenseUiState,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        if (state.expenses.isEmpty()) {
            Text("Нет расходов", style = MaterialTheme.typography.bodyLarge)
        } else {
            val maxExpense = state.expenses.maxOfOrNull { it.amount } ?: 0
            val minExpense = state.expenses.minOfOrNull { it.amount } ?: 0
            val average = state.expenses.map { it.amount }.average()

            StatCard("Количество расходов", state.expenses.size.toString())
            StatCard("Общая сумма", "${state.total} руб.")
            StatCard("Максимальный расход", "$maxExpense руб.")
            StatCard("Минимальный расход", "$minExpense руб.")
            StatCard("Средний расход", "%.2f руб.".format(average))
        }

        Spacer(Modifier.weight(1f))

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Вернуться на главный экран")
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}