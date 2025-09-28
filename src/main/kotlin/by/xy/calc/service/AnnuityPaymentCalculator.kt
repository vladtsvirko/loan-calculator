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
 * Calculator for Annuity Payment method.
 * Each payment has the same total amount, with varying principal and interest portions.
 */
@Component
class AnnuityPaymentCalculator : PaymentCalculator {
    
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
        
        // Calculate principal+interest term months (exclude interest-only periods)
        val principalInterestMonths = interestRatePeriods
            .filter { !it.interestOnly }
            .sumOf { it.durationMonths }
        
        // Calculate annuity payment using the weighted average rate
        val weightedRate = calculateWeightedAverageRate(interestRatePeriods)
        val monthlyRate = weightedRate.divide(BigDecimal.valueOf(12), 8, RoundingMode.HALF_UP)
        
        val annuityPayment = if (monthlyRate > BigDecimal.ZERO && principalInterestMonths > 0) {
            // Use only principal+interest periods for annuity calculation
            calculateAnnuityPayment(principalAmount, monthlyRate, principalInterestMonths)
        } else {
            // If no interest or no principal periods, just divide principal by principal+interest months
            if (principalInterestMonths > 0) {
                principalAmount.divide(BigDecimal.valueOf(principalInterestMonths.toLong()), 2, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO
            }
        }
        
        for (ratePeriod in interestRatePeriods) {
            val currentMonthlyRate = ratePeriod.interestRate.divide(
                BigDecimal.valueOf(12), 
                8, 
                RoundingMode.HALF_UP
            )
            
            for (month in 1..ratePeriod.durationMonths) {
                // Calculate interest payment based on remaining principal and current rate
                val monthlyInterest = remainingPrincipal.multiply(currentMonthlyRate).setScale(2, RoundingMode.HALF_UP)
                val interestPayment = if (periodNumber == 1 && month == 1) {
                    monthlyInterest.subtract(firstMonthInterestReduction)
                } else {
                    monthlyInterest
                }
                
                // Handle interest-only periods
                val principalPayment = if (ratePeriod.interestOnly) {
                    BigDecimal.ZERO
                } else {
                    // Calculate principal payment as annuity payment minus interest
                    val calculatedPrincipalPayment = annuityPayment.subtract(interestPayment)
                    
                    // For the last payment, use remaining principal to avoid rounding errors
                    if (month == ratePeriod.durationMonths && 
                        ratePeriod == interestRatePeriods.last()) {
                        remainingPrincipal
                    } else {
                        calculatedPrincipalPayment
                    }
                }
                
                // Get additional principal payment for this period
                val additionalPrincipal = additionalPrincipalPayments[periodNumber] ?: BigDecimal.ZERO
                
                // Calculate interest savings by comparing principal balances with and without overpayments
                // Interest savings = Interest on principal without overpayments - Interest on principal with overpayments
                // Note: We calculate savings based on the principal balance at the START of this period
                val interestWithoutOverpayments = if (periodNumber == 1 && month == 1) {
                    val monthlyInterest = principalWithoutOverpayments.multiply(currentMonthlyRate).setScale(2, RoundingMode.HALF_UP)
                    monthlyInterest.subtract(firstMonthInterestReduction)
                } else {
                    principalWithoutOverpayments.multiply(currentMonthlyRate).setScale(2, RoundingMode.HALF_UP)
                }
                
                val periodInterestSavings = interestWithoutOverpayments.subtract(interestPayment)
                cumulativeInterestSavings = cumulativeInterestSavings.add(periodInterestSavings)
                
                // Calculate total payment
                val totalPayment = if (ratePeriod.interestOnly) {
                    interestPayment.add(additionalPrincipal)
                } else {
                    // For the last payment, use actual interest + principal to avoid rounding errors
                    if (month == ratePeriod.durationMonths && 
                        ratePeriod == interestRatePeriods.last()) {
                        interestPayment.add(principalPayment).add(additionalPrincipal)
                    } else {
                        annuityPayment.add(additionalPrincipal)
                    }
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
     * Calculates the weighted average interest rate across principal+interest periods only.
     * Interest-only periods are excluded from the annuity payment calculation.
     */
    private fun calculateWeightedAverageRate(interestRatePeriods: List<InterestRatePeriod>): BigDecimal {
        var totalWeightedRate = BigDecimal.ZERO
        var totalMonths = 0
        
        for (period in interestRatePeriods) {
            // Only include principal+interest periods in weighted average calculation
            if (!period.interestOnly) {
                totalWeightedRate = totalWeightedRate.add(
                    period.interestRate.multiply(BigDecimal.valueOf(period.durationMonths.toLong()))
                )
                totalMonths += period.durationMonths
            }
        }
        
        return if (totalMonths > 0) {
            totalWeightedRate.divide(BigDecimal.valueOf(totalMonths.toLong()), 8, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }
    
    /**
     * Calculates the annuity payment using the standard annuity formula.
     * PMT = P * [r(1+r)^n] / [(1+r)^n - 1]
     */
    private fun calculateAnnuityPayment(principal: BigDecimal, monthlyRate: BigDecimal, totalMonths: Int): BigDecimal {
        val onePlusRate = BigDecimal.ONE.add(monthlyRate)
        val powerTerm = onePlusRate.pow(totalMonths)
        val numerator = monthlyRate.multiply(powerTerm)
        val denominator = powerTerm.subtract(BigDecimal.ONE)
        
        return principal.multiply(numerator).divide(denominator, 2, RoundingMode.HALF_UP)
    }
    
    override fun getPaymentMethod(): PaymentMethod = PaymentMethod.ANNUITY
}
