package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder

// ResponseSaleItem
public class ResponseSaleItem {
    private Long id;
    private Long variantId;
    private String variantLabel;
    private Long batchId;
    private String batchNumber;
    private LocalDate expiryDate;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
