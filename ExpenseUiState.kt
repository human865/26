package com.example.myapplication

data class Expense(
    val id: Long,
    val title: String,
    val amount: Int
)

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null,
    val searchQuery: String = "",
    val sortType: String = "default"
) {
    val total: Int get() = expenses.sumOf { it.amount }
}
