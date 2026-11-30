package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestPermission;
import com.vetpharma.demo.DTO.ResponsePermission;
import com.vetpharma.demo.Model.Permission;
import com.vetpharma.demo.Service.PermissionService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/permissions")
@RequiredArgsConstructor
public class PermissionController {
    private final PermissionService permissionService;

    // Create permission
    @PostMapping
    public ResponseEntity<ApiResponse<ResponsePermission>> createdPermission(@Valid @RequestBody RequestPermission request){
        ResponsePermission response = permissionService.createPermission(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Permission created by success full"));
    }

    // Get permission
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponsePermission>> getPermissionById(@PathVariable Long id){
        ResponsePermission response = permissionService.getPermissionById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Permission retrieved success"));
    }

    // Get all permissions
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponsePermission>>> getAllPermissions(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ){
        PageResponse<ResponsePermission> response = permissionService.getAllPermissions(pageNumber, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response, "Permission retrieved successfully"));
    }

    // Update permissions
    @PutMapping("{id}")
    public ResponseEntity<ApiResponse<ResponsePermission>> updatePermissionD(@PathVariable Long id, @Valid @RequestBody RequestPermission request){
        ResponsePermission response = permissionService.updatePermission(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Permission update successfully"));
    }

    // Delete permission
    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Void>> deletePermission(@PathVariable Long id){
        permissionService.deletePermission(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Permission delete successfully"));
    }

}
