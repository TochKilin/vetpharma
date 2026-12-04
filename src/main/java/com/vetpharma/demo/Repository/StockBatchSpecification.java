package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.StockBatch;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class StockBatchSpecification {

    public static Specification<StockBatch> hasVariantId(Long variantId) {
        return (root, query, cb) -> variantId == null ? cb.conjunction() : cb.equal(root.get("variant").get("id"), variantId);
    }

    public static Specification<StockBatch> hasSupplierId(Long supplierId) {
        return (root, query, cb) -> supplierId == null ? cb.conjunction() : cb.equal(root.get("supplier").get("id"), supplierId);
    }

    public static Specification<StockBatch> inStockOnly(Boolean inStockOnly) {
        return (root, query, cb) -> Boolean.TRUE.equals(inStockOnly)
                ? cb.greaterThan(root.<Integer>get("quantityOnHand"), 0)
                : cb.conjunction();
    }

    public static Specification<StockBatch> expiresOnOrBefore(LocalDate date) {
        return (root, query, cb) -> date == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.<LocalDate>get("expiryDate"), date);
    }
}
