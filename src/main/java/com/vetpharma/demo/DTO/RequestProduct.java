package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data

// Request product
public class RequestProduct {
    private Integer displayNo;

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Product code is required")
    private String code;

    private String description;

    private Boolean requiresColdStorage;

    private Boolean status;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
}
