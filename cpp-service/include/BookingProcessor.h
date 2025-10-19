#ifndef BOOKING_PROCESSOR_H
#define BOOKING_PROCESSOR_H

#include <string>
#include <ctime>

extern "C" {
    // Calculate booking price based on service type and datetime
    double calculateBookingPrice(const char* serviceType, long long bookingTimestamp);

    // Validate booking availability
    bool validateBookingAvailability(long long bookingTimestamp);

    // Process booking and return result message
    const char* processBooking(long long bookingId, const char* serviceType,
                               long long bookingTimestamp, double basePrice);

    // Generate booking confirmation code
    const char* generateConfirmationCode(long long bookingId, long long customerId);

    // Free allocated string memory
    void freeString(const char* str);
}

#endif // BOOKING_PROCESSOR_H
