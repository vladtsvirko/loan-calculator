package by.xy.calc.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate

data class PaymentCalculationRequestDto(
    @field:NotNull(message = "Principal amount is required")
    @field:DecimalMin(value = "0.01", message = "Principal amount must be positive")
    val principalAmount: BigDecimal,
    
    @field:NotEmpty(message = "At least one interest rate period is required")
    @field:Valid
    val interestRatePeriods: List<InterestRatePeriodDto>,
    
    @field:NotNull(message = "Start date is required")
    val startDate: LocalDate,
    
    val paymentMethod: PaymentMethodDto = PaymentMethodDto.EQUAL_PRINCIPAL_PAY,
    
    @field:Valid
    val additionalPrincipalPayments: List<AdditionalPrincipalPaymentDto> = emptyList()
)

data class InterestRatePeriodDto(
    @field:Min(1, message = "Period number must be at least 1")
    val periodNumber: Int,
    
    @field:DecimalMin(value = "0.0", message = "Interest rate must be non-negative")
    val interestRate: BigDecimal,
    
    @field:Min(1, message = "Duration must be at least 1 month")
    val durationMonths: Int,
    
    val interestOnly: Boolean = false
)

data class AdditionalPrincipalPaymentDto(
    @field:Min(1, message = "Period number must be at least 1")
    val periodNumber: Int,
    
    @field:DecimalMin(value = "0.0", message = "Additional principal payment must be non-negative")
    val additionalPrincipalPayment: BigDecimal
)

enum class PaymentMethodDto {
    EQUAL_PRINCIPAL_PAY,
    ANNUITY
}
