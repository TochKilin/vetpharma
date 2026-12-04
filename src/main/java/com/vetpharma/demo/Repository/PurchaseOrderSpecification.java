package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Enums.PurchaseStatus;
import com.vetpharma.demo.Model.PurchaseOrder;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class PurchaseOrderSpecification {

    public static Specification<PurchaseOrder> keyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return cb.conjunction();
            return cb.like(cb.lower(root.<String>get("poNumber")), "%" + keyword.trim().toLowerCase() + "%");
        };
    }

    public static Specification<PurchaseOrder> hasStatus(PurchaseStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<PurchaseOrder> hasSupplierId(Long supplierId) {
        return (root, query, cb) -> supplierId == null ? cb.conjunction() : cb.equal(root.get("supplier").get("id"), supplierId);
    }

    public static Specification<PurchaseOrder> orderDateBetween(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start != null && end != null) return cb.between(root.<LocalDate>get("orderDate"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.<LocalDate>get("orderDate"), start);
            return cb.lessThanOrEqualTo(root.<LocalDate>get("orderDate"), end);
        };
    }
}
