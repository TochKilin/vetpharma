package com.vetpharma.demo.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data

// Request purchast
public class RequestPurchaseOrder {

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    private LocalDate orderDate;

    private LocalDate expectedDate;

    private String note;

    @NotEmpty(message = "Items are required")
    @Valid
    private List<RequestPurchaseOrderItem> items;
}
