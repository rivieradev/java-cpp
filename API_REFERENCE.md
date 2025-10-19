# Booking API Reference

Quick reference guide for all API endpoints.

## Base URL
```
http://localhost:8080/api
```

## Customer Endpoints

### Create Customer
```bash
POST /customers
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0101",
  "address": "123 Main St, City, State 12345"
}

Response: 201 Created
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0101",
  "address": "123 Main St, City, State 12345",
  "createdAt": "2025-10-19T21:30:00",
  "updatedAt": "2025-10-19T21:30:00"
}
```

### Get All Customers
```bash
GET /customers

Response: 200 OK
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    ...
  }
]
```

### Get Customer by ID
```bash
GET /customers/{id}

Response: 200 OK
{
  "id": 1,
  "firstName": "John",
  ...
}
```

### Get Customer by Email
```bash
GET /customers/email/{email}

Response: 200 OK
{
  "id": 1,
  "email": "john.doe@example.com",
  ...
}
```

### Update Customer
```bash
PUT /customers/{id}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0999",
  "address": "456 New Address"
}

Response: 200 OK
```

### Delete Customer
```bash
DELETE /customers/{id}

Response: 204 No Content
```

## Booking Endpoints

### Create Booking
```bash
POST /bookings
Content-Type: application/json

{
  "customerId": 1,
  "serviceType": "Premium Consultation",
  "bookingDateTime": "2025-12-15T14:30:00",
  "totalPrice": 0
}

Response: 201 Created
{
  "id": 1,
  "customerId": 1,
  "serviceType": "Premium Consultation",
  "bookingDateTime": "2025-12-15T14:30:00",
  "status": "CONFIRMED",
  "totalPrice": 150.0,
  "processingResult": "SUCCESS: Booking #1 processed... | Confirmation: BK-000001-00000001-0057",
  "createdAt": "2025-10-19T21:30:00",
  "updatedAt": "2025-10-19T21:30:00"
}
```

**Note**: `totalPrice` is calculated by the C++ backend based on:
- Service type (Basic, Standard, Premium)
- Day of week (weekend +30%)
- Time of day (peak hours 9 AM-5 PM +20%)

### Get All Bookings
```bash
GET /bookings

Response: 200 OK
[
  {
    "id": 1,
    "customerId": 1,
    ...
  }
]
```

### Get Booking by ID
```bash
GET /bookings/{id}

Response: 200 OK
{
  "id": 1,
  "customerId": 1,
  ...
}
```

### Get Bookings by Customer
```bash
GET /bookings/customer/{customerId}

Response: 200 OK
[
  {
    "id": 1,
    "customerId": 1,
    ...
  }
]
```

### Get Bookings by Status
```bash
GET /bookings/status/{status}

Response: 200 OK
[
  {
    "id": 1,
    "status": "CONFIRMED",
    ...
  }
]
```

**Valid Status Values**:
- `PENDING` - Initial state
- `CONFIRMED` - Booking confirmed by C++ processor
- `PROCESSING` - Being processed
- `COMPLETED` - Service completed
- `CANCELLED` - Cancelled by user
- `FAILED` - Failed validation or processing

### Update Booking Status
```bash
PUT /bookings/{id}/status?status=COMPLETED

Response: 200 OK
{
  "id": 1,
  "status": "COMPLETED",
  ...
}
```

### Cancel Booking
```bash
DELETE /bookings/{id}

Response: 204 No Content
```
**Note**: This marks the booking as CANCELLED rather than deleting it.

## Service Types

The system recognizes the following service types with different pricing:

- **Premium** services: 2.5x base price
- **Standard** services: 1.5x base price
- **Basic** services: 1.0x base price

Examples:
- "Premium Consultation"
- "Standard Appointment"
- "Basic Service"
- "Premium Package"

## C++ Backend Processing

The C++ backend performs the following validations and calculations:

### Availability Rules
- ✓ Booking must be at least 1 hour in the future
- ✓ Booking must be within 1 year
- ✓ Booking must be during business hours (6 AM - 11 PM)

### Price Calculation
Base price: $50.00

Multipliers:
- Service type: 1.0x (Basic), 1.5x (Standard), 2.5x (Premium)
- Weekend: +30% (Saturday/Sunday)
- Peak hours: +20% (9 AM - 5 PM)

**Example**: Premium service on Saturday at 2 PM
- Base: $50.00
- Premium (2.5x): $125.00
- Weekend (1.3x): $162.50
- Peak hour (1.2x): $195.00

### Confirmation Code Format
```
BK-{customerID}-{bookingID}-{checksum}
Example: BK-000001-00000001-0057
```

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2025-10-19T21:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed"
}
```

### 404 Not Found
```json
{
  "timestamp": "2025-10-19T21:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer not found with ID: 999"
}
```

## Example curl Commands

### Create a customer and booking
```bash
# Create customer
CUSTOMER=$(curl -s -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Alice","lastName":"Smith","email":"alice@example.com","phone":"+1-555-0200"}')

CUSTOMER_ID=$(echo $CUSTOMER | jq -r '.id')

# Create booking
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d "{\"customerId\":${CUSTOMER_ID},\"serviceType\":\"Premium Consultation\",\"bookingDateTime\":\"2025-12-15T14:30:00\",\"totalPrice\":0}"
```

### Query bookings
```bash
# Get all bookings
curl http://localhost:8080/api/bookings

# Get confirmed bookings
curl http://localhost:8080/api/bookings/status/CONFIRMED

# Get bookings for customer 1
curl http://localhost:8080/api/bookings/customer/1
```

### Update and cancel
```bash
# Update booking status
curl -X PUT "http://localhost:8080/api/bookings/1/status?status=COMPLETED"

# Cancel booking
curl -X DELETE http://localhost:8080/api/bookings/1
```
