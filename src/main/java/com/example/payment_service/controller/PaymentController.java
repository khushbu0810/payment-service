package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.dto.PaymentSearchRequest;
import com.example.payment_service.dto.UpdatePaymentStatusRequest;
import com.example.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public PaymentResponse makePayment(
            @Valid @RequestBody PaymentRequest request) {

        return paymentService.makePayment(request);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPayment(
            @PathVariable UUID id) {

        return paymentService.getPaymentById(id);
    }

    @GetMapping("/payment-id/{paymentId}")
    public PaymentResponse getPaymentByPaymentId(
            @PathVariable String paymentId) {

        return paymentService
                .getPaymentByPaymentId(paymentId);
    }

    @GetMapping
    public Page<PaymentResponse> getAllPayments(
            Pageable pageable) {

        return paymentService
                .getAllPayments(pageable);
    }

    @GetMapping("/customer/{customerId}")
    public Page<PaymentResponse> customerPayments(

            @PathVariable UUID customerId,

            Pageable pageable) {

        return paymentService
                .getPaymentsByCustomer(
                        customerId,
                        pageable);
    }

    @GetMapping("/merchant/{merchantId}")
    public Page<PaymentResponse> merchantPayments(

            @PathVariable UUID merchantId,

            Pageable pageable) {

        return paymentService
                .getPaymentsByMerchant(
                        merchantId,
                        pageable);
    }

    @PatchMapping("/{id}/status")
    public PaymentResponse updateStatus(

            @PathVariable UUID id,

            @RequestBody UpdatePaymentStatusRequest request) {

        return paymentService
                .updatePaymentStatus(id, request);
    }

    @PostMapping("/{id}/cancel")
    public PaymentResponse cancelPayment(
            @PathVariable UUID id) {

        return paymentService.cancelPayment(id);
    }

    @PostMapping("/{id}/refund")
    public PaymentResponse refundPayment(
            @PathVariable UUID id) {

        return paymentService.refundPayment(id);
    }

    @PostMapping("/search")
    public Page<PaymentResponse> searchPayments(
            @RequestBody PaymentSearchRequest request,
            Pageable pageable) {

        return paymentService.searchPayments(
                request,
                pageable);
    }
}
