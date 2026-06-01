package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.usecase.GetSpendingByCategoryUseCase
import com.efoy.money.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.efoy.money.domain.usecase.*
import com.efoy.money.data.local.dao.CategorySpending
import java.util.*

data class ReportsState(
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val spendingByCategory: List<CategorySpending> = emptyList(),
    
    // Advanced Analytics
    val yearlyReport: YearlyReport? = null,
    val insights: List<FinancialInsight> = emptyList(),
    val intensityData: List<Float> = emptyList(),
    val prevMonthIncome: Double = 0.0,
    val prevMonthExpense: Double = 0.0,
    
    // Gamification
    val gamification: GamificationData? = null,
    
    val isLoading: Boolean = false,
    val selectedTab: Int = 0
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getYearlyReportUseCase: GetYearlyReportUseCase,
    private val getFinancialInsightsUseCase: GetFinancialInsightsUseCase,
    private val getGamificationStatsUseCase: GetGamificationStatsUseCase,
    private val repository: com.efoy.money.domain.repository.FinanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsState())
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    
    init {
        loadReports()
    }

    private fun loadReports() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        
        // Previous Month Range
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val prevStart = cal.timeInMillis
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        val prevEnd = cal.timeInMillis

        viewModelScope.launch {
            combine(
                getTransactionsUseCase(),
                getYearlyReportUseCase(currentYear),
                getFinancialInsightsUseCase(),
                getGamificationStatsUseCase(),
                _searchQuery
            ) { transactions, yearly, insights, gamification, query ->
                
                val filtered = if (query.isEmpty()) transactions else {
                    transactions.filter { it.title.contains(query, ignoreCase = true) }
                }

                val income = transactions.filter { it.isIncome }.sumOf { it.amount }
                val expense = transactions.filter { !it.isIncome }.sumOf { it.amount }
                
                // Calculate Spending by Category
                val spendingByCategory = transactions
                    .filter { !it.isIncome }
                    .groupBy { it.category }
                    .map { (cat, list) -> CategorySpending(cat, list.sumOf { it.amount }) }
                
                // Mock intensity data for now (could be calculated from transaction density)
                val intensity = List(31) { (0..10).random() / 10f }

                _state.value.copy(
                    transactions = transactions,
                    filteredTransactions = filtered,
                    totalIncome = income,
                    totalExpense = expense,
                    spendingByCategory = spendingByCategory,
                    yearlyReport = yearly,
                    insights = insights,
                    gamification = gamification,
                    intensityData = intensity,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun onTabSelected(index: Int) {
        _state.value = _state.value.copy(selectedTab = index)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
