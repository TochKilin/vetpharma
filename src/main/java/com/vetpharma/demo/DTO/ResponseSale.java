package com.vetpharma.demo.DTO;

import com.vetpharma.demo.Enums.PaymentMethod;
import com.vetpharma.demo.Enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder

// ResponseSale
public class ResponseSale {
    private Long id;
    private String invoiceNumber;
    private OffsetDateTime saleDate;
    private String customerName;
    private String customerPhone;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private List<ResponseSaleItem> items;
    private String createdBy;
    private OffsetDateTime createdAt;
}
