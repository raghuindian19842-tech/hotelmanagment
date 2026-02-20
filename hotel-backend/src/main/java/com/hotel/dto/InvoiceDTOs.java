package com.hotel.dto;

import com.hotel.model.Payment;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class InvoiceResponse {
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
public class PaymentSummary {
    private Long paymentId;
    private BigDecimal amount;
    private String method;
    private String transactionRef;
    private LocalDateTime paidAt;
}

@Data
public class PaymentRequest {
    @NotNull @DecimalMin("0.01")
    private BigDecimal amount;
    @NotNull
    private Payment.PaymentMethod method;
    private String transactionRef;
}
