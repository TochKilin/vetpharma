package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data

// RequestReceiveLine
public class RequestReceiveLine {

    @NotNull(message = "Item ID is required")
    private Long itemId;

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    private LocalDate manufactureDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @Min(value = 1, message = "Quantity received must be at least 1")
    private Integer quantityReceived;
}
