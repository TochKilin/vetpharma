package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestSupplier;
import com.vetpharma.demo.DTO.ResponseSupplier;
import com.vetpharma.demo.Model.Supplier;
import org.springframework.stereotype.Component;

@Component
// SupplierMapper
public class SupplierMapper {

    public Supplier toEntity(RequestSupplier dto) {
        return Supplier.builder()
                .name(dto.getName())
                .phone(dto.getPhone())
                .phone2(dto.getPhone2())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .status(dto.getStatus() != null ? dto.getStatus() : true)
                .build();
    }

    public void updateEntity(Supplier supplier, RequestSupplier dto) {
        supplier.setName(dto.getName());
        supplier.setPhone(dto.getPhone());
        supplier.setPhone2(dto.getPhone2());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        if (dto.getStatus() != null) {
            supplier.setStatus(dto.getStatus());
        }
    }

    public ResponseSupplier toResponse(Supplier s) {
        return ResponseSupplier.builder()
                .id(s.getId())
                .name(s.getName())
                .phone(s.getPhone())
                .phone2(s.getPhone2())
                .email(s.getEmail())
                .address(s.getAddress())
                .status(s.getStatus())
                .createdBy(s.getCreatedBy())
                .updatedBy(s.getUpdatedBy())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
