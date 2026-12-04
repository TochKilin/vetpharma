package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder

// ResponseLogin
public class ResponseLogin {
    private String token;
    private String tokenType;
    private long expiresIn; // វិនាទី
    private String username;
    private List<String> authorities;
}