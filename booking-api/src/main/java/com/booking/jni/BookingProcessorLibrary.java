package com.booking.jni;

import com.sun.jna.Library;
import com.sun.jna.Native;

public interface BookingProcessorLibrary extends Library {

    BookingProcessorLibrary INSTANCE = Native.load("bookingprocessor", BookingProcessorLibrary.class);

    double calculateBookingPrice(String serviceType, long bookingTimestamp);

    boolean validateBookingAvailability(long bookingTimestamp);

    String processBooking(long bookingId, String serviceType, long bookingTimestamp, double basePrice);

    String generateConfirmationCode(long bookingId, long customerId);

    void freeString(String str);
}
