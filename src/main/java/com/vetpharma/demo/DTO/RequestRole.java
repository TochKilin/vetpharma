package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data

// RequestRole
public class RequestRole {
    @NotBlank(message = "Role name is required")
    private String name;

    private String description;
    private Boolean status;

    private Set<Long> permissionId;
}
