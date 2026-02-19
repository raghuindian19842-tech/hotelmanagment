package com.hotel.service;

import com.hotel.dto.BookingDTOs.*;
import com.hotel.dto.InvoiceDTOs.*;
import com.hotel.model.*;
import com.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository    bookingRepository;
    private final RoomRepository       roomRepository;
    private final UserRepository       userRepository;
    private final InvoiceRepository    invoiceRepository;
    private final HousekeepingTaskRepository housekeepingRepo;
    private final EmailService         emailService;

    @Transactional
    public BookingResponse createBooking(BookingRequest req, String userEmail) {
        // Validate dates
        if (!req.getCheckOutDate().isAfter(req.getCheckInDate()))
            throw new IllegalArgumentException("Check-out must be after check-in");
        if (req.getCheckInDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in date cannot be in the past");

        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check availability
        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                room.getRoomId(), req.getCheckInDate(), req.getCheckOutDate());
        if (!conflicts.isEmpty())
            throw new IllegalStateException("Room is not available for selected dates");

        long nights = ChronoUnit.DAYS.between(req.getCheckInDate(), req.getCheckOutDate());
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .checkInDate(req.getCheckInDate())
                .checkOutDate(req.getCheckOutDate())
                .numGuests(req.getNumGuests())
                .status(Booking.BookingStatus.CONFIRMED)
                .confirmationCode(generateConfirmationCode())
                .specialRequests(req.getSpecialRequests())
                .totalAmount(total)
                .build();

        booking = bookingRepository.save(booking);
        emailService.sendBookingConfirmation(booking);

        return mapToResponse(booking, nights);
    }

    @Transactional
    public void checkIn(Long bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED)
            throw new IllegalStateException("Only CONFIRMED bookings can be checked in");

        booking.setStatus(Booking.BookingStatus.CHECKED_IN);
        booking.getRoom().setStatus(Room.RoomStatus.OCCUPIED);
        bookingRepository.save(booking);
    }

    @Transactional
    public InvoiceResponse checkOut(Long bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        if (booking.getStatus() != Booking.BookingStatus.CHECKED_IN)
            throw new IllegalStateException("Only CHECKED_IN bookings can be checked out");

        booking.setStatus(Booking.BookingStatus.CHECKED_OUT);
        booking.getRoom().setStatus(Room.RoomStatus.CLEANING);

        // Create invoice
        Invoice invoice = generateInvoice(booking);

        // Create housekeeping task
        HousekeepingTask task = HousekeepingTask.builder()
                .room(booking.getRoom())
                .taskType(HousekeepingTask.TaskType.CLEANING)
                .priority(HousekeepingTask.Priority.HIGH)
                .notes("Post checkout cleaning — room " + booking.getRoom().getRoomNumber())
                .build();
        housekeepingRepo.save(task);

        bookingRepository.save(booking);
        emailService.sendInvoice(booking.getUser(), invoice);

        return mapInvoiceToResponse(invoice);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String reason, String userEmail) {
        Booking booking = getBookingOrThrow(bookingId);

        if (booking.getStatus() == Booking.BookingStatus.CHECKED_IN ||
            booking.getStatus() == Booking.BookingStatus.CHECKED_OUT)
            throw new IllegalStateException("Cannot cancel a booking that is already checked in/out");

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(reason);

        bookingRepository.save(booking);

        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        return mapToResponse(booking, nights);
    }

    public List<BookingResponse> getMyBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUser_UserId(user.getUserId())
                .stream()
                .map(b -> mapToResponse(b,
                    ChronoUnit.DAYS.between(b.getCheckInDate(), b.getCheckOutDate())))
                .collect(Collectors.toList());
    }

    public BookingResponse getBookingById(Long bookingId) {
        Booking b = getBookingOrThrow(bookingId);
        return mapToResponse(b, ChronoUnit.DAYS.between(b.getCheckInDate(), b.getCheckOutDate()));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Invoice generateInvoice(Booking booking) {
        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal roomCharges = booking.getRoom().getPricePerNight()
                .multiply(BigDecimal.valueOf(nights));
        BigDecimal taxRate = new BigDecimal("0.18");
        BigDecimal taxAmount = roomCharges.multiply(taxRate)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal total = roomCharges.add(taxAmount);

        Invoice invoice = Invoice.builder()
                .booking(booking)
                .roomCharges(roomCharges)
                .taxAmount(taxAmount)
                .totalAmount(total)
                .build();

        return invoiceRepository.save(invoice);
    }

    private Booking getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
    }

    private String generateConfirmationCode() {
        return "OHMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BookingResponse mapToResponse(Booking b, long nights) {
        return BookingResponse.builder()
                .bookingId(b.getBookingId())
                .confirmationCode(b.getConfirmationCode())
                .guestName(b.getUser().getFirstName() + " " + b.getUser().getLastName())
                .guestEmail(b.getUser().getEmail())
                .checkInDate(b.getCheckInDate())
                .checkOutDate(b.getCheckOutDate())
                .numNights(nights)
                .numGuests(b.getNumGuests())
                .totalAmount(b.getTotalAmount())
                .status(b.getStatus().name())
                .specialRequests(b.getSpecialRequests())
                .bookingDate(b.getBookingDate())
                .build();
    }

    private InvoiceResponse mapInvoiceToResponse(Invoice inv) {
        return InvoiceResponse.builder()
                .invoiceId(inv.getInvoiceId())
                .bookingId(inv.getBooking().getBookingId())
                .confirmationCode(inv.getBooking().getConfirmationCode())
                .roomCharges(inv.getRoomCharges())
                .serviceCharges(inv.getServiceCharges())
                .taxPercent(inv.getTaxPercent())
                .taxAmount(inv.getTaxAmount())
                .discountAmount(inv.getDiscountAmount())
                .totalAmount(inv.getTotalAmount())
                .amountPaid(inv.getAmountPaid())
                .balanceDue(inv.getTotalAmount().subtract(inv.getAmountPaid()))
                .status(inv.getStatus().name())
                .invoiceDate(inv.getInvoiceDate())
                .build();
    }
}
