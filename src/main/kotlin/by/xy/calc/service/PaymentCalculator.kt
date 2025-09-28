package by.xy.calc.service

import by.xy.calc.domain.InterestRatePeriod
import by.xy.calc.domain.PaymentEntry
import by.xy.calc.domain.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Interface for different payment calculation strategies.
 * Allows for extensible payment method implementations.
 */
interface PaymentCalculator {
    
    /**
     * Calculates payment entries for the given parameters.
     * 
     * @param principalAmount The original loan amount
     * @param interestRatePeriods List of interest rate periods with their durations
     * @param startDate The loan start date
     * @param additionalPrincipalPayments Map of period number to additional principal payment amount
     * @return List of payment entries for the loan
     */
    fun calculatePayments(
        principalAmount: BigDecimal,
        interestRatePeriods: List<InterestRatePeriod>,
        startDate: LocalDate,
        additionalPrincipalPayments: Map<Int, BigDecimal>
    ): List<PaymentEntry>
    
    /**
     * Returns the payment method this calculator handles.
     */
    fun getPaymentMethod(): PaymentMethod
}
