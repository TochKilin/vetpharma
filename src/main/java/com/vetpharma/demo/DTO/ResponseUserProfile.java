package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

// ResponseUserProfile
public class ResponseUserProfile {
    private Long id;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private LocalDateTime dateOfBirth;
    private String gender;
    private String avatarUrl;
}
