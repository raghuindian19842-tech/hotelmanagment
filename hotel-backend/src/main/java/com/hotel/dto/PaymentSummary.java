package com.hotel.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.hotel.model.Payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data @Builder
public class PaymentSummary {
    private Long paymentId;
    private BigDecimal amount;
    private String method;
    private String transactionRef;
    private LocalDateTime paidAt;
}

