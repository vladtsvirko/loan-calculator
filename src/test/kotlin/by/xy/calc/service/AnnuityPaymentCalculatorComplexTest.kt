package by.xy.calc.service

import by.xy.calc.domain.InterestRatePeriod
import by.xy.calc.domain.PaymentMethod
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest
class AnnuityPaymentCalculatorComplexTest {

    @Autowired
    private lateinit var annuityPaymentCalculator: AnnuityPaymentCalculator

    @Test
    fun `test annuity calculation with interest-only first period and non-first-day start date`() {
        // Given
        val principalAmount = BigDecimal("120000")
        val startDate = LocalDate.of(2025, 9, 9) // September 9th, 2025
        val interestRatePeriods = listOf(
            InterestRatePeriod(
                periodNumber = 1,
                interestRate = BigDecimal("0.1025"), // 10.25%
                durationMonths = 12,
                interestOnly = true
            ),
            InterestRatePeriod(
                periodNumber = 2,
                interestRate = BigDecimal("0.1665"), // 16.65%
                durationMonths = 228,
                interestOnly = false
            )
        )

        // When
        val paymentEntries = annuityPaymentCalculator.calculatePayments(
            principalAmount = principalAmount,
            interestRatePeriods = interestRatePeriods,
            startDate = startDate,
            additionalPrincipalPayments = emptyMap()
        )

        // Then
        assertNotNull(paymentEntries)
        assertTrue(paymentEntries.isNotEmpty(), "Payment entries should not be empty")
        
        // Verify total number of payments (12 + 228 = 240)
        assertEquals(240, paymentEntries.size, "Should have 240 total payments")
        
        // Test first period (interest-only, 12 months)
        val firstPeriodPayments = paymentEntries.take(12)
        firstPeriodPayments.forEachIndexed { index, payment ->
            assertEquals(index + 1, payment.periodNumber, "Period number should match index + 1")
            assertEquals(principalAmount, payment.principalBalance, "Principal balance should remain unchanged during interest-only period")
            assertEquals(BigDecimal("0.1025"), payment.interestRate, "Interest rate should be 10.25%")
            assertTrue(payment.isInterestOnly, "First period should be interest-only")
            assertEquals(BigDecimal.ZERO, payment.principalPayment, "Principal payment should be zero in interest-only period")
            assertEquals(BigDecimal.ZERO, payment.overpay, "Overpay should be zero")
        }
        
        // Test first payment (should have reduced interest due to non-first-day start)
        val firstPayment = paymentEntries.first()
        assertEquals(LocalDate.of(2025, 9, 9), firstPayment.paymentDate, "First payment date should match start date")
        
        // Calculate expected first payment interest (reduced for missing 8 days)
        val expectedFirstPaymentInterest = calculateExpectedFirstPaymentInterest(
            principalAmount, 
            BigDecimal("0.1025"), 
            startDate
        )
        assertEquals(expectedFirstPaymentInterest, firstPayment.interestPayment, "First payment interest should be reduced for missing days")
        
        // Test second payment (should have full monthly interest)
        val secondPayment = paymentEntries[1]
        assertEquals(LocalDate.of(2025, 10, 31), secondPayment.paymentDate, "Second payment date should be last day of next month")
        val expectedMonthlyInterest = principalAmount.multiply(BigDecimal("0.1025")).divide(BigDecimal("12"), 2, java.math.RoundingMode.HALF_UP)
        assertEquals(expectedMonthlyInterest, secondPayment.interestPayment, "Second payment should have full monthly interest")
        
        // Test second period (principal + interest, 228 months)
        val secondPeriodPayments = paymentEntries.drop(12)
        assertEquals(228, secondPeriodPayments.size, "Second period should have 228 payments")
        
        // Test first payment of second period
        val firstSecondPeriodPayment = secondPeriodPayments.first()
        assertEquals(13, firstSecondPeriodPayment.periodNumber, "First payment of second period should be period 13")
        assertEquals(BigDecimal("0.1665"), firstSecondPeriodPayment.interestRate, "Interest rate should be 16.65%")
        assertTrue(!firstSecondPeriodPayment.isInterestOnly, "Second period should not be interest-only")
        assertTrue(firstSecondPeriodPayment.principalPayment > BigDecimal.ZERO, "Principal payment should be positive")
        
        // Test that principal balance starts decreasing in second period
        val secondSecondPeriodPayment = secondPeriodPayments[1]
        assertTrue(secondSecondPeriodPayment.principalBalance < principalAmount, "Principal balance should start decreasing in second period")
        
        // Test last payment
        val lastPayment = paymentEntries.last()
        assertEquals(240, lastPayment.periodNumber, "Last payment should be period 240")
        assertEquals(BigDecimal("0.1665"), lastPayment.interestRate, "Last payment should have 16.65% interest rate")
        
        // Verify that total payments are consistent (annuity payments should be equal except for first and last)
        val secondPeriodRegularPayments = secondPeriodPayments.drop(1).dropLast(1)
        if (secondPeriodRegularPayments.isNotEmpty()) {
            val expectedAnnuityPayment = secondPeriodRegularPayments.first().totalPayment
            secondPeriodRegularPayments.forEach { payment ->
                assertEquals(expectedAnnuityPayment, payment.totalPayment, "Regular annuity payments should be equal")
            }
        }
        
        // Test that principal balance reaches zero at the end
        val finalPrincipalBalance = lastPayment.principalBalance.subtract(lastPayment.principalPayment)
        assertTrue(finalPrincipalBalance <= BigDecimal("0.01"), "Final principal balance should be approximately zero")
    }
    
    private fun calculateExpectedFirstPaymentInterest(
        principal: BigDecimal, 
        annualRate: BigDecimal, 
        startDate: LocalDate
    ): BigDecimal {
        val missingDays = startDate.dayOfMonth - 1 // 9 - 1 = 8 days
        val daysInYear = startDate.lengthOfYear() // 365 for 2025
        val dailyRate = annualRate.divide(BigDecimal.valueOf(daysInYear.toLong()), 8, java.math.RoundingMode.HALF_UP)
        val monthlyInterest = principal.multiply(annualRate).divide(BigDecimal("12"), 2, java.math.RoundingMode.HALF_UP)
        val interestToSubtract = principal.multiply(dailyRate).multiply(BigDecimal.valueOf(missingDays.toLong()))
        return monthlyInterest.subtract(interestToSubtract).setScale(2, java.math.RoundingMode.HALF_UP)
    }
}
