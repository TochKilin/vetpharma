package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestProductVariant;
import com.vetpharma.demo.DTO.ResponsePriceHistory;
import com.vetpharma.demo.DTO.ResponseProductVariant;
import com.vetpharma.demo.Model.PriceHistory;
import com.vetpharma.demo.Model.Product;
import com.vetpharma.demo.Model.ProductVariant;
import org.springframework.stereotype.Component;

@Component
// ProductVariantMapper
public class ProductVariantMapper {

    public static String label(ProductVariant v) {
        if (v == null) return null;
        String productName = v.getProduct() != null ? v.getProduct().getName() : "";
        return (productName + " " + v.getPackageLabel()).trim();
    }

    public ProductVariant toEntity(RequestProductVariant request, Product product) {
        return ProductVariant.builder()
                .product(product)
                .packageLabel(request.getPackageLabel().trim())
                .packageSize(request.getPackageSize())
                .unit(request.getUnit())
                .sku(normalizeSku(request.getSku()))
                .costPrice(request.getCostPrice())
                .sellingPrice(request.getSellingPrice())
                .reorderLevel(request.getReorderLevel())
                .status(request.getStatus() != null ? request.getStatus() : true)
                .build();
    }

    public void updateEntity(ProductVariant variant, RequestProductVariant request, Product product) {
        variant.setProduct(product);
        variant.setPackageLabel(request.getPackageLabel().trim());
        variant.setPackageSize(request.getPackageSize());
        variant.setUnit(request.getUnit());
        variant.setSku(normalizeSku(request.getSku()));
        variant.setCostPrice(request.getCostPrice());
        variant.setSellingPrice(request.getSellingPrice());
        variant.setReorderLevel(request.getReorderLevel());
        if (request.getStatus() != null) {
            variant.setStatus(request.getStatus());
        }
    }

    public ResponseProductVariant toResponse(ProductVariant v, long totalStock) {
        Product p = v.getProduct();
        boolean low = v.getReorderLevel() != null && totalStock <= v.getReorderLevel();
        return ResponseProductVariant.builder()
                .id(v.getId())
                .productId(p != null ? p.getId() : null)
                .productName(p != null ? p.getName() : null)
                .categoryName(p != null && p.getCategory() != null ? p.getCategory().getName() : null)
                .requiresColdStorage(p != null ? p.getRequiresColdStorage() : null)
                .packageLabel(v.getPackageLabel())
                .packageSize(v.getPackageSize())
                .unit(v.getUnit())
                .sku(v.getSku())
                .costPrice(v.getCostPrice())
                .sellingPrice(v.getSellingPrice())
                .reorderLevel(v.getReorderLevel())
                .status(v.getStatus())
                .totalStock(totalStock)
                .lowStock(low)
                .createdBy(v.getCreatedBy())
                .updatedBy(v.getUpdatedBy())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }

    public ResponsePriceHistory toResponse(PriceHistory h) {
        return ResponsePriceHistory.builder()
                .id(h.getId())
                .variantId(h.getVariant().getId())
                .price(h.getPrice())
                .effectiveFrom(h.getEffectiveFrom())
                .effectiveTo(h.getEffectiveTo())
                .build();
    }

    private String normalizeSku(String sku) {
        return (sku == null || sku.isBlank()) ? null : sku.trim();
    }
}
