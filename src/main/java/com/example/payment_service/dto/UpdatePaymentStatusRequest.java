package com.example.payment_service.dto;

import com.example.payment_service.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UpdatePaymentStatusRequest {

    @NotNull
    private PaymentStatus paymentStatus;
}
