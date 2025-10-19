#!/bin/bash

# API Testing Script for Booking API
BASE_URL="http://localhost:8080/api"

echo "========================================="
echo "Booking API Test Script"
echo "========================================="
echo ""

# Color codes for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Test 1: Get all customers
echo -e "${BLUE}1. Getting all customers...${NC}"
curl -s -X GET "${BASE_URL}/customers" | jq '.'
echo ""
echo ""

# Test 2: Create a new customer
echo -e "${BLUE}2. Creating a new customer...${NC}"
NEW_CUSTOMER=$(curl -s -X POST "${BASE_URL}/customers" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test.user@example.com",
    "phone": "+1-555-9999",
    "address": "999 Test St, TestCity, TC 99999"
  }')
echo "$NEW_CUSTOMER" | jq '.'
CUSTOMER_ID=$(echo "$NEW_CUSTOMER" | jq -r '.id')
echo -e "${GREEN}Created customer with ID: $CUSTOMER_ID${NC}"
echo ""
echo ""

# Test 3: Get customer by ID
echo -e "${BLUE}3. Getting customer by ID ($CUSTOMER_ID)...${NC}"
curl -s -X GET "${BASE_URL}/customers/${CUSTOMER_ID}" | jq '.'
echo ""
echo ""

# Test 4: Get all bookings
echo -e "${BLUE}4. Getting all bookings...${NC}"
curl -s -X GET "${BASE_URL}/bookings" | jq '.'
echo ""
echo ""

# Test 5: Create a new booking (should succeed if date is in future)
echo -e "${BLUE}5. Creating a new booking...${NC}"
# Get a date 7 days from now
FUTURE_DATE=$(date -u -v+7d +"%Y-%m-%dT14:30:00" 2>/dev/null || date -u -d "+7 days" +"%Y-%m-%dT14:30:00" 2>/dev/null)
NEW_BOOKING=$(curl -s -X POST "${BASE_URL}/bookings" \
  -H "Content-Type: application/json" \
  -d "{
    \"customerId\": ${CUSTOMER_ID},
    \"serviceType\": \"Premium Consultation\",
    \"bookingDateTime\": \"${FUTURE_DATE}\",
    \"totalPrice\": 0
  }")
echo "$NEW_BOOKING" | jq '.'
BOOKING_ID=$(echo "$NEW_BOOKING" | jq -r '.id')
echo -e "${GREEN}Created booking with ID: $BOOKING_ID${NC}"
echo ""
echo ""

# Test 6: Get booking by ID
echo -e "${BLUE}6. Getting booking by ID ($BOOKING_ID)...${NC}"
curl -s -X GET "${BASE_URL}/bookings/${BOOKING_ID}" | jq '.'
echo ""
echo ""

# Test 7: Get bookings by customer ID
echo -e "${BLUE}7. Getting bookings for customer ID ($CUSTOMER_ID)...${NC}"
curl -s -X GET "${BASE_URL}/bookings/customer/${CUSTOMER_ID}" | jq '.'
echo ""
echo ""

# Test 8: Get bookings by status
echo -e "${BLUE}8. Getting bookings with status CONFIRMED...${NC}"
curl -s -X GET "${BASE_URL}/bookings/status/CONFIRMED" | jq '.'
echo ""
echo ""

# Test 9: Update booking status
echo -e "${BLUE}9. Updating booking status to COMPLETED...${NC}"
curl -s -X PUT "${BASE_URL}/bookings/${BOOKING_ID}/status?status=COMPLETED" | jq '.'
echo ""
echo ""

# Test 10: Cancel booking
echo -e "${BLUE}10. Cancelling booking...${NC}"
curl -s -X DELETE "${BASE_URL}/bookings/${BOOKING_ID}"
echo -e "${GREEN}Booking cancelled${NC}"
echo ""
echo ""

# Test 11: Verify booking was cancelled
echo -e "${BLUE}11. Verifying booking was cancelled...${NC}"
curl -s -X GET "${BASE_URL}/bookings/${BOOKING_ID}" | jq '.'
echo ""
echo ""

echo "========================================="
echo "Testing complete!"
echo "========================================="
