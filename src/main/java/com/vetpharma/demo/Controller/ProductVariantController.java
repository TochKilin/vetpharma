package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestProductVariant;
import com.vetpharma.demo.DTO.ResponsePriceHistory;
import com.vetpharma.demo.DTO.ResponseProductVariant;
import com.vetpharma.demo.Service.ProductVariantService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-variants")
@RequiredArgsConstructor
public class ProductVariantController {

    private final ProductVariantService variantService;

    // Create variant
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseProductVariant>> create(@Valid @RequestBody RequestProductVariant request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.create(variantService.create(request), "Product variant created successfully"));
    }

    // Filter / search variants
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseProductVariant>>> filter(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                variantService.filter(keyword, status, productId, categoryId, sortBy, sortDir, pageNumber, pageSize),
                "Product variants retrieved successfully"));
    }

    // Variants
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ResponseProductVariant>>> lowStock() {
        return ResponseEntity.ok(ApiResponse.success(variantService.lowStock(), "Low stock variants retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseProductVariant>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(variantService.getById(id), "Product variant retrieved successfully"));
    }

    @GetMapping("/{id}/price-history")
    public ResponseEntity<ApiResponse<List<ResponsePriceHistory>>> priceHistory(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(variantService.priceHistory(id), "Price history retrieved successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseProductVariant>> update(
            @PathVariable Long id,
            @Valid @RequestBody RequestProductVariant request
    ) {
        return ResponseEntity.ok(ApiResponse.success(variantService.update(id, request), "Product variant updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        variantService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product variant deleted successfully"));
    }
}
