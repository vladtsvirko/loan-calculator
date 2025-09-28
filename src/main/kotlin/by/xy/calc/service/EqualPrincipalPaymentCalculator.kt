package by.xy.calc.service

import by.xy.calc.domain.InterestRatePeriod
import by.xy.calc.domain.PaymentEntry
import by.xy.calc.domain.PaymentEntryBuilder
import by.xy.calc.domain.PaymentMethod
import by.xy.calc.util.InterestCalculationUtil
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * Calculator for Equal Principal Payment method.
 * Each payment has the same principal amount, with varying interest based on remaining balance.
 */
@Component
class EqualPrincipalPaymentCalculator : PaymentCalculator {
    
    override fun calculatePayments(
        principalAmount: BigDecimal,
        interestRatePeriods: List<InterestRatePeriod>,
        startDate: LocalDate,
        additionalPrincipalPayments: Map<Int, BigDecimal>
    ): List<PaymentEntry> {
        val paymentEntries = mutableListOf<PaymentEntry>()
        var currentDate = startDate
        var remainingPrincipal = principalAmount
        var principalWithoutOverpayments = principalAmount  // Track principal balance without overpayments
        var periodNumber = 1
        var cumulativeInterestSavings = BigDecimal.ZERO  // Track cumulative interest savings
        
        // Calculate first month interest reduction once
        val firstMonthInterestReduction = InterestCalculationUtil.calculateInterestReduction(
            principalAmount,
            interestRatePeriods.first().interestRate,
            startDate,
            true
        )
        
        // Calculate total term months from interest rate periods (excluding interest-only periods)
        val totalPrincipalTermMonths = interestRatePeriods
            .filter { !it.interestOnly }
            .sumOf { it.durationMonths }
        
        // We'll calculate equal principal payment dynamically as overpayments reduce the balance
        
        for (ratePeriod in interestRatePeriods) {
            val monthlyRate = ratePeriod.interestRate.divide(
                BigDecimal.valueOf(12), 
                8, 
                RoundingMode.HALF_UP
            )
            
            for (month in 1..ratePeriod.durationMonths) {
                // Calculate interest payment based on remaining principal
                val monthlyInterest = remainingPrincipal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP)
                val interestPayment = if (periodNumber == 1 && month == 1) {
                    monthlyInterest.subtract(firstMonthInterestReduction)
                } else {
                    monthlyInterest
                }
                
                // Handle interest-only periods
                val principalPayment = if (ratePeriod.interestOnly) {
                    BigDecimal.ZERO
                } else {
                    // Calculate remaining principal payment months from this point forward
                    val remainingPrincipalPaymentMonths = calculateRemainingPrincipalPaymentMonths(
                        ratePeriod, month, interestRatePeriods
                    )
                    
                    if (remainingPrincipalPaymentMonths <= 0) {
                        BigDecimal.ZERO
                    } else if (remainingPrincipalPaymentMonths == 1) {
                        // Last principal payment - use remaining principal to avoid rounding errors
                        remainingPrincipal
                    } else {
                        // Equal principal payment = remaining principal / remaining months
                        remainingPrincipal.divide(
                            BigDecimal.valueOf(remainingPrincipalPaymentMonths.toLong()),
                            2,
                            RoundingMode.HALF_UP
                        )
                    }
                }
                
                // Get additional principal payment for this period
                val additionalPrincipal = additionalPrincipalPayments[periodNumber] ?: BigDecimal.ZERO
                
                // Calculate interest savings by comparing principal balances with and without overpayments
                // Interest savings = Interest on principal without overpayments - Interest on principal with overpayments
                val interestWithoutOverpayments = if (periodNumber == 1 && month == 1) {
                    val monthlyInterest = principalWithoutOverpayments.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP)
                    monthlyInterest.subtract(firstMonthInterestReduction)
                } else {
                    principalWithoutOverpayments.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP)
                }
                
                val periodInterestSavings = interestWithoutOverpayments.subtract(interestPayment)
                cumulativeInterestSavings = cumulativeInterestSavings.add(periodInterestSavings)
                
                // Calculate total payment
                val totalPayment = if (ratePeriod.interestOnly) {
                    interestPayment.add(additionalPrincipal)
                } else {
                    principalPayment.add(interestPayment).add(additionalPrincipal)
                }
                
                // Create payment entry
                val paymentEntry = PaymentEntryBuilder()
                    .periodNumber(periodNumber)
                    .paymentDate(currentDate)
                    .principalBalance(remainingPrincipal)
                    .interestRate(ratePeriod.interestRate)
                    .interestPayment(interestPayment)
                    .principalPayment(principalPayment)
                    .overpay(additionalPrincipal)
                    .totalPayment(totalPayment)
                    .paymentReduced(cumulativeInterestSavings)
                    .isInterestOnly(ratePeriod.interestOnly)
                    .build()
                
                paymentEntries.add(paymentEntry)
                
                // Update remaining principal
                // Always reduce principal by additional payments (overpayments), regardless of period type
                if (!ratePeriod.interestOnly) {
                    // Update principal without overpayments FIRST (only subtract regular principal payment)
                    principalWithoutOverpayments = principalWithoutOverpayments.subtract(principalPayment)
                    // Then update actual remaining principal (subtract both regular and additional payments)
                    remainingPrincipal = remainingPrincipal.subtract(principalPayment).subtract(additionalPrincipal)
                } else {
                    // For interest-only periods, still reduce principal by additional payments
                    remainingPrincipal = remainingPrincipal.subtract(additionalPrincipal)
                    // Principal without overpayments stays the same during interest-only periods
                }
                
                // Move to next month and set to last day of that month
                val nextMonth = currentDate.plusMonths(1)
                currentDate = nextMonth.withDayOfMonth(nextMonth.lengthOfMonth())
                periodNumber++
                
                // Stop if principal is fully paid
                if (remainingPrincipal <= BigDecimal.ZERO) {
                    break
                }
            }
        }
        
        return paymentEntries
    }
    
    /**
     * Calculates the number of remaining principal payment months from the current point forward.
     */
    private fun calculateRemainingPrincipalPaymentMonths(
        currentPeriod: InterestRatePeriod,
        currentMonth: Int,
        allPeriods: List<InterestRatePeriod>
    ): Int {
        var remainingMonths = 0
        
        for (period in allPeriods) {
            if (period == currentPeriod) {
                // For current period, count remaining months (excluding interest-only periods)
                if (!period.interestOnly) {
                    remainingMonths += period.durationMonths - currentMonth + 1
                }
                break
            } else if (period.periodNumber > currentPeriod.periodNumber) {
                // For future periods, count all months (excluding interest-only periods)
                if (!period.interestOnly) {
                    remainingMonths += period.durationMonths
                }
            }
        }
        
        return remainingMonths
    }
    
    override fun getPaymentMethod(): PaymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY
}
