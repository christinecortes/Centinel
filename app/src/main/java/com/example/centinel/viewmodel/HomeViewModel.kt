package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.model.TrendPeriod
import com.example.centinel.model.view.TransactionDetailsView
import com.example.centinel.pages.BalancePoint
import com.example.centinel.repository.interfaces.AuthRepository
import com.example.centinel.repository.interfaces.TransactionRepository
import com.example.centinel.repository.interfaces.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class HomeState(

    // Content state
    val netBalance: BigDecimal = BigDecimal.ZERO,
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpenses: BigDecimal = BigDecimal.ZERO,
    val trendPeriod: TrendPeriod = TrendPeriod.MONTHLY,
    val trendPoints: List<BalancePoint> = emptyList(),
    val recentTransactions: List<TransactionDetailsView> = emptyList(),

    // Process state
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private inline fun update(block: HomeState.() -> HomeState) {
        _state.update { it.block() }
    }

    init {
        observeRecentTransactions()
        observeTotals()
    }

    private fun observeTotals() {
        viewModelScope.launch {
            combine(
                transactionRepository.getTotalIncome(userId),
                transactionRepository.getTotalExpenses(userId),
                walletRepository.getTotalNetBalance(userId)
            ) { income, expenses, net ->
                Triple(income, expenses, net)
            }.collect { (income, expenses, net) ->
                update {
                    copy(
                        totalIncome = income,
                        totalExpenses = expenses,
                        netBalance = net
                    )
                }
            }
        }
    }

    private fun observeRecentTransactions() {
        viewModelScope.launch {
            transactionRepository
                .getAllTransactionDetails(userId)
                .collect { list ->
                    update {
                        copy(recentTransactions = list.take(5))
                    }
                }
        }
    }

    fun onTrendPeriodChange(period: TrendPeriod) {
        update { copy(trendPeriod = period) }
        computeTrend()
    }

    private fun computeTrend() {
        viewModelScope.launch {
            val transactions =
                transactionRepository.getAllTransactionDetails(userId).first()

            val grouped = transactions.groupBy {
                when (_state.value.trendPeriod) {
                    TrendPeriod.MONTHLY -> it.dateTime.month
                    TrendPeriod.WEEKLY -> it.dateTime.dayOfWeek
                    TrendPeriod.YEARLY -> it.dateTime.year
                }
            }

            val points = grouped.map { (key, txs) ->
                BalancePoint(
                    label = key.toString().take(3),
                    balance = txs.fold(BigDecimal.ZERO) { acc, tx ->
                        when (tx.transactionType.name) {
                            "INCOME" -> acc + tx.amount
                            "EXPENSE" -> acc - tx.amount
                            else -> acc
                        }
                    }.toFloat()
                )
            }

            update { copy(trendPoints = points) }
        }
    }
}