package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestSupplier;
import com.vetpharma.demo.DTO.ResponseSupplier;
import com.vetpharma.demo.Service.SupplierService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    // Create supplies
    private final SupplierService supplierService;

    // Create Supplies
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseSupplier>> create(@Valid @RequestBody RequestSupplier dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.create(supplierService.create(dto), "Supplier created successfully"));
    }

    // Filter supplier
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseSupplier>>> filter(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                supplierService.filter(name, sortBy, sortDir, pageNumber, pageSize), "Suppliers retrieved successfully"));
    }

    // Get by id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseSupplier>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(supplierService.getById(id), "Supplier retrieved successfully"));
    }

    // Udpate
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseSupplier>> update(@PathVariable Long id, @Valid @RequestBody RequestSupplier dto) {
        return ResponseEntity.ok(ApiResponse.success(supplierService.update(id, dto), "Supplier updated successfully"));
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Supplier deleted successfully"));
    }
}
