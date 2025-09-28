package by.xy.calc.domain

import java.math.BigDecimal
import java.time.LocalDate

class PaymentEntryBuilder {
    private var periodNumber: Int = 0
    private var paymentDate: LocalDate? = null
    private var principalBalance: BigDecimal = BigDecimal.ZERO
    private var interestRate: BigDecimal = BigDecimal.ZERO
    private var interestPayment: BigDecimal = BigDecimal.ZERO
    private var principalPayment: BigDecimal = BigDecimal.ZERO
    private var overpay: BigDecimal = BigDecimal.ZERO
    private var totalPayment: BigDecimal = BigDecimal.ZERO
    private var paymentReduced: BigDecimal = BigDecimal.ZERO
    private var isCustomPayment: Boolean = false
    private var isInterestOnly: Boolean = false

    fun periodNumber(periodNumber: Int): PaymentEntryBuilder {
        this.periodNumber = periodNumber
        return this
    }

    fun paymentDate(paymentDate: LocalDate): PaymentEntryBuilder {
        this.paymentDate = paymentDate
        return this
    }

    fun principalBalance(principalBalance: BigDecimal): PaymentEntryBuilder {
        this.principalBalance = principalBalance
        return this
    }

    fun interestRate(interestRate: BigDecimal): PaymentEntryBuilder {
        this.interestRate = interestRate
        return this
    }

    fun interestPayment(interestPayment: BigDecimal): PaymentEntryBuilder {
        this.interestPayment = interestPayment
        return this
    }

    fun principalPayment(principalPayment: BigDecimal): PaymentEntryBuilder {
        this.principalPayment = principalPayment
        return this
    }

    fun overpay(overpay: BigDecimal): PaymentEntryBuilder {
        this.overpay = overpay
        return this
    }

    fun totalPayment(totalPayment: BigDecimal): PaymentEntryBuilder {
        this.totalPayment = totalPayment
        return this
    }

    fun paymentReduced(paymentReduced: BigDecimal): PaymentEntryBuilder {
        this.paymentReduced = paymentReduced
        return this
    }

    fun isCustomPayment(isCustomPayment: Boolean): PaymentEntryBuilder {
        this.isCustomPayment = isCustomPayment
        return this
    }

    fun isInterestOnly(isInterestOnly: Boolean): PaymentEntryBuilder {
        this.isInterestOnly = isInterestOnly
        return this
    }

    fun build(): PaymentEntry {
        require(periodNumber > 0) { "Period number must be positive" }
        require(paymentDate != null) { "Payment date is required" }
        require(totalPayment >= BigDecimal.ZERO) { "Total payment must be non-negative" }

        return PaymentEntry(
            periodNumber = periodNumber,
            paymentDate = paymentDate!!,
            principalBalance = principalBalance,
            interestRate = interestRate,
            interestPayment = interestPayment,
            principalPayment = principalPayment,
            overpay = overpay,
            totalPayment = totalPayment,
            paymentReduced = paymentReduced,
            isCustomPayment = isCustomPayment,
            isInterestOnly = isInterestOnly
        )
    }

    companion object {
        fun builder(): PaymentEntryBuilder = PaymentEntryBuilder()
    }
}
