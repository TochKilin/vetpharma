package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestStockAdjust;
import com.vetpharma.demo.DTO.RequestStockBatch;
import com.vetpharma.demo.DTO.ResponseStockBatch;
import com.vetpharma.demo.Service.StockBatchService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-batches")
@RequiredArgsConstructor
public class StockBatchController {

    private final StockBatchService batchService;

    // ទទួលស្តុកដោយផ្ទាល់
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseStockBatch>> create(@Valid @RequestBody RequestStockBatch request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.create(batchService.create(request), "Stock batch created successfully"));
    }

    // expiringWithinDays=90 => Batch ជិតផុតកំណត់ក្នុង 90 ថ្ងៃ
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseStockBatch>>> filter(
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Boolean inStockOnly,
            @RequestParam(required = false) Integer expiringWithinDays,
            @RequestParam(defaultValue = "expiryDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                batchService.filter(variantId, supplierId, inStockOnly, expiringWithinDays, sortBy, sortDir, pageNumber, pageSize),
                "Stock batches retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseStockBatch>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(batchService.getById(id), "Stock batch retrieved successfully"));
    }

    // កែចំនួនស្តុកតាមការរាប់ជាក់ស្តែង
    @PutMapping("/{id}/adjust")
    public ResponseEntity<ApiResponse<ResponseStockBatch>> adjust(
            @PathVariable Long id,
            @Valid @RequestBody RequestStockAdjust request
    ) {
        return ResponseEntity.ok(ApiResponse.success(batchService.adjust(id, request), "Stock adjusted successfully"));
    }

    // ដកស្តុកចោលពេលផុតកំណត់
    @PostMapping("/{id}/expire")
    public ResponseEntity<ApiResponse<ResponseStockBatch>> expire(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(batchService.expire(id), "Expired stock removed successfully"));
    }
}
