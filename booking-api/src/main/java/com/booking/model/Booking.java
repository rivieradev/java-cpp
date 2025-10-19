package com.booking.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Booking entity representing a customer's service booking, processed with C++ backend for pricing and validation")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique identifier of the booking", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "Customer ID is required")
    @Column(name = "customer_id", nullable = false)
    @Schema(description = "ID of the customer making the booking", example = "1", required = true)
    private Long customerId;

    @NotNull(message = "Service type is required")
    @Column(name = "service_type", nullable = false, length = 100)
    @Schema(description = "Type of service being booked (e.g., Premium Consultation, Standard Appointment, Basic Service)", example = "Premium Consultation", required = true)
    private String serviceType;

    @NotNull(message = "Booking date and time is required")
    @Future(message = "Booking date must be in the future")
    @Column(name = "booking_datetime", nullable = false)
    @Schema(description = "Date and time of the booking (must be in future, validated by C++ backend)", example = "2025-12-15T14:30:00", required = true)
    private LocalDateTime bookingDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Schema(description = "Current status of the booking", example = "CONFIRMED", accessMode = Schema.AccessMode.READ_ONLY)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "total_price", nullable = false)
    @Schema(description = "Total price calculated by C++ backend based on service type, day of week, and time", example = "150.00", accessMode = Schema.AccessMode.READ_ONLY)
    private Double totalPrice;

    @Column(name = "processing_result", length = 500)
    @Schema(description = "Result message from C++ backend processing including confirmation code", example = "SUCCESS: Booking #1 processed for Premium Consultation service on 2025-12-15 14:30:00. Final price: $150.00 | Confirmation: BK-000001-00000001-0057", accessMode = Schema.AccessMode.READ_ONLY)
    private String processingResult;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Schema(description = "Timestamp when the booking was created", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "Timestamp when the booking was last updated", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
