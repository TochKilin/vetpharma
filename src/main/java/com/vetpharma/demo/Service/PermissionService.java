package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestPermission;
import com.vetpharma.demo.DTO.ResponsePermission;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.PermissionMapper;
import com.vetpharma.demo.Model.Permission;
import com.vetpharma.demo.Repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    // create permission
    public ResponsePermission createPermission(RequestPermission request){
        if (permissionRepository.existsByName(request.getName())){
            throw new DuplicateResourceException("Permission with name '" + request.getName() + "' already exists");
        }
        Permission permission = permissionMapper.toEntity(request);
        Permission savedPermission = permissionRepository.save(permission);
        return permissionMapper.toResponse(savedPermission);
    }

    // Get permissions
    public ResponsePermission getPermissionById(Long id){
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id:" + id));
        return permissionMapper.toResponse(permission);
    }

    // Get all permission
    public PageResponse<ResponsePermission> getAllPermissions(int pageNumber, int pageSize, String sortBy, String sortDir){
        List<String> allowedSortFields = List.of("id", "name", "createdAt");
        String sortFields = allowedSortFields.contains(sortBy) ? sortBy : "id";

        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(direction, sortFields));

        Page<Permission> page = permissionRepository.findAll(pageable);
        return PageResponse.mapFrom(page, permissionMapper::toResponse);
    }

    // Update permissions
    public ResponsePermission updatePermission(Long id, RequestPermission request){
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id:" + id));

        if (!permission.getName().equals(request.getName()) && permissionRepository.existsByName(request.getName())){
            throw new DuplicateResourceException("Permission with name" + request.getName() + "Already exists");
        }

        permissionMapper.updateEntity(permission, request);
        Permission updatedPermission = permissionRepository.save(permission);
        return permissionMapper.toResponse(updatedPermission);
    }

    // Delete permissions
    public void deletePermission(Long id){
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permissions with the id:" + id));
        permissionRepository.delete(permission);
    }
}

