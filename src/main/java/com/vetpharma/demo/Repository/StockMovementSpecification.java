package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.ReferenceType;
import com.vetpharma.demo.Model.StockMovement;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

public class StockMovementSpecification {

    public static Specification<StockMovement> hasVariantId(Long variantId) {
        return (root, query, cb) -> variantId == null ? cb.conjunction() : cb.equal(root.get("variant").get("id"), variantId);
    }

    public static Specification<StockMovement> hasBatchId(Long batchId) {
        return (root, query, cb) -> batchId == null ? cb.conjunction() : cb.equal(root.get("batch").get("id"), batchId);
    }

    public static Specification<StockMovement> hasType(MovementType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("type"), type);
    }

    public static Specification<StockMovement> hasReferenceType(ReferenceType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("referenceType"), type);
    }

    public static Specification<StockMovement> createdBetween(OffsetDateTime start, OffsetDateTime end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start != null && end != null) return cb.between(root.<OffsetDateTime>get("createdAt"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.<OffsetDateTime>get("createdAt"), start);
            return cb.lessThanOrEqualTo(root.<OffsetDateTime>get("createdAt"), end);
        };
    }
}
