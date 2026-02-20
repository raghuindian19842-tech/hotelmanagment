package com.hotel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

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

