# Booking Web API

A comprehensive booking management system built with **Java 21**, **Spring Boot**, **Maven**, **C++**, **MySQL**, and **Docker**.

## Architecture

This project demonstrates a hybrid architecture combining:
- **Java Spring Boot** for the REST API and business logic
- **C++** for high-performance backend processing operations
- **JNA (Java Native Access)** for seamless Java-C++ integration
- **MySQL** for persistent data storage
- **Docker** for containerization of all components

## Features

- RESTful API for booking and customer management
- **Swagger/OpenAPI Documentation** - Interactive API documentation and testing
- C++ backend for:
  - Dynamic pricing calculation based on service type, time, and date
  - Booking availability validation
  - Booking processing and confirmation code generation
- Complete CRUD operations for customers and bookings
- MySQL database with sample data
- Fully containerized architecture

## Project Structure

```
.
├── booking-api/                 # Java Spring Boot Application
│   ├── src/
│   │   └── main/
│   │       ├── java/com/booking/
│   │       │   ├── controller/  # REST Controllers
│   │       │   ├── service/     # Business Logic
│   │       │   ├── repository/  # JPA Repositories
│   │       │   ├── model/       # Entity Models
│   │       │   └── jni/         # JNA Bridge to C++
│   │       └── resources/
│   │           └── application.properties
│   ├── Dockerfile
│   └── pom.xml
│
├── cpp-service/                 # C++ Backend Service
│   ├── include/
│   │   └── BookingProcessor.h
│   ├── src/
│   │   └── BookingProcessor.cpp
│   ├── CMakeLists.txt
│   └── Dockerfile
│
├── database/                    # Database Initialization
│   └── init.sql
│
└── docker-compose.yml           # Container Orchestration
```

## Prerequisites

- Docker (version 20.x or higher)
- Docker Compose (version 2.x or higher)

## Quick Start

### 1. Build and Start All Services

```bash
docker-compose up --build
```

This will:
1. Build the C++ shared library
2. Build the Java Spring Boot application
3. Start MySQL database and initialize it with sample data
4. Start the booking API

### 2. Access the API

The API will be available at: `http://localhost:8080`

### 3. Explore with Swagger UI

Once the services are running, you can access the interactive Swagger UI documentation:

**Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

**OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

The Swagger UI provides:
- Interactive API documentation
- Ability to test endpoints directly from the browser
- Request/response schemas
- Example values
- Complete API specifications

## API Endpoints

### Customer Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Create a new customer |
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer by ID |
| GET | `/api/customers/email/{email}` | Get customer by email |
| PUT | `/api/customers/{id}` | Update customer |
| DELETE | `/api/customers/{id}` | Delete customer |

### Booking Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/bookings` | Create a new booking |
| GET | `/api/bookings` | Get all bookings |
| GET | `/api/bookings/{id}` | Get booking by ID |
| GET | `/api/bookings/customer/{customerId}` | Get bookings by customer |
| GET | `/api/bookings/status/{status}` | Get bookings by status |
| PUT | `/api/bookings/{id}/status?status={STATUS}` | Update booking status |
| DELETE | `/api/bookings/{id}` | Cancel booking |

## Example API Calls

### Create a Customer

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Johnson",
    "email": "alice.johnson@example.com",
    "phone": "+1-555-0200",
    "address": "789 Broadway, Seattle, WA 98101"
  }'
```

### Create a Booking

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "serviceType": "Premium Consultation",
    "bookingDateTime": "2025-12-15T14:30:00",
    "totalPrice": 0
  }'
```

Note: The `totalPrice` will be calculated by the C++ service based on service type and datetime.

### Get All Bookings

```bash
curl http://localhost:8080/api/bookings
```

### Get Bookings by Customer

```bash
curl http://localhost:8080/api/bookings/customer/1
```

### Get Bookings by Status

```bash
curl http://localhost:8080/api/bookings/status/CONFIRMED
```

## C++ Backend Operations

The C++ service provides the following operations:

1. **Price Calculation**: Dynamic pricing based on:
   - Service type (Basic, Standard, Premium)
   - Weekend multiplier (30% increase)
   - Peak hours multiplier (20% increase for 9 AM - 5 PM)

2. **Availability Validation**:
   - Booking must be at least 1 hour in the future
   - Booking must be within 1 year
   - Booking must be during business hours (6 AM - 11 PM)

3. **Booking Processing**: Validates and processes bookings with detailed result messages

4. **Confirmation Code Generation**: Creates unique confirmation codes in format: `BK-XXXXXX-XXXXXXXX-XXXX`

## Database Schema

### Customers Table
- id (BIGINT, Primary Key)
- first_name (VARCHAR)
- last_name (VARCHAR)
- email (VARCHAR, Unique)
- phone (VARCHAR)
- address (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

### Bookings Table
- id (BIGINT, Primary Key)
- customer_id (BIGINT, Foreign Key)
- service_type (VARCHAR)
- booking_datetime (TIMESTAMP)
- status (ENUM: PENDING, CONFIRMED, PROCESSING, COMPLETED, CANCELLED, FAILED)
- total_price (DOUBLE)
- processing_result (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

## Sample Data

The database is pre-populated with:
- 5 sample customers
- 5 sample bookings with various statuses

## Stopping the Services

```bash
docker-compose down
```

To also remove volumes (database data):

```bash
docker-compose down -v
```

## Troubleshooting

### API not responding
Check if all containers are running:
```bash
docker-compose ps
```

### Database connection issues
Check MySQL health:
```bash
docker-compose logs mysql
```

### C++ library not loading
Check if the library was built successfully:
```bash
docker-compose logs cpp-service
```

Verify library exists in the Java container:
```bash
docker exec booking-api ls -la /usr/local/lib
```

## Technology Stack

- **Java**: 21 (LTS)
- **Spring Boot**: 3.3.0
- **Maven**: Build tool
- **MySQL**: 8.0
- **C++**: 17
- **CMake**: 3.15+
- **JNA**: 5.14.0 (Java Native Access)
- **Springdoc OpenAPI**: 2.3.0 (Swagger/OpenAPI documentation)
- **Docker**: Containerization
- **Lombok**: Reduce boilerplate code

## License

This project is open source and available under the MIT License.
