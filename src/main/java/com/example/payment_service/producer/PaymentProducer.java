package com.example.payment_service.producer;

import com.example.payment_service.event.PaymentCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProducer {

    private final KafkaTemplate<String, PaymentCreatedEvent>kafkaTemplate;

    @Value("${payment.topic}")
    private final String PAYMENT_CREATED_TOPIC_NAME;

    public void publishPaymentCreated(PaymentCreatedEvent event) {
        kafkaTemplate.send(
                PAYMENT_CREATED_TOPIC_NAME,
                event.getPaymentId(),
                event);

        log.info("Payment event published {}", event.getPaymentId());
    }
}
