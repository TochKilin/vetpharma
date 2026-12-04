package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestPermission;
import com.vetpharma.demo.DTO.ResponsePermission;
import com.vetpharma.demo.Model.Permission;
import org.springframework.stereotype.Component;

@Component
// PermissionMapper
public class PermissionMapper {
    public Permission toEntity(RequestPermission request){
        if (request == null) return null;

        return Permission.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus())
                .build();
    }

    public void updateEntity(Permission permission, RequestPermission request){
        if (request == null || permission == null) return;
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        if (request.getStatus() != null){
            permission.setStatus(request.getStatus());
        }
    }

    public ResponsePermission toResponse(Permission permission){
        if (permission == null) return null;

        return ResponsePermission.builder()
                .id(permission.getId())
                .name(permission.getName())
                .description(permission.getDescription())
                .status(permission.getStatus())
                .createdBy(permission.getCreatedBy())
                .createdAt(permission.getCreatedAt())
                .updatedBy(permission.getUpdatedBy())
                .updatedAt(permission.getUpdatedAt())
                .build();
    }
}
