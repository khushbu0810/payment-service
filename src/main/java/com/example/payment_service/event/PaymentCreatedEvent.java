package com.example.payment_service.event;

import com.example.payment_service.entity.PaymentMethod;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentCreatedEvent {
    private String paymentId;

    private UUID customerId;

    private UUID merchantId;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;
}
