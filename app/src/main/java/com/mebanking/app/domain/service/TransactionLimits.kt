package com.mebanking.app.domain.service

/**
 * Global per-transaction monetary bounds enforced across transfers, deposits,
 * withdrawals, VNPay, bill payments, and all lifestyle service transactions.
 */
object TransactionLimits {
    const val MIN_AMOUNT_VND: Long = 2_000L
    const val MAX_AMOUNT_VND: Long = 500_000_000L

    fun rangeViolationMessage(
        amount: Long,
        label: String = "Số tiền giao dịch",
    ): String? = when {
        amount < MIN_AMOUNT_VND -> "$label tối thiểu 2.000 đ"
        amount > MAX_AMOUNT_VND -> "$label tối đa 500.000.000 đ"
        else -> null
    }
}
