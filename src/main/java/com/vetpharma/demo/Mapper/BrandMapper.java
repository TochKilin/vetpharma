package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestBrand;
import com.vetpharma.demo.DTO.ResponseBrand;
import com.vetpharma.demo.Model.Brand;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.stereotype.Component;

@Component
// BrandMapper
public class BrandMapper {
    public Brand toEntity(RequestBrand dto){
        return Brand.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .build();
    }

    public ResponseBrand toResponse(Brand entity){
        return ResponseBrand.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .createdBy(entity.getCreateBy())
                .createdAt(entity.getCreatedAt())
                .updateAt(entity.getUpdateAt())
                .updateBy(entity.getUpdateBy())
                .updateAt(entity.getUpdateAt())
                .build();
    }

}
