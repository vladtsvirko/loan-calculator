package by.xy.calc.service

import by.xy.calc.domain.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.math.BigDecimal

/**
 * Main service for payment calculations.
 * Orchestrates different payment calculators based on the payment method.
 */
@Service
class PaymentCalculationService @Autowired constructor(
    private val calculators: List<PaymentCalculator>
) {
    
    /**
     * Calculates payments based on the request parameters.
     * 
     * @param request The payment calculation request
     * @return Payment calculation response with all payment entries and totals
     */
    fun calculatePayments(request: PaymentCalculationRequest): PaymentCalculationResponse {
        // Find the appropriate calculator for the payment method
        val calculator = calculators.find { it.getPaymentMethod() == request.paymentMethod }
            ?: throw IllegalArgumentException("Unsupported payment method: ${request.paymentMethod}")
        
        // Calculate payment entries
        val paymentEntries = calculator.calculatePayments(
            principalAmount = request.principalAmount,
            interestRatePeriods = request.interestRatePeriods,
            startDate = request.startDate,
            additionalPrincipalPayments = request.additionalPrincipalPayments
        )
        
        // Calculate totals
        val totalInterestPaid = paymentEntries.sumOf { it.interestPayment }
        val totalAmountPaid = paymentEntries.sumOf { it.totalPayment }
        
        return PaymentCalculationResponse(
            paymentEntries = paymentEntries,
            totalInterestPaid = totalInterestPaid,
            totalAmountPaid = totalAmountPaid,
            originalPrincipal = request.principalAmount,
            additionalPrincipalPayments = request.additionalPrincipalPayments
        )
    }
    
    /**
     * Gets all supported payment methods.
     * 
     * @return List of supported payment methods
     */
    fun getSupportedPaymentMethods(): List<PaymentMethod> {
        return calculators.map { it.getPaymentMethod() }
    }
}
