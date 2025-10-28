# Currency Converter API

A RESTful API service that converts currency values between different currencies using real-time exchange rates.

## Features

- Convert amounts between different currencies
- Retrieve current exchange rates for a base currency
- List all supported currencies
- Integration with exchangerate.host API
- Caching mechanism for improved performance
- Comprehensive error handling
- Case-insensitive currency codes

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Web
- Spring Cache with Caffeine
- Maven
- JUnit 5 & Mockito
- Lombok

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd currency-converter-api
```

2. Build the project:
```bash
mvn clean install
```

## Running the Application

Start the application using Maven:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

Alternatively, you can run the JAR file:
```bash
java -jar target/currency-converter-api-1.0.0.jar
```

## API Endpoints

### 1. Convert Currency (POST)

Converts an amount from one currency to another.

**Endpoint:** `POST /api/currency/convert`

**Request Body:**
```json
{
  "from": "USD",
  "to": "EUR",
  "amount": 100.0
}
```

**Response:**
```json
{
  "from": "USD",
  "to": "EUR",
  "amount": 100.0,
  "convertedAmount": 85.0,
  "exchangeRate": 0.85,
  "timestamp": "2025-10-28T10:30:00"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/currency/convert \
  -H "Content-Type: application/json" \
  -d '{"from":"USD","to":"EUR","amount":100.0}'
```

### 2. Convert Currency (GET)

Converts an amount from one currency to another using query parameters.

**Endpoint:** `GET /api/currency/convert?from=USD&to=EUR&amount=100.0`

**cURL Example:**
```bash
curl "http://localhost:8080/api/currency/convert?from=USD&to=EUR&amount=100.0"
```

### 3. Get Exchange Rates

Retrieves all current exchange rates for a base currency.

**Endpoint:** `GET /api/currency/rates?base=USD`

**Response:**
```json
{
  "base": "USD",
  "date": "2025-10-28",
  "rates": {
    "EUR": 0.85,
    "GBP": 0.73,
    "JPY": 110.0,
    "CAD": 1.25
  }
}
```

**cURL Example:**
```bash
curl "http://localhost:8080/api/currency/rates?base=USD"
```

Note: The `base` parameter is optional and defaults to USD.

### 4. Get Supported Currencies

Lists all supported currency codes.

**Endpoint:** `GET /api/currency/currencies`

**Response:**
```json
{
  "currencies": ["USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF"]
}
```

**cURL Example:**
```bash
curl "http://localhost:8080/api/currency/currencies"
```

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=ExchangeRateServiceTest
```

### Run Integration Tests Only

```bash
mvn test -Dtest=*Integration*
```

### Test Coverage

The project includes:
- Unit tests for service layer
- Unit tests for controller layer
- Unit tests for exception handling
- Integration tests for end-to-end API functionality

## Configuration

Application settings can be modified in `src/main/resources/application.properties`:

```properties
spring.application.name=currency-converter-api
server.port=8080
exchange.api.url=https://api.exchangerate.host
spring.cache.type=caffeine
spring.cache.cache-names=exchangeRates
logging.level.com.currency.converter=INFO
```

## Caching

Exchange rates are cached for 1 hour to reduce API calls and improve performance. The cache automatically expires and refreshes with new data.

## Error Handling

The API returns appropriate HTTP status codes and error messages:

- `400 Bad Request` - Invalid input parameters
- `404 Not Found` - Currency code not found
- `503 Service Unavailable` - External API error
- `500 Internal Server Error` - Unexpected errors

**Error Response Format:**
```json
{
  "error": "Currency Not Found",
  "message": "Currency XXX not found",
  "timestamp": "2025-10-28T10:30:00"
}
```

## Project Structure

```
currency-converter-api/
├── src/
│   ├── main/
│   │   ├── java/com/currency/converter/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   └── CurrencyConverterApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/currency/converter/
├── pom.xml
└── README.md
```

## Notes

- Currency codes are case-insensitive (USD, usd, Usd all work)
- The API uses exchangerate.host which provides free access to exchange rates
- Exchange rates are updated daily by the external API
- All amounts must be positive numbers

