package com.hotel.dto;

import com.hotel.model.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ════════════════════════════════════════════════════════════
//  AUTH DTOs
// ════════════════════════════════════════════════════════════

public class AuthDTOs {

    @Data
    public static class LoginRequest {
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 6)
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50)
        private String username;
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 6, max = 100)
        private String password;
        @NotBlank
        private String firstName;
        @NotBlank
        private String lastName;
        @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
        private String phone;
    }

    @Data @Builder
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType = "Bearer";
        private UserSummary user;
    }

    @Data @Builder
    public static class UserSummary {
        private Long userId;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String role;
        private Boolean isVip;
    }
}

// ════════════════════════════════════════════════════════════
//  ROOM DTOs
// ════════════════════════════════════════════════════════════

public class RoomDTOs {

    @Data
    public static class RoomRequest {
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

    @Data @Builder
    public static class RoomResponse {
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

    @Data
    public static class RoomSearchRequest {
        @NotNull
        private LocalDate checkInDate;
        @NotNull
        private LocalDate checkOutDate;
        @NotNull @Min(1)
        private Integer guests;
    }

    @Data @Builder
    public static class RoomAvailabilityResponse {
        private Long roomId;
        private String roomNumber;
        private Integer floor;
        private String typeName;
        private Integer capacity;
        private BigDecimal pricePerNight;
        private Long totalNights;
        private BigDecimal estimatedTotal;
        private List<String> amenities;
        private String description;
        private String imageUrl;
    }
}

// ════════════════════════════════════════════════════════════
//  BOOKING DTOs
// ════════════════════════════════════════════════════════════

public class BookingDTOs {

    @Data
    public static class BookingRequest {
        @NotNull
        private Long roomId;
        @NotNull
        private LocalDate checkInDate;
        @NotNull
        private LocalDate checkOutDate;
        @NotNull @Min(1)
        private Integer numGuests;
        private String specialRequests;
    }

    @Data @Builder
    public static class BookingResponse {
        private Long bookingId;
        private String confirmationCode;
        private String guestName;
        private String guestEmail;
        private RoomDTOs.RoomResponse room;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private Long numNights;
        private Integer numGuests;
        private BigDecimal totalAmount;
        private String status;
        private String specialRequests;
        private LocalDateTime bookingDate;
    }

    @Data
    public static class CancelRequest {
        @NotBlank
        private String reason;
    }
}

// ════════════════════════════════════════════════════════════
//  INVOICE DTOs
// ════════════════════════════════════════════════════════════

public class InvoiceDTOs {

    @Data @Builder
    public static class InvoiceResponse {
        private Long invoiceId;
        private Long bookingId;
        private String confirmationCode;
        private BigDecimal roomCharges;
        private BigDecimal serviceCharges;
        private BigDecimal taxPercent;
        private BigDecimal taxAmount;
        private BigDecimal discountAmount;
        private BigDecimal totalAmount;
        private BigDecimal amountPaid;
        private BigDecimal balanceDue;
        private String status;
        private LocalDateTime invoiceDate;
        private List<PaymentSummary> payments;
    }

    @Data @Builder
    public static class PaymentSummary {
        private Long paymentId;
        private BigDecimal amount;
        private String method;
        private String transactionRef;
        private LocalDateTime paidAt;
    }

    @Data
    public static class PaymentRequest {
        @NotNull @DecimalMin("0.01")
        private BigDecimal amount;
        @NotNull
        private Payment.PaymentMethod method;
        private String transactionRef;
    }
}

// ════════════════════════════════════════════════════════════
//  API RESPONSE WRAPPER
// ════════════════════════════════════════════════════════════

public class ApiResponse<T> {
    private String status;
    private T data;
    private String message;
    private Object error;
    private LocalDateTime timestamp = LocalDateTime.now();

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.status = "success"; r.data = data;
        return r;
    }
    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> r = success(data);
        r.message = message;
        return r;
    }
    public static <T> ApiResponse<T> error(String code, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.status = "error";
        r.error = java.util.Map.of("code", code, "message", message);
        return r;
    }
    // getters
    public String getStatus()       { return status; }
    public T getData()              { return data; }
    public String getMessage()      { return message; }
    public Object getError()        { return error; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

// ════════════════════════════════════════════════════════════
//  DASHBOARD DTO
// ════════════════════════════════════════════════════════════

public class DashboardDTO {
    public long totalRooms;
    public long occupiedRooms;
    public long availableRooms;
    public long todayCheckIns;
    public long todayCheckOuts;
    public BigDecimal todayRevenue;
    public long pendingHousekeepingTasks;
}
