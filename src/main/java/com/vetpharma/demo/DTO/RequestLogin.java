package com.vetpharma.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

// Request login
public class RequestLogin {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}