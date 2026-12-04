package com.vetpharma.demo.DTO;


import com.vetpharma.demo.Enums.UnitType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder

// ResponseProductVariant
public class ResponseProductVariant {
    private Long id;
    private Long productId;
    private String productName;
    private String categoryName;
    private Boolean requiresColdStorage;
    private String packageLabel;
    private BigDecimal packageSize;
    private UnitType unit;
    private String sku;
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;
    private Integer reorderLevel;
    private Boolean status;

    private Long totalStock;
    private Boolean lowStock;

    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
