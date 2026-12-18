package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.loadDemo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Greeting("Android")
    }
}

class ExpenseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    private var nextId = 1L
    private var loadJob: Job? = null

    fun addExpense(title: String, amount: Int) {
        _uiState.update { state ->
            state.copy(expenses = state.expenses + Expense(nextId++, title, amount))
        }
    }

    fun deleteExpense(id: Long) {
        _uiState.update { state ->
            state.copy(expenses = state.expenses.filter { it.id != id })
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(searchQuery = query)
        }
    }

    fun updateSortType(type: String) {
        _uiState.update { state ->
            state.copy(sortType = type)
        }
    }

    fun resetSearchAndSort() {
        _uiState.update { state ->
            state.copy(searchQuery = "", sortType = "default")
        }
    }

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadMessage = null) }
            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) -> Expense(nextId++, title, amount) }
                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses + added,
                        loadMessage = "Загружено записей: ${added.size}"
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(loadMessage = "Отменено") }
                throw e
            } catch (e: IOException) {
                _uiState.update { it.copy(loadMessage = "Ошибка загрузки") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearMessage() {
        _uiState.update { it.copy(loadMessage = null) }
    }
}