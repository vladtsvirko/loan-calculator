package by.xy.calc.domain

import java.math.BigDecimal
import java.time.LocalDate

data class PaymentCalculationResponse(
    val paymentEntries: List<PaymentEntry>,
    val totalInterestPaid: BigDecimal,
    val totalAmountPaid: BigDecimal,
    val originalPrincipal: BigDecimal,
    val additionalPrincipalPayments: Map<Int, BigDecimal> = emptyMap()
)

data class PaymentEntry(
    val periodNumber: Int,
    val paymentDate: LocalDate,
    val principalBalance: BigDecimal,
    val interestRate: BigDecimal,
    val interestPayment: BigDecimal,
    val principalPayment: BigDecimal,
    val overpay: BigDecimal = BigDecimal.ZERO,
    val totalPayment: BigDecimal,
    val paymentReduced: BigDecimal = BigDecimal.ZERO,
    val isCustomPayment: Boolean = false,
    val isInterestOnly: Boolean = false
)
