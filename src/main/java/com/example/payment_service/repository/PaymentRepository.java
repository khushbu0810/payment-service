package com.example.payment_service.repository;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID>,
        JpaSpecificationExecutor<Payment> {

    Optional<Payment> findByIdAndDeletedFalse(UUID id);

    Optional<Payment> findByPaymentIdAndDeletedFalse(String paymentId);

    Page<Payment> findAllByDeletedFalse(Pageable pageable);

    Page<Payment> findByCustomerIdAndDeletedFalse(
            UUID customerId,
            Pageable pageable);

    Page<Payment> findByMerchantIdAndDeletedFalse(
            UUID merchantId,
            Pageable pageable);

    Page<Payment> findByPaymentStatusAndDeletedFalse(
            PaymentStatus status,
            Pageable pageable);
}
