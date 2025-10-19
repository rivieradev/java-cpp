package com.booking.service;

import com.booking.jni.CppBookingProcessor;
import com.booking.model.Booking;
import com.booking.model.BookingStatus;
import com.booking.model.Customer;
import com.booking.repository.BookingRepository;
import com.booking.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CppBookingProcessor cppProcessor;

    @Transactional
    public Booking createBooking(Booking booking) {
        logger.info("Creating booking for customer ID: {}", booking.getCustomerId());

        // Verify customer exists
        Customer customer = customerRepository.findById(booking.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + booking.getCustomerId()));

        // Validate availability using C++
        if (!cppProcessor.validateAvailability(booking.getBookingDateTime())) {
            throw new RuntimeException("Booking time is not available");
        }

        // Calculate price using C++
        double calculatedPrice = cppProcessor.calculatePrice(booking.getServiceType(), booking.getBookingDateTime());
        booking.setTotalPrice(calculatedPrice);

        // Save initial booking
        booking.setStatus(BookingStatus.PENDING);
        Booking savedBooking = bookingRepository.save(booking);

        // Process booking using C++
        String processingResult = cppProcessor.processBooking(
                savedBooking.getId(),
                savedBooking.getServiceType(),
                savedBooking.getBookingDateTime(),
                savedBooking.getTotalPrice()
        );

        // Update booking with processing result
        savedBooking.setProcessingResult(processingResult);

        if (processingResult.startsWith("SUCCESS")) {
            savedBooking.setStatus(BookingStatus.CONFIRMED);
            String confirmationCode = cppProcessor.generateConfirmationCode(
                    savedBooking.getId(),
                    savedBooking.getCustomerId()
            );
            savedBooking.setProcessingResult(processingResult + " | Confirmation: " + confirmationCode);
        } else {
            savedBooking.setStatus(BookingStatus.FAILED);
        }

        return bookingRepository.save(savedBooking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));
    }

    public List<Booking> getBookingsByCustomerId(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    public List<Booking> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }

    @Transactional
    public Booking updateBookingStatus(Long id, BookingStatus newStatus) {
        Booking booking = getBookingById(id);
        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
}
