package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data

// RequestStockAdjust
public class RequestStockAdjust {

    @NotNull(message = "New quantity is required")
    @Min(value = 0, message = "New quantity cannot be negative")
    private Integer newQuantity;

    @NotBlank(message = "Reason is required")
    private String reason;
}
