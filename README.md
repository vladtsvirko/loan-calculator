# Loan Calculator

A comprehensive loan calculator application built with Spring Boot (Kotlin) backend and React frontend, supporting both annuity and equal principal payment methods with advanced features like overpayments and interest savings calculations.

## Features

- **Two Payment Methods**: Annuity and Equal Principal Payment calculations
- **Interest-Only Periods**: Support for loans with interest-only periods
- **Overpayments**: Track additional principal payments and their impact
- **Interest Savings**: Calculate cumulative interest savings from overpayments
- **Daily Interest Calculation**: Adjust interest for mid-month loan starts
- **Multiple Interest Rate Periods**: Support for loans with changing interest rates
- **Modern UI**: Clean, responsive React interface with real-time calculations

## Technology Stack

### Backend
- **Spring Boot 3.2.0** with Kotlin
- **Gradle** for build management
- **Docker** for containerization
- **RESTful API** design

### Frontend
- **React 18** with modern hooks
- **CSS3** with modern styling
- **Responsive design** for all devices

## Quick Start

### Using Docker (Recommended)

1. Clone the repository:
```bash
git clone https://github.com/vladtsvirko/loan-calculator.git
cd loan-calculator
```

2. Build and run with Docker Compose:
```bash
docker-compose up --build
```

3. Access the application at: http://localhost:8080

### Manual Setup

#### Backend
```bash
./gradlew build
./gradlew bootRun
```

#### Frontend
```bash
cd frontend
npm install
npm start
```

## API Endpoints

- `POST /api/payments/calculate` - Calculate loan payments
- `GET /actuator/health` - Health check endpoint

## Payment Calculation Features

### Annuity Payment Method
- Fixed monthly payments
- Principal and interest portions vary
- Handles interest-only periods correctly
- Recalculates payments when excluding interest-only periods

### Equal Principal Payment Method
- Fixed principal payments
- Variable interest payments
- Dynamic recalculation after overpayments
- Proper loan payoff handling

### Interest Savings Calculation
- Tracks cumulative interest savings from overpayments
- Compares principal balances with and without overpayments
- Shows period-specific savings impact

## Project Structure

```
├── src/main/kotlin/by/xy/calc/
│   ├── controller/          # REST controllers
│   ├── service/            # Business logic
│   ├── domain/             # Domain models
│   ├── dto/               # Data transfer objects
│   ├── mapper/            # Object mappers
│   ├── util/              # Utility classes
│   └── config/            # Configuration
├── frontend/
│   ├── src/
│   │   ├── components/    # React components
│   │   ├── services/      # API services
│   │   └── styles/        # CSS styles
└── tests/                 # Unit and integration tests
```

## Development

### Running Tests
```bash
./gradlew test
```

### Building for Production
```bash
docker-compose build
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is open source and available under the [MIT License](LICENSE).