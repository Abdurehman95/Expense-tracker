package com.efoy.money.domain.usecase

import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetSpendingByCategoryUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<Map<String, Double>> {
        return repository.getAllTransactions().map { transactions ->
            transactions
                .filter { !it.isIncome }
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }
    }
}
