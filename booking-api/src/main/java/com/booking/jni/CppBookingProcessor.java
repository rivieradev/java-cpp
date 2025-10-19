package com.booking.jni;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class CppBookingProcessor {

    private static final Logger logger = LoggerFactory.getLogger(CppBookingProcessor.class);

    private final BookingProcessorLibrary library;

    public CppBookingProcessor() {
        try {
            this.library = BookingProcessorLibrary.INSTANCE;
            logger.info("Successfully loaded C++ BookingProcessor library");
        } catch (UnsatisfiedLinkError e) {
            logger.error("Failed to load C++ BookingProcessor library", e);
            throw new RuntimeException("Failed to load C++ BookingProcessor library", e);
        }
    }

    public double calculatePrice(String serviceType, LocalDateTime bookingDateTime) {
        long timestamp = bookingDateTime.toEpochSecond(ZoneOffset.UTC);
        return library.calculateBookingPrice(serviceType, timestamp);
    }

    public boolean validateAvailability(LocalDateTime bookingDateTime) {
        long timestamp = bookingDateTime.toEpochSecond(ZoneOffset.UTC);
        return library.validateBookingAvailability(timestamp);
    }

    public String processBooking(Long bookingId, String serviceType,
                                 LocalDateTime bookingDateTime, Double basePrice) {
        long timestamp = bookingDateTime.toEpochSecond(ZoneOffset.UTC);
        return library.processBooking(bookingId, serviceType, timestamp, basePrice);
    }

    public String generateConfirmationCode(Long bookingId, Long customerId) {
        return library.generateConfirmationCode(bookingId, customerId);
    }
}
