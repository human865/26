package com.example.myapplication.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.DetailsScreen
import com.example.myapplication.ExpenseViewModel

@Composable
fun AppNavigation(vm: ExpenseViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            ExpenseScreen(
                state = state,
                onAddExpense = { title, amount -> vm.addExpense(title, amount) },
                onDeleteExpense = { id -> vm.deleteExpense(id) },
                onDetails = { id -> navController.navigate("details/$id") },
                onStatistics = { navController.navigate("statistics") },
                onLoad = { vm.loadExpenses(false) },
                onFail = { vm.loadExpenses(true) },
                onCancel = vm::cancelLoad,
                onClearMessage = vm::clearMessage,
                onSearch = { vm.updateSearchQuery(it) },
                onSort = { vm.updateSortType(it) },
                onReset = { vm.resetSearchAndSort() }
            )
        }

        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            val expense = state.expenses.find { it.id == id }
            DetailsScreen(
                expense = expense,
                onBack = { navController.popBackStack() },
                onDelete = {
                    expense?.let { vm.deleteExpense(it.id) }
                    navController.popBackStack()
                }
            )
        }

        composable("statistics") {
            StatisticsScreen(
                state = state,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
