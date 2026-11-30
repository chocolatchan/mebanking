package com.mebanking.app.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.MortgageAccountDetails
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.AccountService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionLimits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountDetailUiState(
    val isLoading: Boolean = true,
    val account: Account? = null,
    val userSession: UserSession? = null,
    val mortgageDetails: MortgageAccountDetails? = null,
    val savingProfit: Long? = null,
    val formulaNotice: String? = null,
    val errorMessage: String? = null,
    val rateNotice: String? = null,
    val minPerTxLimit: Long = TransactionLimits.MIN_AMOUNT_VND,
    val dailyLimit: Long = TransactionLimits.MAX_AMOUNT_VND,
    val singleLimit: Long = TransactionLimits.MAX_AMOUNT_VND,
    val atmLimit: Long = 50_000_000L,
    val usedDailyAmount: Long = 0L,
    val usedAtmToday: Long = 0L,
    val holdBalance: Long = 0L,
    val branchName: String = "Chi nhánh TP. Hồ Chí Minh",
    val openDate: String = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")).format(Date()),
    val currency: String = "VND (Đồng Việt Nam)",
    val authMethod: String = "Smart OTP & Sinh trắc học",
    val isOttEnabled: Boolean = true,
    val isBiometricEnabled: Boolean = true,
) {
    val remainingDailyAmount: Long
        get() = (dailyLimit - usedDailyAmount).coerceAtLeast(0L)

    val dailyUsageProgress: Float
        get() = if (dailyLimit <= 0L) 0f else (usedDailyAmount.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)
}

/**
 * State holder for a single account detail screen.
 *
 * Mortgage schedule fields come straight from the persisted account. Saving
 * profit is requested from [AccountService] but remains blocked while the
 * formula is unapproved, so the UI only ever shows the blocked notice instead
 * of a locally invented calculation.
 */
class AccountDetailViewModel(
    private val accountService: AccountService,
    private val sessionManager: SessionManager,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountDetailUiState())
    val uiState: StateFlow<AccountDetailUiState> = _uiState.asStateFlow()

    private var usageObserverJob: Job? = null

    fun load(accountId: Long) {
        usageObserverJob?.cancel()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    formulaNotice = null,
                    usedDailyAmount = 0L,
                    usedAtmToday = 0L,
                )
            }
            val session = sessionManager.currentSession
            if (session == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
                }
                return@launch
            }

            if (accountId <= 0L) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        account = null,
                        userSession = session,
                        errorMessage = null,
                    )
                }
                return@launch
            }

            try {
                accountService.getAccountById(accountId, session)
                    .onSuccess { account ->
                        val mortgage = if (account.accountType == AccountType.MORTGAGE) {
                            accountService.getMortgageDetails(accountId, session).getOrNull()
                        } else {
                            null
                        }
                        val limits = resolveLimitsForAccount(account)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                account = account,
                                userSession = session,
                                mortgageDetails = mortgage,
                                minPerTxLimit = limits.minPerTx,
                                dailyLimit = limits.dailyLimit,
                                singleLimit = limits.singleLimit,
                                atmLimit = limits.atmLimit,
                                errorMessage = null,
                            )
                        }
                        observeDailyUsage(accountId)
                        loadSavingProfit(accountId, account, session)
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                account = null,
                                errorMessage = throwable.toDomainError().message ?: "Không tải được tài khoản",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toDomainError().message ?: "Không tải được tài khoản",
                    )
                }
            }
        }
    }

    private suspend fun loadSavingProfit(
        accountId: Long,
        account: Account,
        session: UserSession,
    ) {
        if (account.accountType != AccountType.SAVING) return
        try {
            accountService.calculateMonthlySavingProfit(accountId, session)
                .onSuccess { profit ->
                    _uiState.update { it.copy(savingProfit = profit, formulaNotice = null) }
                }
                .onFailure { throwable ->
                    val error = throwable.toDomainError()
                    _uiState.update {
                        it.copy(
                            savingProfit = null,
                            formulaNotice = if (error is DomainError.UnapprovedFormula) {
                                error.message
                            } else {
                                error.message ?: "Không thể tính lợi nhuận tiết kiệm"
                            },
                        )
                    }
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(formulaNotice = e.toDomainError().message)
            }
        }
    }

    fun toggleOtt() {
        _uiState.update { it.copy(isOttEnabled = !it.isOttEnabled) }
    }

    fun toggleBiometric() {
        _uiState.update { it.copy(isBiometricEnabled = !it.isBiometricEnabled) }
    }

    fun updateInterestRate(accountId: Long, rawRate: String) {
        val session = sessionManager.currentSession
        if (session?.role != Role.OFFICER) {
            _uiState.update { it.copy(rateNotice = "Chỉ cán bộ ngân hàng mới có quyền điều chỉnh lãi suất") }
            return
        }
        val parsedRate = rawRate.trim().replace(',', '.').toDoubleOrNull()
        if (parsedRate == null || parsedRate.isNaN() || parsedRate.isInfinite()) {
            _uiState.update { it.copy(rateNotice = "Lãi suất không hợp lệ (ví dụ: 5.8)") }
            return
        }
        viewModelScope.launch {
            accountService.modifySavingInterestRate(accountId, parsedRate, session)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            account = updated,
                            rateNotice = "Đã cập nhật lãi suất thành ${updated.interestRate}%/năm",
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(rateNotice = throwable.toDomainError().message ?: "Không thể điều chỉnh lãi suất")
                    }
                }
        }
    }

    private fun observeDailyUsage(accountId: Long) {
        val repo = transactionRepository ?: return
        usageObserverJob?.cancel()
        usageObserverJob = viewModelScope.launch {
            repo.getTransactionsForAccount(accountId).collect { transactions ->
                val dayStart = startOfTodayMillis()
                val usage = computeDailyUsage(
                    accountId = accountId,
                    transactions = transactions,
                    startOfTodayMillis = dayStart,
                )
                _uiState.update { state ->
                    state.copy(
                        usedDailyAmount = usage.totalOutflow,
                        usedAtmToday = usage.atmWithdrawal,
                    )
                }
            }
        }
    }

    private data class ResolvedLimits(
        val minPerTx: Long,
        val dailyLimit: Long,
        val singleLimit: Long,
        val atmLimit: Long,
    )

    private data class DailyUsageSummary(
        val totalOutflow: Long,
        val atmWithdrawal: Long,
    )

    private fun resolveLimitsForAccount(account: Account): ResolvedLimits {
        val isActive = account.status.isBlank() ||
            account.status.equals("ACTIVE", ignoreCase = true) ||
            account.status.equals("Đang hoạt động", ignoreCase = true)
        if (!isActive) {
            return ResolvedLimits(
                minPerTx = 0L,
                dailyLimit = 0L,
                singleLimit = 0L,
                atmLimit = 0L,
            )
        }
        val atm = if (account.accountType == AccountType.CHECKING) 50_000_000L else 0L
        return ResolvedLimits(
            minPerTx = TransactionLimits.MIN_AMOUNT_VND,
            dailyLimit = TransactionLimits.MAX_AMOUNT_VND,
            singleLimit = TransactionLimits.MAX_AMOUNT_VND,
            atmLimit = atm,
        )
    }

    private fun computeDailyUsage(
        accountId: Long,
        transactions: List<TransactionEntity>,
        startOfTodayMillis: Long,
    ): DailyUsageSummary {
        var outflow = 0L
        var atm = 0L
        for (tx in transactions) {
            if (tx.fromAccountId != accountId) continue
            if (tx.status != TransactionStatus.SUCCESS) continue
            if (tx.timestamp < startOfTodayMillis) continue
            if (tx.type == TransactionType.DEPOSIT) continue
            outflow += tx.amount
            if (tx.type == TransactionType.WITHDRAWAL) {
                atm += tx.amount
            }
        }
        return DailyUsageSummary(totalOutflow = outflow, atmWithdrawal = atm)
    }

    private fun startOfTodayMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
