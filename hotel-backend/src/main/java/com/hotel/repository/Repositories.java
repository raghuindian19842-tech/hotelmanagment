package com.hotel.repository;

import com.hotel.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// ── User ─────────────────────────────────────────────────────────────────────
@Repository
interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    List<User> findByRole(User.Role role);
}

// ── Room ─────────────────────────────────────────────────────────────────────
@Repository
interface RoomRepository extends JpaRepository<Room, Long> {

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

// ── RoomType ──────────────────────────────────────────────────────────────────
@Repository
interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {}

// ── Booking ───────────────────────────────────────────────────────────────────
@Repository
interface BookingRepository extends JpaRepository<Booking, Long> {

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

// ── Invoice ───────────────────────────────────────────────────────────────────
@Repository
interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByBooking_BookingId(Long bookingId);
}

// ── Payment ───────────────────────────────────────────────────────────────────
@Repository
interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByInvoice_InvoiceId(Long invoiceId);
}

// ── HousekeepingTask ──────────────────────────────────────────────────────────
@Repository
interface HousekeepingTaskRepository extends JpaRepository<HousekeepingTask, Long> {
    List<HousekeepingTask> findByStatus(HousekeepingTask.TaskStatus status);
    List<HousekeepingTask> findByAssignedTo_UserId(Long userId);
    List<HousekeepingTask> findByRoom_RoomId(Long roomId);
}
