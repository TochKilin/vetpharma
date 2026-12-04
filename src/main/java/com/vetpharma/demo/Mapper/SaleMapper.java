package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.ResponseSale;
import com.vetpharma.demo.DTO.ResponseSaleItem;
import com.vetpharma.demo.Model.Sale;
import com.vetpharma.demo.Model.SaleItem;
import org.springframework.stereotype.Component;

@Component
// SaleMapper
public class SaleMapper {

    public ResponseSaleItem toResponse(SaleItem i) {
        return ResponseSaleItem.builder()
                .id(i.getId())
                .variantId(i.getVariant().getId())
                .variantLabel(ProductVariantMapper.label(i.getVariant()))
                .batchId(i.getBatch().getId())
                .batchNumber(i.getBatch().getBatchNumber())
                .expiryDate(i.getBatch().getExpiryDate())
                .quantity(i.getQuantity())
                .unitPrice(i.getUnitPrice())
                .subtotal(i.getSubtotal())
                .build();
    }

    public ResponseSale toResponse(Sale s) {
        return ResponseSale.builder()
                .id(s.getId())
                .invoiceNumber(s.getInvoiceNumber())
                .saleDate(s.getSaleDate())
                .customerName(s.getCustomerName())
                .customerPhone(s.getCustomerPhone())
                .discount(s.getDiscount())
                .totalAmount(s.getTotalAmount())
                .paymentMethod(s.getPaymentMethod())
                .paymentStatus(s.getPaymentStatus())
                .items(s.getItems().stream().map(this::toResponse).toList())
                .createdBy(s.getCreatedBy())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
