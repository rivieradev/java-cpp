#include "BookingProcessor.h"
#include <cstring>
#include <cstdlib>
#include <sstream>
#include <iomanip>
#include <algorithm>
#include <chrono>

// Price multipliers for different service types
const double BASE_PRICE = 50.0;
const double PREMIUM_MULTIPLIER = 2.5;
const double STANDARD_MULTIPLIER = 1.5;
const double BASIC_MULTIPLIER = 1.0;

// Weekend and peak hours multiplier
const double WEEKEND_MULTIPLIER = 1.3;
const double PEAK_HOUR_MULTIPLIER = 1.2;

extern "C" {

    double calculateBookingPrice(const char* serviceType, long long bookingTimestamp) {
        double price = BASE_PRICE;
        std::string service(serviceType);

        // Convert to lowercase for comparison
        std::transform(service.begin(), service.end(), service.begin(), ::tolower);

        // Apply service type multiplier
        if (service.find("premium") != std::string::npos) {
            price *= PREMIUM_MULTIPLIER;
        } else if (service.find("standard") != std::string::npos) {
            price *= STANDARD_MULTIPLIER;
        } else {
            price *= BASIC_MULTIPLIER;
        }

        // Convert timestamp to time structure
        time_t rawTime = static_cast<time_t>(bookingTimestamp);
        struct tm* timeInfo = localtime(&rawTime);

        // Apply weekend multiplier
        int dayOfWeek = timeInfo->tm_wday;
        if (dayOfWeek == 0 || dayOfWeek == 6) { // Sunday or Saturday
            price *= WEEKEND_MULTIPLIER;
        }

        // Apply peak hours multiplier (9 AM - 5 PM)
        int hour = timeInfo->tm_hour;
        if (hour >= 9 && hour <= 17) {
            price *= PEAK_HOUR_MULTIPLIER;
        }

        return price;
    }

    bool validateBookingAvailability(long long bookingTimestamp) {
        // Get current time
        auto now = std::chrono::system_clock::now();
        auto nowTimestamp = std::chrono::system_clock::to_time_t(now);

        // Booking must be at least 1 hour in the future
        if (bookingTimestamp <= nowTimestamp + 3600) {
            return false;
        }

        // Booking must be within 1 year
        if (bookingTimestamp > nowTimestamp + (365 * 24 * 3600)) {
            return false;
        }

        // Convert to time structure
        time_t rawTime = static_cast<time_t>(bookingTimestamp);
        struct tm* timeInfo = localtime(&rawTime);

        // Check if booking is during business hours (6 AM - 11 PM)
        int hour = timeInfo->tm_hour;
        if (hour < 6 || hour >= 23) {
            return false;
        }

        return true;
    }

    const char* processBooking(long long bookingId, const char* serviceType,
                               long long bookingTimestamp, double basePrice) {
        std::ostringstream result;

        // Validate availability
        if (!validateBookingAvailability(bookingTimestamp)) {
            result << "FAILED: Booking time not available. Must be 1+ hours in future, "
                   << "within 1 year, and during business hours (6 AM - 11 PM).";
        } else {
            // Calculate final price
            double finalPrice = calculateBookingPrice(serviceType, bookingTimestamp);

            // Format timestamp
            time_t rawTime = static_cast<time_t>(bookingTimestamp);
            struct tm* timeInfo = localtime(&rawTime);
            char timeBuffer[80];
            strftime(timeBuffer, sizeof(timeBuffer), "%Y-%m-%d %H:%M:%S", timeInfo);

            result << "SUCCESS: Booking #" << bookingId
                   << " processed for " << serviceType
                   << " service on " << timeBuffer
                   << ". Final price: $" << std::fixed << std::setprecision(2) << finalPrice;
        }

        // Allocate memory for result string
        char* resultStr = new char[result.str().length() + 1];
        strcpy(resultStr, result.str().c_str());
        return resultStr;
    }

    const char* generateConfirmationCode(long long bookingId, long long customerId) {
        std::ostringstream code;

        // Generate confirmation code: BK-<customerID>-<bookingID>-<checksum>
        long long checksum = (bookingId * 17 + customerId * 23) % 10000;

        code << "BK-" << std::setw(6) << std::setfill('0') << customerId
             << "-" << std::setw(8) << std::setfill('0') << bookingId
             << "-" << std::setw(4) << std::setfill('0') << checksum;

        // Allocate memory for result string
        char* codeStr = new char[code.str().length() + 1];
        strcpy(codeStr, code.str().c_str());
        return codeStr;
    }

    void freeString(const char* str) {
        delete[] str;
    }

}
