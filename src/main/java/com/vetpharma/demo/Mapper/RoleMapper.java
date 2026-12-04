package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestRole;
import com.vetpharma.demo.DTO.ResponsePermission;
import com.vetpharma.demo.DTO.ResponseRole;
import com.vetpharma.demo.Model.Permission;
import com.vetpharma.demo.Model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor

// RoleMapper
public class RoleMapper {
    private final PermissionMapper permissionMapper;

    public Role toEntity(RequestRole request, Set<Permission> permissions) {
        if (request == null) return null;

        Set<Permission> safePermissions = (permissions == null)
                ? new HashSet<>()
                : new HashSet<>(permissions);

        return Role.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus())
                .permissions(safePermissions)
                .build();
    }

    public void updateEntity(Role role, RequestRole request, Set<Permission> permissions) {
        if (request == null || role == null) return;

        role.setName(request.getName());
        role.setDescription(request.getDescription());

        if (request.getStatus() != null) {
            role.setStatus(request.getStatus());
        }

        // បើ permissions មិន null ទើប update បញ្ជី permissions ថ្មី; បើ null ទុក permissions ចាស់
        if (permissions != null) {
            role.getPermissions().clear();
            role.getPermissions().addAll(permissions);
        }
    }

    public ResponseRole toResponse(Role role) {
        if (role == null) return null;

        Set<ResponsePermission> permissions = (role.getPermissions() == null)
                ? Set.of()
                : role.getPermissions().stream()
                .map(permissionMapper::toResponse)
                .collect(Collectors.toSet());

        return ResponseRole.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .status(role.getStatus())
                .permissions(permissions)
                .createdBy(role.getCreatedBy())
                .updatedBy(role.getUpdatedBy())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
}