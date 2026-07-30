package com.example.payment_service.dto;

import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class PaymentRequest {

    @NotNull
    private UUID customerId;

    @NotNull
    private UUID merchantId;

    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotNull
    private PaymentMethod paymentMethod;

    @NotNull
    private PaymentType paymentType;

    private String description;

}
