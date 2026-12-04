package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

// RequestSupplier
public class RequestSupplier {
    @NotBlank(message = "Supplier name is required")
    private String name;
    private String phone;
    private String phone2;
    private String email;
    private String address;
    private Boolean status;
}
