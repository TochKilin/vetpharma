package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestSale;
import com.vetpharma.demo.DTO.ResponseSale;
import com.vetpharma.demo.Enums.PaymentMethod;
import com.vetpharma.demo.Enums.PaymentStatus;
import com.vetpharma.demo.Service.SaleService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    // Create sales
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseSale>> create(@Valid @RequestBody RequestSale request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.create(saleService.create(request), "Sale created successfully"));
    }

    // Search salse
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResponseSale>>> filter(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                saleService.filter(keyword, paymentStatus, paymentMethod, startDate, endDate, sortBy, sortDir, pageNumber, pageSize),
                "Sales retrieved successfully"));
    }

    // Get by id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseSale>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(saleService.getById(id), "Sale retrieved successfully"));
    }
}
