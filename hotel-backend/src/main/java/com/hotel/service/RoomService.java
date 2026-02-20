package com.hotel.service;

import com.hotel.dto.RoomAvailabilityResponse;
import com.hotel.dto.RoomRequest;
import com.hotel.dto.RoomResponse;
import com.hotel.dto.RoomSearchRequest;
import com.hotel.model.*;
import com.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;

    public List<RoomAvailabilityResponse> searchAvailableRooms(RoomSearchRequest req) {
        if (!req.getCheckOutDate().isAfter(req.getCheckInDate()))
            throw new IllegalArgumentException("Check-out must be after check-in");

        long nights = ChronoUnit.DAYS.between(req.getCheckInDate(), req.getCheckOutDate());

        return roomRepository.findAvailableRooms(req.getCheckInDate(), req.getCheckOutDate(), req.getGuests())
                .stream()
                .map(r -> RoomAvailabilityResponse.builder()
                        .roomId(r.getRoomId())
                        .roomNumber(r.getRoomNumber())
                        .floor(r.getFloor())
                        .typeName(r.getRoomType().getTypeName())
                        .capacity(r.getCapacity())
                        .pricePerNight(r.getPricePerNight())
                        .totalNights(nights)
                        .estimatedTotal(r.getPricePerNight().multiply(BigDecimal.valueOf(nights)))
                        .amenities(parseAmenities(r.getAmenities()))
                        .description(r.getDescription())
                        .imageUrl(r.getImageUrl())
                        .build())
                .collect(Collectors.toList());
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findByIsActiveTrue()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public RoomResponse getRoomById(Long id) {
        Room r = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found: " + id));
        return mapToResponse(r);
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest req) {
        RoomType type = roomTypeRepository.findById(req.getTypeId())
                .orElseThrow(() -> new RuntimeException("Room type not found"));

        Room room = Room.builder()
                .roomNumber(req.getRoomNumber())
                .floor(req.getFloor())
                .roomType(type)
                .capacity(req.getCapacity())
                .pricePerNight(req.getPricePerNight())
                .description(req.getDescription())
                .imageUrl(req.getImageUrl())
                .amenities(req.getAmenities())
                .build();

        return mapToResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest req) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        RoomType type = roomTypeRepository.findById(req.getTypeId())
                .orElseThrow(() -> new RuntimeException("Room type not found"));

        room.setRoomNumber(req.getRoomNumber());
        room.setFloor(req.getFloor());
        room.setRoomType(type);
        room.setCapacity(req.getCapacity());
        room.setPricePerNight(req.getPricePerNight());
        room.setDescription(req.getDescription());
        room.setImageUrl(req.getImageUrl());
        room.setAmenities(req.getAmenities());

        return mapToResponse(roomRepository.save(room));
    }

    @Transactional
    public void updateRoomStatus(Long id, Room.RoomStatus status) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        room.setStatus(status);
        roomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        room.setIsActive(false);
        roomRepository.save(room);
    }

    private RoomResponse mapToResponse(Room r) {
        return RoomResponse.builder()
                .roomId(r.getRoomId())
                .roomNumber(r.getRoomNumber())
                .floor(r.getFloor())
                .typeName(r.getRoomType().getTypeName())
                .capacity(r.getCapacity())
                .pricePerNight(r.getPricePerNight())
                .status(r.getStatus().name())
                .description(r.getDescription())
                .imageUrl(r.getImageUrl())
                .amenities(parseAmenities(r.getAmenities()))
                .build();
    }

    private List<String> parseAmenities(String amenities) {
        if (amenities == null || amenities.isBlank()) return List.of();
        return Arrays.asList(amenities.split(","));
    }
}

