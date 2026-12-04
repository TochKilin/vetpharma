package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.ResponseStockBatch;
import com.vetpharma.demo.Model.StockBatch;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
// StockBatchMapper
public class StockBatchMapper {

    public ResponseStockBatch toResponse(StockBatch b) {
        LocalDate today = LocalDate.now();
        return ResponseStockBatch.builder()
                .id(b.getId())
                .variantId(b.getVariant().getId())
                .variantLabel(ProductVariantMapper.label(b.getVariant()))
                .supplierId(b.getSupplier() != null ? b.getSupplier().getId() : null)
                .supplierName(b.getSupplier() != null ? b.getSupplier().getName() : null)
                .batchNumber(b.getBatchNumber())
                .manufactureDate(b.getManufactureDate())
                .expiryDate(b.getExpiryDate())
                .quantityReceived(b.getQuantityReceived())
                .quantityOnHand(b.getQuantityOnHand())
                .costPrice(b.getCostPrice())
                .receivedDate(b.getReceivedDate())
                .expired(b.getExpiryDate().isBefore(today))
                .daysToExpiry(ChronoUnit.DAYS.between(today, b.getExpiryDate()))
                .createdBy(b.getCreatedBy())
                .updatedBy(b.getUpdatedBy())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }
}
