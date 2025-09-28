package by.xy.calc.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDate

data class PaymentCalculationResponseDto(
    val paymentEntries: List<PaymentEntryDto>,
    val totalInterestPaid: BigDecimal,
    val totalAmountPaid: BigDecimal,
    val originalPrincipal: BigDecimal,
    val additionalPrincipalPayments: List<AdditionalPrincipalPaymentDto> = emptyList()
)

data class PaymentEntryDto(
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
