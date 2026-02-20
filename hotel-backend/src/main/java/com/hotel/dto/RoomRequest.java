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

