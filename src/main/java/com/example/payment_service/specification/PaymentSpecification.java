package com.example.payment_service.specification;


import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class PaymentSpecification {

    private PaymentSpecification() {
    }

    public static Specification<Payment> hasCustomer(UUID customerId) {

        return (root, query, cb) ->
                customerId == null
                        ? null
                        : cb.equal(root.get("customerId"), customerId);
    }

    public static Specification<Payment> hasMerchant(UUID merchantId) {

        return (root, query, cb) ->
                merchantId == null
                        ? null
                        : cb.equal(root.get("merchantId"), merchantId);
    }

    public static Specification<Payment> hasStatus(PaymentStatus status) {

        return (root, query, cb) ->
                status == null
                        ? null
                        : cb.equal(root.get("paymentStatus"), status);
    }

    public static Specification<Payment> hasMethod(PaymentMethod method) {

        return (root, query, cb) ->
                method == null
                        ? null
                        : cb.equal(root.get("paymentMethod"), method);
    }

    public static Specification<Payment> amountGreaterThan(BigDecimal amount) {

        return (root, query, cb) ->
                amount == null
                        ? null
                        : cb.greaterThanOrEqualTo(root.get("amount"), amount);
    }

    public static Specification<Payment> amountLessThan(BigDecimal amount) {

        return (root, query, cb) ->
                amount == null
                        ? null
                        : cb.lessThanOrEqualTo(root.get("amount"), amount);
    }

    public static Specification<Payment> paymentDate(LocalDate date) {

        return (root, query, cb) ->
                date == null
                        ? null
                        : cb.between(
                        root.get("createdAt"),
                        date.atStartOfDay(),
                        date.plusDays(1).atStartOfDay()
                );
    }

    public static Specification<Payment> isNotDeleted() {

        return (root, query, cb) ->
                cb.isFalse(root.get("deleted"));
    }
}
