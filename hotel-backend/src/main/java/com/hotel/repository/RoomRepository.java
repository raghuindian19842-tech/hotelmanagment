package com.hotel.repository;

import com.hotel.model.Room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByIsActiveTrue();

    Page<Room> findByIsActiveTrue(Pageable pageable);

    @Query("""
        SELECT r FROM Room r
        WHERE r.isActive = true
          AND r.capacity >= :guests
          AND r.status = 'AVAILABLE'
          AND r.roomId NOT IN (
              SELECT b.room.roomId FROM Booking b
              WHERE b.status NOT IN ('CANCELLED','CHECKED_OUT','NO_SHOW')
                AND b.checkInDate  < :checkOut
                AND b.checkOutDate > :checkIn
          )
        ORDER BY r.pricePerNight ASC
        """)
    List<Room> findAvailableRooms(
        @Param("checkIn")  LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut,
        @Param("guests")   int guests
    );

    Optional<Room> findByRoomNumber(String roomNumber);
}
