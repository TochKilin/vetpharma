package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder

// ResponsePriceHistory
public class ResponsePriceHistory {
    private Long id;
    private Long variantId;
    private BigDecimal price;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
}
