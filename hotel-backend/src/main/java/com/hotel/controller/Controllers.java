package com.hotel.controller;

import com.hotel.dto.*;
import com.hotel.dto.AuthDTOs.*;
import com.hotel.dto.BookingDTOs.*;
import com.hotel.dto.InvoiceDTOs.*;
import com.hotel.dto.RoomDTOs.*;
import com.hotel.model.Room;
import com.hotel.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ── Auth Controller ───────────────────────────────────────────────────────────
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.register(req), "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(req), "Login successful"));
    }
}

// ── Room Controller ───────────────────────────────────────────────────────────
@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
class RoomController {

    private final RoomService roomService;

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<RoomAvailabilityResponse>>> searchRooms(
            @Valid @ModelAttribute RoomSearchRequest req) {
        return ResponseEntity.ok(ApiResponse.success(roomService.searchAvailableRooms(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAllRooms() {
        return ResponseEntity.ok(ApiResponse.success(roomService.getAllRooms()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomResponse>> getRoomById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(
            @Valid @RequestBody RoomRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(roomService.createRoom(req), "Room created"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(
            @PathVariable Long id, @Valid @RequestBody RoomRequest req) {
        return ResponseEntity.ok(ApiResponse.success(roomService.updateRoom(id, req)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','HOUSEKEEPING')")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable Long id, @RequestParam String status) {
        roomService.updateRoomStatus(id, Room.RoomStatus.valueOf(status));
        return ResponseEntity.ok(ApiResponse.success(null, "Room status updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Room deactivated"));
    }
}

// ── Booking Controller ────────────────────────────────────────────────────────
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        bookingService.createBooking(req, user.getUsername()), "Booking confirmed"));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> myBookings(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getMyBookings(user.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getBookingById(id)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable Long id,
            @Valid @RequestBody CancelRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                bookingService.cancelBooking(id, req.getReason(), user.getUsername())));
    }

    @PatchMapping("/{id}/checkin")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Void>> checkIn(@PathVariable Long id) {
        bookingService.checkIn(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Check-in successful"));
    }

    @PatchMapping("/{id}/checkout")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> checkOut(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                bookingService.checkOut(id), "Check-out successful. Invoice generated."));
    }
}

// ── Dashboard Controller ──────────────────────────────────────────────────────
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
class DashboardController {

    private final com.hotel.repository.BookingRepository bookingRepo;
    private final com.hotel.repository.RoomRepository    roomRepo;
    private final com.hotel.repository.HousekeepingTaskRepository hkRepo;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardDTO>> getDashboard() {
        DashboardDTO dto = new DashboardDTO();
        dto.totalRooms     = roomRepo.count();
        dto.occupiedRooms  = bookingRepo.countCheckedIn();
        dto.availableRooms = dto.totalRooms - dto.occupiedRooms;
        dto.todayCheckIns  = bookingRepo.countTodayCheckIns(java.time.LocalDate.now());
        dto.todayCheckOuts = bookingRepo.countTodayCheckOuts(java.time.LocalDate.now());
        dto.pendingHousekeepingTasks = hkRepo.findByStatus(
                com.hotel.model.HousekeepingTask.TaskStatus.PENDING).size();
        return ResponseEntity.ok(ApiResponse.success(dto));
    }
}
