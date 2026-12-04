package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@Builder

// ResponseStockBatch
public class ResponseStockBatch {
    private Long id;
    private Long variantId;
    private String variantLabel;
    private Long supplierId;
    private String supplierName;
    private String batchNumber;
    private LocalDate manufactureDate;
    private LocalDate expiryDate;
    private Integer quantityReceived;
    private Integer quantityOnHand;
    private BigDecimal costPrice;
    private LocalDate receivedDate;

    private Boolean expired;
    private Long daysToExpiry;

    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
