package com.example.payment_service.validator;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;

public final class PaymentStateValidator {

    private PaymentStateValidator(){}

    public static void validateRefund(Payment payment) {
        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Only successful payments can be refunded");
        }
    }

    public static void validateCancellation(Payment payment) {
        if (payment.getPaymentStatus() != PaymentStatus.INITIATED
                && payment.getPaymentStatus() != PaymentStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only initiated or processing payments can be cancelled");
        }
    }
}
