package com.hotel.controller;

import com.hotel.dto.ApiResponse;
import com.hotel.dto.DashboardDTO;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.HousekeepingTaskRepository;
import com.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
public class DashboardController {

    private final BookingRepository bookingRepo;
    private final RoomRepository roomRepo;
    private final HousekeepingTaskRepository hkRepo;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardDTO>> getDashboard() {
        DashboardDTO dto = new DashboardDTO();
        dto.totalRooms = roomRepo.count();
        dto.occupiedRooms = bookingRepo.countCheckedIn();
        dto.availableRooms = dto.totalRooms - dto.occupiedRooms;
        dto.todayCheckIns = bookingRepo.countTodayCheckIns(LocalDate.now());
        dto.todayCheckOuts = bookingRepo.countTodayCheckOuts(LocalDate.now());
        dto.pendingHousekeepingTasks = hkRepo.findByStatus(
                com.hotel.model.HousekeepingTask.TaskStatus.PENDING).size();
        return ResponseEntity.ok(ApiResponse.success(dto));
    }
}
