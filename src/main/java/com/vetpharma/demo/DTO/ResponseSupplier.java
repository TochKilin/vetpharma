package com.vetpharma.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder

// ResponseSupplier
public class ResponseSupplier {
    private Long id;
    private String name;
    private String phone;
    private String phone2;
    private String email;
    private String address;
    private Boolean status;
    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
