# Swagger/OpenAPI Documentation Guide

This guide explains how to use the Swagger UI documentation for the Booking Web API.

## Accessing Swagger UI

Once the application is running, access the Swagger UI at:

**Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

**OpenAPI Specification (JSON)**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Features

### Interactive API Documentation

Swagger UI provides a complete, interactive documentation of all API endpoints:

1. **Customer Management** - All customer CRUD operations
2. **Booking Management** - All booking operations with C++ backend integration

### What You Can Do

#### 1. Explore Endpoints
- View all available endpoints organized by tags
- See request/response schemas
- View example values for all fields
- Understand required vs optional parameters

#### 2. Test Endpoints Directly
- Click "Try it out" on any endpoint
- Fill in parameters
- Execute the request
- See the actual response from the server

#### 3. View Schemas
- Scroll down to the "Schemas" section
- See complete data models for Customer and Booking
- Understand all field types, validations, and constraints

## Quick Start Guide

### Step 1: Create a Customer

1. Navigate to **Customer Management** section
2. Click on `POST /api/customers`
3. Click "Try it out"
4. Use this example request body:

```json
{
  "firstName": "Alice",
  "lastName": "Johnson",
  "email": "alice.johnson@example.com",
  "phone": "+1-555-0200",
  "address": "789 Broadway, Seattle, WA 98101"
}
```

5. Click "Execute"
6. Note the `id` in the response (you'll need it for bookings)

### Step 2: Create a Booking

1. Navigate to **Booking Management** section
2. Click on `POST /api/bookings`
3. Click "Try it out"
4. Use this example request body (replace `customerId` with your customer's ID):

```json
{
  "customerId": 1,
  "serviceType": "Premium Consultation",
  "bookingDateTime": "2025-12-15T14:30:00",
  "totalPrice": 0
}
```

5. Click "Execute"
6. Observe the response with:
   - Calculated `totalPrice` (computed by C++ backend)
   - Status (CONFIRMED or FAILED)
   - `processingResult` with confirmation code

### Step 3: Query Bookings

Try these endpoints to retrieve bookings:

- `GET /api/bookings` - Get all bookings
- `GET /api/bookings/{id}` - Get specific booking
- `GET /api/bookings/customer/{customerId}` - Get customer's bookings
- `GET /api/bookings/status/CONFIRMED` - Get confirmed bookings

## API Endpoint Groups

### Customer Management

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/customers` | POST | Create a new customer |
| `/api/customers` | GET | Get all customers |
| `/api/customers/{id}` | GET | Get customer by ID |
| `/api/customers/email/{email}` | GET | Get customer by email |
| `/api/customers/{id}` | PUT | Update customer |
| `/api/customers/{id}` | DELETE | Delete customer |

### Booking Management

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/bookings` | POST | Create booking (C++ processing) |
| `/api/bookings` | GET | Get all bookings |
| `/api/bookings/{id}` | GET | Get booking by ID |
| `/api/bookings/customer/{customerId}` | GET | Get customer's bookings |
| `/api/bookings/status/{status}` | GET | Get bookings by status |
| `/api/bookings/{id}/status` | PUT | Update booking status |
| `/api/bookings/{id}` | DELETE | Cancel booking |

## Understanding the Response

### Customer Response Example

```json
{
  "id": 1,
  "firstName": "Alice",
  "lastName": "Johnson",
  "email": "alice.johnson@example.com",
  "phone": "+1-555-0200",
  "address": "789 Broadway, Seattle, WA 98101",
  "createdAt": "2025-10-19T21:30:00",
  "updatedAt": "2025-10-19T21:30:00"
}
```

### Booking Response Example

```json
{
  "id": 1,
  "customerId": 1,
  "serviceType": "Premium Consultation",
  "bookingDateTime": "2025-12-15T14:30:00",
  "status": "CONFIRMED",
  "totalPrice": 150.00,
  "processingResult": "SUCCESS: Booking #1 processed for Premium Consultation service on 2025-12-15 14:30:00. Final price: $150.00 | Confirmation: BK-000001-00000001-0057",
  "createdAt": "2025-10-19T21:30:00",
  "updatedAt": "2025-10-19T21:30:00"
}
```

## Field Descriptions

### Customer Fields

- **id**: Auto-generated unique identifier (read-only)
- **firstName**: Customer's first name (required, max 50 chars)
- **lastName**: Customer's last name (required, max 50 chars)
- **email**: Email address, must be unique (required, valid email format)
- **phone**: Phone number (optional, max 20 chars)
- **address**: Physical address (optional, max 255 chars)
- **createdAt**: Creation timestamp (read-only)
- **updatedAt**: Last update timestamp (read-only)

### Booking Fields

- **id**: Auto-generated unique identifier (read-only)
- **customerId**: Reference to customer (required)
- **serviceType**: Type of service (required, e.g., "Premium Consultation")
- **bookingDateTime**: Date and time of booking (required, must be future)
- **status**: Booking status (read-only, set by system)
  - PENDING: Initial state
  - CONFIRMED: Validated by C++ backend
  - PROCESSING: Being processed
  - COMPLETED: Service completed
  - CANCELLED: Cancelled by user
  - FAILED: Failed validation
- **totalPrice**: Final price (read-only, calculated by C++ backend)
- **processingResult**: Processing message with confirmation code (read-only)
- **createdAt**: Creation timestamp (read-only)
- **updatedAt**: Last update timestamp (read-only)

## C++ Backend Integration

When you create a booking, the C++ backend:

1. **Validates Availability**:
   - Booking must be 1+ hours in future
   - Booking must be within 1 year
   - Booking must be during business hours (6 AM - 11 PM)

2. **Calculates Price**:
   - Base price: $50.00
   - Service type multiplier:
     - Basic: 1.0x
     - Standard: 1.5x
     - Premium: 2.5x
   - Weekend bonus: +30% (Saturday/Sunday)
   - Peak hours bonus: +20% (9 AM - 5 PM)

3. **Generates Confirmation Code**:
   - Format: `BK-{customerID}-{bookingID}-{checksum}`
   - Example: `BK-000001-00000001-0057`

## HTTP Status Codes

- **200 OK**: Request successful
- **201 Created**: Resource created successfully
- **204 No Content**: Deletion successful
- **400 Bad Request**: Invalid data or validation failed
- **404 Not Found**: Resource not found

## Tips for Using Swagger UI

1. **Authorization**: This API doesn't require authentication (add it if needed)
2. **Try Example Values**: Click "Try it out" and use provided examples
3. **Schema Validation**: Swagger validates requests against the schema
4. **Response Inspection**: Examine response headers and body
5. **Download Spec**: Export OpenAPI spec from `/v3/api-docs` for use in other tools

## Exporting API Specification

To use the API spec in other tools (Postman, Insomnia, etc.):

1. Download from: `http://localhost:8080/v3/api-docs`
2. Save as `openapi.json`
3. Import into your favorite API client

## Additional Resources

- **README.md**: Complete project documentation
- **API_REFERENCE.md**: Detailed API reference with curl examples
- **PROJECT_STRUCTURE.md**: Project file structure
