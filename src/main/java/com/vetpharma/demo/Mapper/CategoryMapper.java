package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestCategory;
import com.vetpharma.demo.DTO.ResponseCategory;
import com.vetpharma.demo.Model.Category;
import org.springframework.stereotype.Component;

@Component
// CategoryMapper
public class CategoryMapper {
    public Category toEntity(RequestCategory dto) {
        return Category.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .status(dto.getStatus())
                .description(dto.getDescription())
                .build();
    }

    public ResponseCategory toResponse(Category entity){
        return ResponseCategory.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .status(entity.getStatus())
                .description(entity.getDescription())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedBy(entity.getUpdatedBy())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
