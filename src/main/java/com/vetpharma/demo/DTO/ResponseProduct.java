package com.vetpharma.demo.DTO;

import com.vetpharma.demo.DTO.ResponseCategory;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder

// ResponseProduct
public class ResponseProduct {
    private Long id;
    private Integer displayNo;
    private String name;
    private String code;
    private String description;
    private Boolean requiresColdStorage;
    private Boolean status;

    private ResponseCategory category;

    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
