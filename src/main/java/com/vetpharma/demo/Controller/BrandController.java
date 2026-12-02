package com.vetpharma.demo.Controller;

import com.vetpharma.demo.DTO.RequestBrand;
import com.vetpharma.demo.DTO.ResponseBrand;
import com.vetpharma.demo.Service.BrandService;
import com.vetpharma.demo.Util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {
    private final BrandService brandService;

    // create brand
    @PreAuthorize("hasAuthority('BRAND_CREATE')")
    @PostMapping
    public ResponseEntity<ApiResponse<ResponseBrand>> create(@Valid @RequestBody RequestBrand dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.create(brandService.save(dto)));
    }

    //Get one of brands
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseBrand>> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(brandService.getOne(id)));
    }

    // Get all brands
    @PreAuthorize("hasAuthority('BRAND_READ')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ResponseBrand>>> getAll(){
        return ResponseEntity.ok(ApiResponse.success(brandService.getAll()));
    }

    // Update brand
    @PreAuthorize("hasAuthority('BRAND_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponseBrand>> update(@PathVariable Long id, @Valid @RequestBody RequestBrand dto){
        return ResponseEntity.ok(ApiResponse.success(brandService.update(id,dto), "Brand updated successfully"));
    }

    // Delete brands
    @PreAuthorize("hasAuthority('BRAND_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id){
        brandService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Brand delete successfully"));
    }

}
