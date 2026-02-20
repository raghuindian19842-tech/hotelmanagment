package com.hotel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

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