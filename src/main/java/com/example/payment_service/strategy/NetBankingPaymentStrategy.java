package com.example.payment_service.strategy;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NetBankingPaymentStrategy implements PaymentStrategy {

    @Override
    public void process(Payment payment) {
        log.info("Processing Net Banking payment");
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
    }

}
