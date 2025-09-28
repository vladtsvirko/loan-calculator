# Backend Reorganization Summary

## Overview
The backend codebase has been reorganized to follow a clean architecture pattern with clear separation between DTOs (Data Transfer Objects) and domain models.

## New Structure

### 1. DTO Package (`by.xy.calc.dto`)
**Purpose**: External API contracts - what clients send and receive

#### Files:
- `PaymentCalculationRequestDto.kt` - Single incoming DTO
- `PaymentCalculationResponseDto.kt` - Single outgoing DTO

#### Incoming DTO Structure:
```kotlin
data class PaymentCalculationRequestDto(
    val principalAmount: BigDecimal,
    val interestRatePeriods: List<InterestRatePeriodDto>,
    val totalTermMonths: Int,
    val startDate: LocalDate,
    val paymentMethod: PaymentMethodDto = PaymentMethodDto.SIMPLE_AMORTIZATION,
    val customPayments: List<CustomPaymentDto> = emptyList()
)
```

#### Outgoing DTO Structure:
```kotlin
data class PaymentCalculationResponseDto(
    val paymentEntries: List<PaymentEntryDto>,
    val totalInterestPaid: BigDecimal,
    val totalAmountPaid: BigDecimal,
    val originalPrincipal: BigDecimal
)
```

### 2. Domain Package (`by.xy.calc.domain`)
**Purpose**: Internal business logic models - what services work with

#### Files:
- `PaymentCalculationRequest.kt` - Internal request model
- `PaymentCalculationResponse.kt` - Internal response model

### 3. Mapper Package (`by.xy.calc.mapper`)
**Purpose**: Convert between DTOs and domain models

#### Files:
- `PaymentMapper.kt` - Handles all DTO ↔ Domain conversions

## Benefits

### 1. Clear Separation of Concerns
- **DTOs**: External API contracts with validation
- **Domain Models**: Internal business logic
- **Mappers**: Conversion logic

### 2. Single Responsibility
- One incoming DTO (`PaymentCalculationRequestDto`)
- One outgoing DTO (`PaymentCalculationResponseDto`)
- Unified API endpoint

### 3. Maintainability
- Changes to API don't affect business logic
- Changes to business logic don't affect API
- Clear boundaries between layers

### 4. Testability
- DTOs can be tested independently
- Domain models can be tested without API concerns
- Mappers can be unit tested

## API Usage

### Request Format
```json
POST /api/payments/calculate
{
  "principalAmount": 100000,
  "totalTermMonths": 12,
  "startDate": "2024-01-01",
  "paymentMethod": "SIMPLE_AMORTIZATION",
  "interestRatePeriods": [
    {
      "periodNumber": 1,
      "interestRate": 0.05,
      "durationMonths": 12,
      "interestOnly": false
    }
  ],
  "customPayments": [
    {
      "periodNumber": 1,
      "additionalPayment": 1000
    }
  ]
}
```

### Response Format
```json
{
  "paymentEntries": [
    {
      "periodNumber": 1,
      "paymentDate": "2024-01-31",
      "principalBalance": 100000,
      "interestRate": 0.05,
      "interestPayment": 423.50,
      "principalPayment": 8333.33,
      "overpay": 1000,
      "totalPayment": 9756.83,
      "paymentReduced": 0,
      "isCustomPayment": true,
      "isInterestOnly": false
    }
  ],
  "totalInterestPaid": 2677.77,
  "totalAmountPaid": 102677.77,
  "originalPrincipal": 100000
}
```

## Migration Guide

### Before (Multiple Models)
- `PaymentCalculationRequest`
- `RecalculateRequest`
- `UnifiedPaymentRequest`
- `CustomPaymentRequest`
- `PaymentCalculationResponse`
- `PaymentEntry`
- `InterestRatePeriod`
- `PaymentMethod`

### After (Unified DTOs)
- `PaymentCalculationRequestDto` (incoming)
- `PaymentCalculationResponseDto` (outgoing)
- Domain models for internal use

### Frontend Changes
- Update API calls to use unified request format
- Include `customPayments` array (empty for basic calculations)
- Remove separate recalculate logic
- Use single endpoint for all calculations

## Architecture Layers

```
┌─────────────────────────────────────┐
│           Controller Layer          │
│  (PaymentCalculationController)     │
└─────────────────┬───────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│            Mapper Layer             │
│        (PaymentMapper)              │
└─────────────────┬───────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│           Service Layer             │
│   (PaymentCalculationService)       │
└─────────────────┬───────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│          Domain Layer               │
│    (PaymentCalculationRequest)      │
│   (PaymentCalculationResponse)      │
└─────────────────────────────────────┘
```

## Testing Strategy

### Unit Tests
- **DTOs**: Validation and serialization
- **Domain Models**: Business logic
- **Mappers**: Conversion accuracy
- **Services**: Business logic with domain models

### Integration Tests
- **Controller**: End-to-end API testing
- **Full Stack**: DTO → Domain → Service → Response

## Future Enhancements

### Easy to Add
- New payment methods
- Additional validation rules
- New response fields
- API versioning

### Maintainable
- Clear boundaries
- Single responsibility
- Testable components
- Extensible architecture

The reorganized backend now follows clean architecture principles with clear separation between external API contracts and internal business logic.
