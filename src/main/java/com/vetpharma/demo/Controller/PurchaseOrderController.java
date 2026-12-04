package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestPurchaseOrder;
import com.vetpharma.demo.DTO.RequestReceivePurchaseOrder;
import com.vetpharma.demo.DTO.ResponsePurchaseOrder;
import com.vetpharma.demo.Enums.PurchaseStatus;
import com.vetpharma.demo.Service.PurchaseOrderService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    public ResponseEntity<ApiResponse<ResponsePurchaseOrder>> create(@Valid @RequestBody RequestPurchaseOrder request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.create(purchaseOrderService.create(request), "Purchase order created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponsePurchaseOrder>>> filter(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PurchaseStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                purchaseOrderService.filter(keyword, status, supplierId, startDate, endDate, sortBy, sortDir, pageNumber, pageSize),
                "Purchase orders retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponsePurchaseOrder>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseOrderService.getById(id), "Purchase order retrieved successfully"));
    }

    // DRAFT -> ORDERED
    @PostMapping("/{id}/order")
    public ResponseEntity<ApiResponse<ResponsePurchaseOrder>> markOrdered(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseOrderService.markOrdered(id), "Purchase order marked as ordered"));
    }

    // Get product and create Batch + stock in
    @PostMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<ResponsePurchaseOrder>> receive(
            @PathVariable Long id,
            @Valid @RequestBody RequestReceivePurchaseOrder request
    ) {
        return ResponseEntity.ok(ApiResponse.success(purchaseOrderService.receive(id, request), "Purchase order received successfully"));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ResponsePurchaseOrder>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseOrderService.cancel(id), "Purchase order cancelled"));
    }
}
