package com.vetpharma.demo.Repository;


import com.vetpharma.demo.Enums.PaymentMethod;
import com.vetpharma.demo.Enums.PaymentStatus;
import com.vetpharma.demo.Model.Sale;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

public class SaleSpecification {

    // ស្វែងរកតាមលេខវិក្កយបត្រ
    public static Specification<Sale> keyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return cb.conjunction();
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.<String>get("invoiceNumber")), like),
                    cb.like(cb.lower(root.<String>get("customerName")), like),
                    cb.like(cb.lower(root.<String>get("customerPhone")), like)
            );
        };
    }

    public static Specification<Sale> hasPaymentStatus(PaymentStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("paymentStatus"), status);
    }

    public static Specification<Sale> hasPaymentMethod(PaymentMethod method) {
        return (root, query, cb) -> method == null ? cb.conjunction() : cb.equal(root.get("paymentMethod"), method);
    }

    public static Specification<Sale> saleDateBetween(OffsetDateTime start, OffsetDateTime end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start != null && end != null) return cb.between(root.<OffsetDateTime>get("saleDate"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.<OffsetDateTime>get("saleDate"), start);
            return cb.lessThanOrEqualTo(root.<OffsetDateTime>get("saleDate"), end);
        };
    }
}
