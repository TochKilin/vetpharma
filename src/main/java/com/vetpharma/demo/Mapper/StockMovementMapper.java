package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.ResponseStockMovement;
import com.vetpharma.demo.Model.StockMovement;
import org.springframework.stereotype.Component;

@Component
// StockMovementMapper
public class StockMovementMapper {

    public ResponseStockMovement toResponse(StockMovement m) {
        return ResponseStockMovement.builder()
                .id(m.getId())
                .variantId(m.getVariant().getId())
                .variantLabel(ProductVariantMapper.label(m.getVariant()))
                .batchId(m.getBatch() != null ? m.getBatch().getId() : null)
                .batchNumber(m.getBatch() != null ? m.getBatch().getBatchNumber() : null)
                .type(m.getType())
                .quantity(m.getQuantity())
                .referenceType(m.getReferenceType())
                .referenceId(m.getReferenceId())
                .reason(m.getReason())
                .createdAt(m.getCreatedAt())
                .createdBy(m.getCreatedBy())
                .build();
    }
}
