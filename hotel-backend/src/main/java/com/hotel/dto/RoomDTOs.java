package com.hotel.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class RoomRequest {
    @NotBlank
    private String roomNumber;
    @NotNull @Min(1)
    private Integer floor;
    @NotNull
    private Integer typeId;
    @NotNull @Min(1)
    private Integer capacity;
    @NotNull @DecimalMin("0.01")
    private BigDecimal pricePerNight;
    private String description;
    private String imageUrl;
    private String amenities;
}

@Data @Builder
public class RoomResponse {
    private Long roomId;
    private String roomNumber;
    private Integer floor;
    private String typeName;
    private Integer capacity;
    private BigDecimal pricePerNight;
    private String status;
    private String description;
    private String imageUrl;
    private List<String> amenities;
}

@Data
public class RoomSearchRequest {
    @NotNull
    private LocalDate checkInDate;
    @NotNull
    private LocalDate checkOutDate;
    @NotNull @Min(1)
    private Integer guests;
}

@Data @Builder
public class RoomAvailabilityResponse {
    private Long roomId;
    private String roomNumber;
    private Integer floor;
    private String typeName;
    private Integer capacity;
    private BigDecimal pricePerNight;
    private Long totalNights;
    private BigDecimal estimatedTotal;
    private List<String> amenities;
    private String description;
    private String imageUrl;
}
