package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder

// ResponsePurchaseOrderItem
public class ResponsePurchaseOrderItem {
    private Long id;
    private Long variantId;
    private String variantLabel;
    private Integer quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;
}
