package by.xy.calc.domain

import java.math.BigDecimal
import java.time.LocalDate

data class PaymentCalculationRequest(
    val principalAmount: BigDecimal,
    val interestRatePeriods: List<InterestRatePeriod>,
    val startDate: LocalDate,
    val paymentMethod: PaymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY,
    val additionalPrincipalPayments: Map<Int, BigDecimal> = emptyMap()
)

data class InterestRatePeriod(
    val periodNumber: Int,
    val interestRate: BigDecimal,
    val durationMonths: Int,
    val interestOnly: Boolean = false
)

enum class PaymentMethod {
    EQUAL_PRINCIPAL_PAY,
    ANNUITY
}
