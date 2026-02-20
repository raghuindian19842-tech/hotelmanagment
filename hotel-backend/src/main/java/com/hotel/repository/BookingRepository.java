package com.hotel.repository;

import com.hotel.model.Booking;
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
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser_UserId(Long userId);

    Page<Booking> findByStatus(Booking.BookingStatus status, Pageable pageable);

    Optional<Booking> findByConfirmationCode(String code);

    @Query("""
        SELECT b FROM Booking b
        WHERE b.room.roomId = :roomId
          AND b.status NOT IN ('CANCELLED','CHECKED_OUT','NO_SHOW')
          AND b.checkInDate  < :checkOut
          AND b.checkOutDate > :checkIn
        """)
    List<Booking> findConflictingBookings(
        @Param("roomId")   Long roomId,
        @Param("checkIn")  LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut
    );

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'CHECKED_IN'")
    long countCheckedIn();

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.checkInDate = :today AND b.status = 'CONFIRMED'")
    long countTodayCheckIns(@Param("today") LocalDate today);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.checkOutDate = :today AND b.status = 'CHECKED_IN'")
    long countTodayCheckOuts(@Param("today") LocalDate today);
}
