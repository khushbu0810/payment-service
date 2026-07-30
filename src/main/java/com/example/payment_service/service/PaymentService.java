package com.example.payment_service.service;

import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.dto.PaymentSearchRequest;
import com.example.payment_service.dto.UpdatePaymentStatusRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse makePayment(PaymentRequest request);

    PaymentResponse getPaymentById(UUID id);

    PaymentResponse getPaymentByPaymentId(String paymentId);

    Page<PaymentResponse> getAllPayments(Pageable pageable);

    Page<PaymentResponse> getPaymentsByCustomer(UUID customerId, Pageable pageable);

    Page<PaymentResponse> getPaymentsByMerchant(UUID merchantId, Pageable pageable);

    Page<PaymentResponse> searchPayments(PaymentSearchRequest request, Pageable pageable);

    PaymentResponse updatePaymentStatus(UUID id, UpdatePaymentStatusRequest request);

    PaymentResponse refundPayment(UUID id);

    PaymentResponse cancelPayment(UUID id);

}
