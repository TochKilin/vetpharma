package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestRole;
import com.vetpharma.demo.DTO.ResponseRole;
import com.vetpharma.demo.Service.RoleService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // Create role
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseRole>> createRole(@Valid @RequestBody RequestRole request){
        ResponseRole response = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Role retrieved successfully"));
    }

    // Get role(id)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseRole>> getRoleById(@PathVariable Long id){
        ResponseRole response = roleService.getRoleById(id);

        return ResponseEntity.ok(ApiResponse.success(response, "Role retrieved successfully"));
    }

    // Get all roles
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseRole>>> getAllRoles(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ){
        PageResponse<ResponseRole> response = roleService.getAllRoles(pageNumber, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response, "Roles retrieved successfully"));
    }

    // Update roles
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseRole>> updateRole(@PathVariable Long id, @Valid @RequestBody RequestRole request){
        ResponseRole response = roleService.updateRole(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Role update successfully"));
    }

    // Delete roles
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable Long id){
        roleService.deleteRole(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Role delete successfully"));
    }

}
