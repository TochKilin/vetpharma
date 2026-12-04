package com.vetpharma.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

// ResponseBrand
public class ResponseBrand {
    private Long id;
    private String name;
    private String code;
    private String description;
    private boolean status;
    private String createdBy;
    private String updateBy;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;
}
