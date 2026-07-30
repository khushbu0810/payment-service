package com.example.payment_service.service;

import com.example.payment_service.client.CustomerClient;
import com.example.payment_service.client.MerchantClient;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.dto.PaymentSearchRequest;
import com.example.payment_service.dto.UpdatePaymentStatusRequest;
import com.example.payment_service.dto.client.CustomerDto;
import com.example.payment_service.dto.client.MerchantDto;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;
import com.example.payment_service.event.PaymentCreatedEvent;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.factory.PaymentStrategyFactory;
import com.example.payment_service.mapper.PaymentMapper;
import com.example.payment_service.producer.PaymentProducer;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.specification.PaymentSpecification;
import com.example.payment_service.strategy.PaymentStrategy;
import com.example.payment_service.validator.PaymentStateValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerClient customerClient;
    private final MerchantClient merchantClient;

    private final PaymentStrategyFactory paymentStrategyFactory;

    private final PaymentProducer paymentProducer;

    private String generatePaymentId() {
        long count = paymentRepository.count() + 1;
        return String.format("PAY%06d", count);
    }

    @Override
    public PaymentResponse makePayment(PaymentRequest request) {

        log.info("Initiating payment for customer {}", request.getCustomerId());

        //Validating Customer
        CustomerDto customer = customerClient.getCustomer(
                request.getCustomerId());

        if (!"ACTIVE".equals(customer.getStatus())) {
            throw new IllegalStateException("Customer is inactive");
        }
        //Validating Merchant
        MerchantDto merchant = merchantClient.getMerchant(
                request.getMerchantId());

        if (!"ACTIVE".equals(merchant.getStatus())) {
            throw new IllegalStateException("Merchant is inactive");
        }

        Payment payment = PaymentMapper.toEntity(request);
        payment.setPaymentId(generatePaymentId());

        //Payment Strategy
        PaymentStrategy strategy =
                paymentStrategyFactory.getStrategy(
                        payment.getPaymentMethod());
        strategy.process(payment);

        Payment saved = paymentRepository.save(payment);

        log.info("Payment {} saved successfully", saved.getPaymentId());

        //creating event
        PaymentCreatedEvent event = PaymentCreatedEvent.builder()
                .paymentId(saved.getPaymentId())
                .customerId(saved.getCustomerId())
                .merchantId(saved.getMerchantId())
                .amount(saved.getAmount())
                .paymentMethod(saved.getPaymentMethod())
                .build();

        paymentProducer.publishPaymentCreated(event);

        log.info("Payment event published for {}", saved.getPaymentId());

        return PaymentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(UUID id) {
        Payment payment = paymentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));
        return PaymentMapper.toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByPaymentId(String paymentId) {
        Payment payment = paymentRepository.findByPaymentIdAndDeletedFalse(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));
        return PaymentMapper.toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getAllPayments(Pageable pageable) {
        return paymentRepository.findAllByDeletedFalse(pageable)
                .map(PaymentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByCustomer(UUID customerId, Pageable pageable) {
        return paymentRepository.findByCustomerIdAndDeletedFalse(customerId, pageable)
                .map(PaymentMapper::toResponse);

    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByMerchant(UUID merchantId, Pageable pageable) {
        return paymentRepository.findByMerchantIdAndDeletedFalse(merchantId, pageable)
                .map(PaymentMapper::toResponse);

    }

    @Override
    public PaymentResponse updatePaymentStatus(UUID id, UpdatePaymentStatusRequest request) {
        Payment payment = paymentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found"));

        payment.setPaymentStatus(request.getPaymentStatus());
        Payment updated = paymentRepository.save(payment);

        return PaymentMapper.toResponse(updated);
    }

    @Override
    public PaymentResponse cancelPayment(UUID id) {

        Payment payment = paymentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        PaymentStateValidator.validateCancellation(payment);
        payment.setPaymentStatus(PaymentStatus.CANCELLED);
        Payment updated = paymentRepository.save(payment);

        log.info("Payment {} cancelled", payment.getPaymentId());

        return PaymentMapper.toResponse(updated);
    }

    @Override
    public PaymentResponse refundPayment(UUID id) {

        Payment payment = paymentRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found"));

        PaymentStateValidator.validateRefund(payment);
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        Payment updated = paymentRepository.save(payment);

        log.info("Payment {} refunded", payment.getPaymentId());

        return PaymentMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> searchPayments(PaymentSearchRequest request, Pageable pageable) {
        Specification<Payment> specification =
                Specification.where(PaymentSpecification.isNotDeleted())
                        .and(PaymentSpecification.hasCustomer(request.getCustomerId()))
                        .and(PaymentSpecification.hasMerchant(request.getMerchantId()))
                        .and(PaymentSpecification.hasStatus(request.getPaymentStatus()))
                        .and(PaymentSpecification.hasMethod(request.getPaymentMethod()))
                        .and(PaymentSpecification.amountGreaterThan(request.getMinAmount()))
                        .and(PaymentSpecification.amountLessThan(request.getMaxAmount()))
                        .and(PaymentSpecification.paymentDate(request.getPaymentDate()));

        return paymentRepository
                .findAll(specification, pageable)
                .map(PaymentMapper::toResponse);
    }
}
