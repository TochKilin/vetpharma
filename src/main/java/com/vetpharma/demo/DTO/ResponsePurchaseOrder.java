package com.vetpharma.demo.DTO;

import com.vetpharma.demo.Enums.PurchaseStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder

// ResponsePurchaseOrder
public class ResponsePurchaseOrder {
    private Long id;
    private String poNumber;
    private Long supplierId;
    private String supplierName;
    private LocalDate orderDate;
    private LocalDate expectedDate;
    private PurchaseStatus status;
    private BigDecimal totalAmount;
    private String note;
    private List<ResponsePurchaseOrderItem> items;
    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
