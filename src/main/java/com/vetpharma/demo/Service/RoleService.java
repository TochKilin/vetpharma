package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestRole;
import com.vetpharma.demo.DTO.ResponseRole;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.RoleMapper;
import com.vetpharma.demo.Model.Permission;
import com.vetpharma.demo.Model.Role;
import com.vetpharma.demo.Repository.PermissionRepository;
import com.vetpharma.demo.Repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;

    @Transactional
    public ResponseRole createRole(RequestRole request){
        if (roleRepository.existsByName(request.getName())){
            throw new DuplicateResourceException("Role with the name" + request.getName() + "Already exist");
        }
        Set<Permission> permissions = findPermissions(request.getPermissionId());

        Role role = roleMapper.toEntity(request, permissions);
        Role savedRole = roleRepository.save(role);
        return roleMapper.toResponse(savedRole);
    }

    // Get role by id
    @Transactional(readOnly = true)
    public ResponseRole getRoleById(Long id){
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id:" + id));
        return roleMapper.toResponse(role);
    }

    // Get all roles
    @Transactional
    public PageResponse<ResponseRole> getAllRoles(int pageNumber, int pageSize, String sortBy, String sortDir){
        List<String> allowedSortField = List.of("id", "name", "createdAt");
        String sortField = allowedSortField.contains(sortBy) ? sortBy : "id";

        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(direction, sortField));
        Page<Role> page = roleRepository.findAll(pageable);
        return PageResponse.mapFrom(page, roleMapper::toResponse);
    }


    // រកមើល Permission ទាំងអស់តាម id បើមានមួយមិនឃើញ 404
    private Set<Permission> findPermissions(Set<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        if (permissions.size() != permissionIds.size()) {
            Set<Long> missing = new HashSet<>(permissionIds);
            permissions.forEach(permission -> missing.remove(permission.getId()));
            throw new ResourceNotFoundException("Permission not found with id: " + missing);
        }
        return new HashSet<>(permissions);
    }

    // Update roles
    @Transactional
    public ResponseRole updateRole(Long id, RequestRole request){
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        if (!role.getName().equals(request.getName()) && roleRepository.existsByName(request.getName())){
            throw new DuplicateResourceException("Role with name " + request.getName() + " already exists");
        }
        Set<Permission> permissions = findPermissions(request.getPermissionId());

        roleMapper.updateEntity(role, request, permissions);
        Role updateRole = roleRepository.save(role);
        return roleMapper.toResponse(updateRole);
    }

    // Delete roles
    @Transactional
    public void deleteRole(Long id){
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id:" + id));
        roleRepository.delete(role);
    }

}
