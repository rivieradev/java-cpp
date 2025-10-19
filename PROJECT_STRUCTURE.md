# Project Structure

Complete file listing for the Booking Web API project.

## Root Directory
```
CombinedJavaCpp/
├── README.md                    # Main documentation
├── PROJECT_STRUCTURE.md         # This file
├── .gitignore                   # Git ignore patterns
├── docker-compose.yml           # Docker orchestration
└── test-api.sh                  # API testing script
```

## Java Spring Boot Application
```
booking-api/
├── Dockerfile                   # Docker image for Java app
├── pom.xml                      # Maven configuration
└── src/
    └── main/
        ├── java/com/booking/
        │   ├── BookingApiApplication.java    # Main Spring Boot class
        │   ├── controller/
        │   │   ├── BookingController.java    # Booking REST endpoints
        │   │   └── CustomerController.java   # Customer REST endpoints
        │   ├── service/
        │   │   ├── BookingService.java       # Booking business logic
        │   │   └── CustomerService.java      # Customer business logic
        │   ├── repository/
        │   │   ├── BookingRepository.java    # Booking JPA repository
        │   │   └── CustomerRepository.java   # Customer JPA repository
        │   ├── model/
        │   │   ├── Booking.java              # Booking entity
        │   │   ├── BookingStatus.java        # Booking status enum
        │   │   └── Customer.java             # Customer entity
        │   └── jni/
        │       ├── BookingProcessorLibrary.java  # JNA interface
        │       └── CppBookingProcessor.java      # Java wrapper for C++
        └── resources/
            └── application.properties        # Spring Boot configuration
```

## C++ Backend Service
```
cpp-service/
├── Dockerfile                   # Docker image for C++ service
├── CMakeLists.txt              # CMake build configuration
├── include/
│   └── BookingProcessor.h      # C++ header file
└── src/
    └── BookingProcessor.cpp    # C++ implementation
```

## Database
```
database/
└── init.sql                    # MySQL initialization script
```

## File Descriptions

### Java Files

**BookingApiApplication.java**: Main entry point for Spring Boot application

**BookingController.java**: REST API controller for booking operations
- POST /api/bookings - Create booking
- GET /api/bookings - Get all bookings
- GET /api/bookings/{id} - Get booking by ID
- GET /api/bookings/customer/{customerId} - Get customer bookings
- GET /api/bookings/status/{status} - Get bookings by status
- PUT /api/bookings/{id}/status - Update booking status
- DELETE /api/bookings/{id} - Cancel booking

**CustomerController.java**: REST API controller for customer operations
- POST /api/customers - Create customer
- GET /api/customers - Get all customers
- GET /api/customers/{id} - Get customer by ID
- GET /api/customers/email/{email} - Get customer by email
- PUT /api/customers/{id} - Update customer
- DELETE /api/customers/{id} - Delete customer

**BookingService.java**: Business logic for booking operations, integrates with C++ backend

**CustomerService.java**: Business logic for customer operations

**BookingRepository.java**: JPA repository for database access (bookings)

**CustomerRepository.java**: JPA repository for database access (customers)

**Booking.java**: JPA entity representing a booking with validation

**BookingStatus.java**: Enum for booking states (PENDING, CONFIRMED, PROCESSING, COMPLETED, CANCELLED, FAILED)

**Customer.java**: JPA entity representing a customer with validation

**BookingProcessorLibrary.java**: JNA interface defining C++ function signatures

**CppBookingProcessor.java**: Java wrapper providing convenient access to C++ functions

### C++ Files

**BookingProcessor.h**: Header file declaring C++ functions for:
- Price calculation
- Availability validation
- Booking processing
- Confirmation code generation

**BookingProcessor.cpp**: Implementation of booking processing algorithms:
- Dynamic pricing based on service type, weekends, and peak hours
- Business hours validation (6 AM - 11 PM)
- Future booking validation (1 hour - 1 year)
- Confirmation code generation with checksum

### Configuration Files

**pom.xml**: Maven project configuration with:
- Java 25
- Spring Boot 3.3.0
- MySQL Connector
- JNA for native library loading
- Lombok for reducing boilerplate

**application.properties**: Spring Boot configuration for:
- Database connection (MySQL)
- JPA/Hibernate settings
- Logging configuration
- C++ library path

**CMakeLists.txt**: CMake configuration to build C++ shared library

**docker-compose.yml**: Orchestrates three containers:
- mysql: MySQL 8.0 database
- cpp-service: Builds C++ shared library
- booking-api: Java Spring Boot application

**init.sql**: MySQL initialization script:
- Creates database schema
- Creates customers and bookings tables
- Inserts 5 sample customers
- Inserts 5 sample bookings
- Creates database user with privileges

### Docker Files

**booking-api/Dockerfile**: Multi-stage build:
- Stage 1: Build JAR with Maven
- Stage 2: Runtime with Java 25 JRE

**cpp-service/Dockerfile**: Builds C++ shared library with CMake

### Scripts

**test-api.sh**: Comprehensive API testing script that:
- Creates a customer
- Creates a booking
- Retrieves bookings by various criteria
- Updates booking status
- Cancels booking

## Key Features Implemented

1. **Hybrid Architecture**: Java for API, C++ for high-performance operations
2. **RESTful API**: Complete CRUD for customers and bookings
3. **C++ Backend Processing**:
   - Dynamic pricing algorithm
   - Business rule validation
   - Confirmation code generation
4. **Database**: MySQL with JPA/Hibernate
5. **Containerization**: All components dockerized
6. **JNA Integration**: Seamless Java-C++ communication
7. **Sample Data**: Pre-populated database for testing
8. **Validation**: Input validation using Jakarta Bean Validation

## Technologies Used

- Java 25
- Spring Boot 3.3.0
- Maven
- MySQL 8.0
- C++ 17
- CMake 3.15+
- JNA 5.14.0
- Docker & Docker Compose
- Lombok
