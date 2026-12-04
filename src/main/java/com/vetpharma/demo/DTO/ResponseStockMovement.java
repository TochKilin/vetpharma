package com.vetpharma.demo.DTO;

import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.ReferenceType;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder

// ResponseStockMovement
public class ResponseStockMovement {
    private Long id;
    private Long variantId;
    private String variantLabel;
    private Long batchId;
    private String batchNumber;
    private MovementType type;
    private Integer quantity;
    private ReferenceType referenceType;
    private Long referenceId;
    private String reason;
    private OffsetDateTime createdAt;
    private String createdBy;
}