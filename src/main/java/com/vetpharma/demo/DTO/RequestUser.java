package com.vetpharma.demo.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.Set;

@Data
public class RequestUser {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private Boolean status;

    @NotEmpty(message = "At least one role is required")
    private Set<Long> roledIds;

    @NotNull(message = "Profle is required")
    @Valid
    private RequestUserProfile profile;

}

