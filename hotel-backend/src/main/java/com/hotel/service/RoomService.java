package com.hotel.service;

import com.hotel.dto.RoomDTOs.*;
import com.hotel.model.*;
import com.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// ── Room Service ──────────────────────────────────────────────────────────────
@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository     roomRepository;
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

// ── Email Service ─────────────────────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Slf4j
class EmailService {

    private final JavaMailSender mailSender;

    public void sendBookingConfirmation(Booking booking) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(booking.getUser().getEmail());
            msg.setSubject("Booking Confirmed - " + booking.getConfirmationCode());
            msg.setText(String.format("""
                Dear %s,

                Your booking has been confirmed!

                Confirmation Code : %s
                Room              : %s (%s)
                Check-In          : %s
                Check-Out         : %s
                Total Amount      : ₹%.2f

                Thank you for choosing us!
                Hotel Management Team
                """,
                booking.getUser().getFirstName(),
                booking.getConfirmationCode(),
                booking.getRoom().getRoomNumber(),
                booking.getRoom().getRoomType().getTypeName(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getTotalAmount()
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Failed to send confirmation email for booking {}", booking.getBookingId(), e);
        }
    }

    public void sendInvoice(User user, Invoice invoice) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(user.getEmail());
            msg.setSubject("Invoice - " + invoice.getBooking().getConfirmationCode());
            msg.setText(String.format("""
                Dear %s,

                Your invoice is ready.

                Booking Code    : %s
                Room Charges    : ₹%.2f
                Tax (18%%)       : ₹%.2f
                Total Amount    : ₹%.2f

                Thank you for staying with us!
                Hotel Management Team
                """,
                user.getFirstName(),
                invoice.getBooking().getConfirmationCode(),
                invoice.getRoomCharges(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount()
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Failed to send invoice email for invoice {}", invoice.getInvoiceId(), e);
        }
    }
}
