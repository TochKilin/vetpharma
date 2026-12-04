package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.ProductVariant;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

public class ProductVariantSpecification {

    private ProductVariantSpecification() {}

    public static Specification<ProductVariant> keyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("packageLabel")), like),
                    cb.like(cb.lower(root.get("sku")), like),
                    cb.like(cb.lower(root.get("product").get("name")), like)
            );
        };
    }

    public static Specification<ProductVariant> hasProductId(Long productId) {
        return (root, query, cb) -> productId == null ? null
                : cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<ProductVariant> hasCategoryId(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null
                : cb.equal(root.get("product").get("category").get("id"), categoryId);
    }

    public static Specification<ProductVariant> hasStatus(Boolean status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<ProductVariant> createdBetween(OffsetDateTime start, OffsetDateTime end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return null;
            if (start != null && end != null) return cb.between(root.<OffsetDateTime>get("createdAt"), start, end);
            if (start != null) return cb.greaterThanOrEqualTo(root.<OffsetDateTime>get("createdAt"), start);
            return cb.lessThanOrEqualTo(root.<OffsetDateTime>get("createdAt"), end);
        };
    }
}