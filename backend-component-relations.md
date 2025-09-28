# Backend Component Relations Map

## Overview
This document describes the relationships between backend components in the Credit Calculator application, showing how services interact and depend on each other.

## Component Hierarchy

### 1. Controllers Layer
```
PaymentCalculationController
├── PaymentCalculationService
└── HealthController (standalone)
```

### 2. Services Layer

#### Main Orchestration
```
PaymentCalculationService
└── PaymentPeriodProcessor (main orchestrator)
```

#### Core Processing Services
```
PaymentPeriodProcessor
├── InterestCalculationService
├── InterestRatePeriodService  
├── PaymentDateService
├── PaymentAmountService
├── PaymentEntryFactory
└── PaymentReductionService
```

#### Specialized Calculation Services
```
PaymentAmountService
└── InterestCalculationService (for first payment adjustments)

InterestCalculationService (standalone)
├── calculateDailyInterestPayment()
├── calculateMonthlyInterestPayment()
└── calculateFirstPaymentReduction()
```

#### Utility Services
```
PaymentDateService (standalone)
└── calculatePaymentDate()

PaymentEntryFactory (standalone)
├── createPaymentEntry()
└── createPaymentEntryWithOverpay()

InterestRatePeriodService (standalone)
└── getInterestRatePeriodForPeriod()

PaymentReductionService (standalone)
├── calculatePaymentReductionForPeriod()
└── calculateOriginalBalanceAtPeriod()
```

## Data Flow

### 1. Request Flow
```
HTTP Request → PaymentCalculationController → PaymentCalculationService → PaymentPeriodProcessor
```

### 2. Processing Flow
```
PaymentPeriodProcessor
├── For each period:
│   ├── InterestRatePeriodService.getInterestRatePeriodForPeriod()
│   ├── PaymentDateService.calculatePaymentDate()
│   ├── InterestCalculationService.calculateInterestPayment()
│   ├── PaymentAmountService.calculateBasePaymentAmounts()
│   ├── PaymentAmountService.calculatePaymentWithOverpay()
│   ├── PaymentReductionService.calculatePaymentReductionForPeriod()
│   └── PaymentEntryFactory.createPaymentEntryWithOverpay()
└── Return PaymentCalculationResponse
```

### 3. Payment Amount Calculation Flow
```
PaymentAmountService
├── calculateBasePaymentAmounts()
│   ├── calculatePaymentAmounts() (delegates to method-specific logic)
│   └── applyFirstPaymentAdjustment() (for annuity first payment)
└── calculatePaymentWithOverpay()
```

## Component Responsibilities

### Controllers
- **PaymentCalculationController**: HTTP endpoint handling, request validation
- **HealthController**: Health check endpoint

### Main Services
- **PaymentCalculationService**: Entry point, caching, delegation
- **PaymentPeriodProcessor**: Main orchestration, period iteration, coordination

### Calculation Services
- **PaymentAmountService**: Payment amount calculations (Simple Amortization & Annuity)
- **InterestCalculationService**: Interest calculations (daily, monthly, first payment adjustments)
- **PaymentReductionService**: Overpay impact calculations

### Utility Services
- **PaymentDateService**: Date calculations for payment periods
- **PaymentEntryFactory**: PaymentEntry object creation
- **InterestRatePeriodService**: Interest rate period management

### Configuration
- **CacheConfig**: Spring Cache configuration
- **WebConfig**: CORS and web configuration

## Dependencies Matrix

| Component | Dependencies |
|-----------|-------------|
| PaymentCalculationController | PaymentCalculationService |
| PaymentCalculationService | PaymentPeriodProcessor |
| PaymentPeriodProcessor | InterestCalculationService, InterestRatePeriodService, PaymentDateService, PaymentAmountService, PaymentEntryFactory, PaymentReductionService |
| PaymentAmountService | InterestCalculationService |
| InterestCalculationService | None |
| PaymentDateService | None |
| PaymentEntryFactory | None |
| InterestRatePeriodService | None |
| PaymentReductionService | None |

## Key Design Patterns

### 1. Single Responsibility Principle
Each service has one clear responsibility:
- PaymentAmountService: Amount calculations
- InterestCalculationService: Interest calculations
- PaymentDateService: Date calculations
- PaymentEntryFactory: Object creation

### 2. Dependency Injection
All services use Spring's @Autowired for loose coupling

### 3. Strategy Pattern
PaymentAmountService uses strategy pattern for different payment methods (Simple Amortization vs Annuity)

### 4. Factory Pattern
PaymentEntryFactory creates PaymentEntry objects with different configurations

### 5. Orchestrator Pattern
PaymentPeriodProcessor orchestrates the entire payment calculation process

## Data Models

### Request Models
- PaymentCalculationRequest
- RecalculateRequest
- CustomPaymentRequest

### Response Models
- PaymentCalculationResponse
- PaymentEntry

### Configuration Models
- InterestRatePeriod
- PaymentMethod

## Caching Strategy
- PaymentCalculationService uses @Cacheable for payment calculations
- Cache key: request.hashCode()
- Cache name: "paymentCalculations"

## Error Handling
- Controllers handle HTTP errors
- Services handle business logic errors
- Validation at controller level with @Valid

## Testing Strategy
Each service can be unit tested independently due to clear separation of concerns and dependency injection.
