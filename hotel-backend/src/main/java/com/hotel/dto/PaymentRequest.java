package com.hotel.dto;

import java.math.BigDecimal;

import com.hotel.model.Payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull @DecimalMin("0.01")
    private BigDecimal amount;
    @NotNull
    private Payment.PaymentMethod method;
    private String transactionRef;
}
