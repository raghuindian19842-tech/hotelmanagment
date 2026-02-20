package com.hotel.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Data;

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
