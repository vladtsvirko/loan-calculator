# Payment Calculation Service

## Overview

The Payment Calculation Service provides a flexible and extensible architecture for calculating loan payments using different payment methods. It supports both Equal Principal Pay and Annuity payment methods, with built-in support for interest-only periods and additional principal payments.

## Architecture

### Core Components

1. **PaymentCalculator Interface** - Defines the contract for payment calculation strategies
2. **EqualPrincipalPaymentCalculator** - Implements equal principal payment method
3. **AnnuityPaymentCalculator** - Implements annuity payment method  
4. **PaymentCalculationService** - Main orchestrator that routes requests to appropriate calculators

### Payment Methods

#### Equal Principal Pay (`EQUAL_PRINCIPAL_PAY`)
- Each payment has the same principal amount
- Interest payment decreases over time as remaining balance decreases
- Total payment amount varies each period
- Formula: `Principal Payment = Original Principal / Total Months`

#### Annuity (`ANNUITY`)
- Each payment has the same total amount
- Principal portion increases over time, interest portion decreases
- Uses weighted average interest rate across all periods
- Formula: `PMT = P * [r(1+r)^n] / [(1+r)^n - 1]`

## Features

### Interest-Only Periods
- Supports interest-only periods within the loan term
- During interest-only periods, only interest is paid
- Principal balance remains unchanged during these periods
- Controlled via `interestOnly` flag in `InterestRatePeriod`

### Additional Principal Payments
- Allows extra principal payments in specific periods
- Additional payments reduce the remaining principal balance
- Tracked separately in the payment entry as `overpay`
- Total payment = Base Payment + Additional Principal Payment

### Multiple Interest Rate Periods
- Supports different interest rates for different time periods
- Each period can have different duration and rate
- Each period can be interest-only or regular payment
- Total loan term calculated by summing all period durations

## Usage Example

```kotlin
val request = PaymentCalculationRequest(
    principalAmount = BigDecimal("100000"),
    interestRatePeriods = listOf(
        InterestRatePeriod(
            periodNumber = 1,
            interestRate = BigDecimal("0.05"), // 5%
            durationMonths = 12,
            interestOnly = false
        )
    ),
    startDate = LocalDate.of(2024, 1, 1),
    paymentMethod = PaymentMethod.EQUAL_PRINCIPAL_PAY,
    additionalPrincipalPayments = mapOf(
        1 to BigDecimal("1000"), // Extra $1000 in first payment
        6 to BigDecimal("500")   // Extra $500 in sixth payment
    )
)

val response = paymentCalculationService.calculatePayments(request)
```

## Extensibility

To add a new payment method:

1. Implement the `PaymentCalculator` interface
2. Annotate with `@Component` for Spring auto-discovery
3. Return the appropriate `PaymentMethod` enum value from `getPaymentMethod()`

Example:
```kotlin
@Component
class CustomPaymentCalculator : PaymentCalculator {
    override fun calculatePayments(...): List<PaymentEntry> {
        // Custom calculation logic
    }
    
    override fun getPaymentMethod(): PaymentMethod = PaymentMethod.CUSTOM_METHOD
}
```

## Response Structure

Each payment entry contains:
- `periodNumber`: Sequential payment number
- `paymentDate`: When payment is due
- `principalBalance`: Remaining principal before payment
- `interestRate`: Interest rate for this period
- `interestPayment`: Interest portion of payment
- `principalPayment`: Principal portion of payment
- `overpay`: Additional principal payment amount
- `totalPayment`: Total payment amount (principal + interest + overpay)
- `isInterestOnly`: Whether this is an interest-only payment

## Testing

The service includes comprehensive unit tests covering:
- Equal principal payment calculations
- Annuity payment calculations
- Interest-only periods
- Additional principal payments
- Edge cases and rounding scenarios
