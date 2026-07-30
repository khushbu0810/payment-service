package com.example.payment_service.strategy;

import com.example.payment_service.entity.Payment;

public interface PaymentStrategy {

    void process(Payment payment);
}
