package by.xy.calc.service

import by.xy.calc.domain.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
@SpringJUnitConfig
class PaymentCalculationServiceTest {
    
    @Test
    fun `test equal principal payment calculation`() {
        // Given
        val service = PaymentCalculationService(
            listOf(EqualPrincipalPaymentCalculator())
        )
        
        val request = PaymentCalculationRequest(
            principalAmount = BigDecimal("100000"),
            interestRatePeriods = listOf(
                InterestRatePeriod(
                    periodNumber = 1,
                    interestRate = BigDecimal("0.05"), // 5%
                    durationMonths = 12
                )
            ),
            startDate = LocalDate.of(2024, 1, 1),
            paymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY
        )
        
        // When
        val response = service.calculatePayments(request)
        
        // Then
        assertEquals(12, response.paymentEntries.size)
        assertEquals(BigDecimal("100000"), response.originalPrincipal)
        assertTrue(response.totalInterestPaid > BigDecimal.ZERO)
        assertTrue(response.totalAmountPaid > response.originalPrincipal)
        
        // Verify first payment has higher interest than last payment
        val firstPayment = response.paymentEntries.first()
        val lastPayment = response.paymentEntries.last()
        assertTrue(firstPayment.interestPayment > lastPayment.interestPayment)
    }
    
    @Test
    fun `test annuity payment calculation`() {
        // Given
        val service = PaymentCalculationService(
            listOf(AnnuityPaymentCalculator())
        )
        
        val request = PaymentCalculationRequest(
            principalAmount = BigDecimal("100000"),
            interestRatePeriods = listOf(
                InterestRatePeriod(
                    periodNumber = 1,
                    interestRate = BigDecimal("0.05"), // 5%
                    durationMonths = 12
                )
            ),
            startDate = LocalDate.of(2024, 1, 1),
            paymentMethod = PaymentMethod.ANNUITY
        )
        
        // When
        val response = service.calculatePayments(request)
        
        // Then
        assertEquals(12, response.paymentEntries.size)
        assertEquals(BigDecimal("100000"), response.originalPrincipal)
        assertTrue(response.totalInterestPaid > BigDecimal.ZERO)
        assertTrue(response.totalAmountPaid > response.originalPrincipal)
        
        // Verify all payments have the same total amount (except for rounding in last payment)
        val payments = response.paymentEntries.dropLast(1)
        val firstPaymentAmount = payments.first().totalPayment
        payments.forEach { payment ->
            assertEquals(firstPaymentAmount, payment.totalPayment)
        }
    }
    
    @Test
    fun `test interest only periods`() {
        // Given
        val service = PaymentCalculationService(
            listOf(EqualPrincipalPaymentCalculator())
        )
        
        val request = PaymentCalculationRequest(
            principalAmount = BigDecimal("100000"),
            interestRatePeriods = listOf(
                InterestRatePeriod(
                    periodNumber = 1,
                    interestRate = BigDecimal("0.05"), // 5%
                    durationMonths = 6,
                    interestOnly = true
                ),
                InterestRatePeriod(
                    periodNumber = 2,
                    interestRate = BigDecimal("0.05"), // 5%
                    durationMonths = 6,
                    interestOnly = false
                )
            ),
            startDate = LocalDate.of(2024, 1, 1),
            paymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY
        )
        
        // When
        val response = service.calculatePayments(request)
        
        // Then
        assertEquals(12, response.paymentEntries.size)
        
        // First 6 payments should be interest-only
        response.paymentEntries.take(6).forEach { payment ->
            assertTrue(payment.isInterestOnly)
            assertEquals(BigDecimal.ZERO, payment.principalPayment)
            assertEquals(payment.interestPayment, payment.totalPayment)
        }
        
        // Last 6 payments should have principal payments
        response.paymentEntries.drop(6).forEach { payment ->
            assertFalse(payment.isInterestOnly)
            assertTrue(payment.principalPayment > BigDecimal.ZERO)
        }
    }
    
    @Test
    fun `test additional principal payments`() {
        // Given
        val service = PaymentCalculationService(
            listOf(EqualPrincipalPaymentCalculator())
        )
        
        val request = PaymentCalculationRequest(
            principalAmount = BigDecimal("100000"),
            interestRatePeriods = listOf(
                InterestRatePeriod(
                    periodNumber = 1,
                    interestRate = BigDecimal("0.05"), // 5%
                    durationMonths = 12
                )
            ),
            startDate = LocalDate.of(2024, 1, 1),
            paymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY,
            additionalPrincipalPayments = mapOf(
                1 to BigDecimal("1000"),
                3 to BigDecimal("500")
            )
        )
        
        // When
        val response = service.calculatePayments(request)
        
        // Then
        val firstPayment = response.paymentEntries.first()
        val thirdPayment = response.paymentEntries[2] // 0-indexed
        
        assertEquals(BigDecimal("1000"), firstPayment.overpay)
        assertEquals(BigDecimal("500"), thirdPayment.overpay)
        
        // Verify additional payments are included in total payment
        assertTrue(firstPayment.totalPayment > firstPayment.principalPayment + firstPayment.interestPayment)
        assertTrue(thirdPayment.totalPayment > thirdPayment.principalPayment + thirdPayment.interestPayment)
    }
}
