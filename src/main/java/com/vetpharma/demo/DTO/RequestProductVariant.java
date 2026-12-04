package com.vetpharma.demo.DTO;

import com.vetpharma.demo.Enums.UnitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data

// Request product variant
public class RequestProductVariant {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Package label is required")
    private String packageLabel;

    @NotNull(message = "Package size is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Package size must be greater than 0")
    private BigDecimal packageSize;

    @NotNull(message = "Unit is required")
    private UnitType unit;

    private String sku;

    @DecimalMin(value = "0.0", message = "Cost price cannot be negative")
    private BigDecimal costPrice;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than 0")
    private BigDecimal sellingPrice;

    @Min(value = 0, message = "Reorder level cannot be negative")
    private Integer reorderLevel;

    private Boolean status;
}
