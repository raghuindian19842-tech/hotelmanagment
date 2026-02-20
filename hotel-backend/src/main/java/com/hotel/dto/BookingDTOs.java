package com.hotel.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingRequest {
    @NotNull
    private Long roomId;
    @NotNull
    private LocalDate checkInDate;
    @NotNull
    private LocalDate checkOutDate;
    @NotNull @Min(1)
    private Integer numGuests;
    private String specialRequests;
}

@Data @Builder
public class BookingResponse {
    private Long bookingId;
    private String confirmationCode;
    private String guestName;
    private String guestEmail;
    private RoomResponse room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Long numNights;
    private Integer numGuests;
    private BigDecimal totalAmount;
    private String status;
    private String specialRequests;
    private LocalDateTime bookingDate;
}

@Data
public class CancelRequest {
    @NotBlank
    private String reason;
}
