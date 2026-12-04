package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.ResponseStockMovement;
import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.ReferenceType;
import com.vetpharma.demo.Service.StockMovementService;
import com.vetpharma.demo.Util.ApiResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

// Read-only: ចលនាស្តុកត្រូវបង្កើតដោយស្វ័យប្រវត្តិពី Sale / PurchaseOrder / StockBatch
@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService movementService;

    // Filter stock
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseStockMovement>>> filter(
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) MovementType type,
            @RequestParam(required = false) ReferenceType referenceType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                movementService.filter(variantId, batchId, type, referenceType, startDate, endDate,
                        sortBy, sortDir, pageNumber, pageSize),
                "Stock movements retrieved successfully"));
    }
}
