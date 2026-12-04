package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.ResponsePurchaseOrder;
import com.vetpharma.demo.DTO.ResponsePurchaseOrderItem;
import com.vetpharma.demo.Model.PurchaseOrder;
import com.vetpharma.demo.Model.PurchaseOrderItem;
import org.springframework.stereotype.Component;

@Component
// PurchaseOrderMapper
public class PurchaseOrderMapper {

    public ResponsePurchaseOrderItem toResponse(PurchaseOrderItem i) {
        return ResponsePurchaseOrderItem.builder()
                .id(i.getId())
                .variantId(i.getVariant().getId())
                .variantLabel(ProductVariantMapper.label(i.getVariant()))
                .quantity(i.getQuantity())
                .unitCost(i.getUnitCost())
                .subtotal(i.getSubtotal())
                .build();
    }

    public ResponsePurchaseOrder toResponse(PurchaseOrder po) {
        return ResponsePurchaseOrder.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .supplierId(po.getSupplier().getId())
                .supplierName(po.getSupplier().getName())
                .orderDate(po.getOrderDate())
                .expectedDate(po.getExpectedDate())
                .status(po.getStatus())
                .totalAmount(po.getTotalAmount())
                .note(po.getNote())
                .items(po.getItems().stream().map(this::toResponse).toList())
                .createdBy(po.getCreatedBy())
                .updatedBy(po.getUpdatedBy())
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .build();
    }
}
