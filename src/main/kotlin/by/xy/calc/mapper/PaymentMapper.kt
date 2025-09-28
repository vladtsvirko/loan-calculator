package by.xy.calc.mapper

import by.xy.calc.domain.*
import by.xy.calc.dto.*
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class PaymentMapper {

    fun toDomain(request: PaymentCalculationRequestDto): PaymentCalculationRequest {
        return PaymentCalculationRequest(
            principalAmount = request.principalAmount,
            interestRatePeriods = request.interestRatePeriods.map { toDomain(it) },
            startDate = request.startDate,
            paymentMethod = toDomain(request.paymentMethod),
            additionalPrincipalPayments = toAdditionalPrincipalPaymentsMap(request.additionalPrincipalPayments)
        )
    }

    fun toDto(response: PaymentCalculationResponse): PaymentCalculationResponseDto {
        return PaymentCalculationResponseDto(
            paymentEntries = response.paymentEntries.map { toDto(it) },
            totalInterestPaid = response.totalInterestPaid,
            totalAmountPaid = response.totalAmountPaid,
            originalPrincipal = response.originalPrincipal,
            additionalPrincipalPayments = toAdditionalPrincipalPaymentsList(response.additionalPrincipalPayments)
        )
    }

    fun toAdditionalPrincipalPaymentsMap(additionalPrincipalPayments: List<AdditionalPrincipalPaymentDto>): Map<Int, BigDecimal> {
        return additionalPrincipalPayments.associate { it.periodNumber to it.additionalPrincipalPayment }
    }

    fun toAdditionalPrincipalPaymentsList(additionalPrincipalPayments: Map<Int, BigDecimal>): List<AdditionalPrincipalPaymentDto> {
        return additionalPrincipalPayments.map { (periodNumber, amount) ->
            AdditionalPrincipalPaymentDto(periodNumber = periodNumber, additionalPrincipalPayment = amount)
        }
    }

    private fun toDomain(dto: InterestRatePeriodDto): InterestRatePeriod {
        return InterestRatePeriod(
            periodNumber = dto.periodNumber,
            interestRate = dto.interestRate,
            durationMonths = dto.durationMonths,
            interestOnly = dto.interestOnly
        )
    }

    private fun toDomain(dto: PaymentMethodDto): PaymentMethod {
        return when (dto) {
            PaymentMethodDto.EQUAL_PRINCIPAL_PAY -> PaymentMethod.EQUAL_PRINCIPAL_PAY
            PaymentMethodDto.ANNUITY -> PaymentMethod.ANNUITY
        }
    }

    private fun toDto(domain: PaymentEntry): PaymentEntryDto {
        return PaymentEntryDto(
            periodNumber = domain.periodNumber,
            paymentDate = domain.paymentDate,
            principalBalance = domain.principalBalance,
            interestRate = domain.interestRate,
            interestPayment = domain.interestPayment,
            principalPayment = domain.principalPayment,
            overpay = domain.overpay,
            totalPayment = domain.totalPayment,
            paymentReduced = domain.paymentReduced,
            isCustomPayment = domain.isCustomPayment,
            isInterestOnly = domain.isInterestOnly
        )
    }
}
