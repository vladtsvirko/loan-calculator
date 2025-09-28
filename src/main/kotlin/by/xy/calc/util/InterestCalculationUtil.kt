package by.xy.calc.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * Utility class for interest calculations.
 */
object InterestCalculationUtil {
    
    /**
     * Calculates the interest reduction for missing days in the first period.
     * 
     * @param principal The remaining principal balance
     * @param annualRate The annual interest rate
     * @param startDate The loan start date
     * @param isFirstPeriod Whether this is the first payment period
     * @return The interest amount to subtract from the monthly interest
     */
    fun calculateInterestReduction(
        principal: BigDecimal,
        annualRate: BigDecimal,
        startDate: LocalDate,
        isFirstPeriod: Boolean
    ): BigDecimal {
        if (!isFirstPeriod) {
            return BigDecimal.ZERO
        }
        
        val missingDays = startDate.dayOfMonth - 1
        if (missingDays <= 0) {
            return BigDecimal.ZERO
        }
        
        val daysInYear = startDate.lengthOfYear()
        val dailyRate = annualRate.divide(BigDecimal.valueOf(daysInYear.toLong()), 8, RoundingMode.HALF_UP)
        val interestToSubtract = principal.multiply(dailyRate).multiply(BigDecimal.valueOf(missingDays.toLong()))
        
        return interestToSubtract.setScale(2, RoundingMode.HALF_UP)
    }
}
