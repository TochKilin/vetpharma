package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

// Request permissions
public class RequestPermission {
    @NotBlank(message = "Permission name is required")
    private String name;

    private String description;
    private Boolean status;
}
