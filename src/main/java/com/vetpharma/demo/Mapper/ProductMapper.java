package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestProduct;
import com.vetpharma.demo.DTO.ResponseProduct;
import com.vetpharma.demo.Mapper.CategoryMapper;
import com.vetpharma.demo.Model.Category;
import com.vetpharma.demo.Model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
// ProductMapper
public class ProductMapper {

    private final CategoryMapper categoryMapper;

    public Product toEntity(RequestProduct request, Category category) {
        if (request == null) return null;

        return Product.builder()
                .displayNo(request.getDisplayNo())
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .requiresColdStorage(request.getRequiresColdStorage() != null ? request.getRequiresColdStorage() : false)
                .status(request.getStatus() != null ? request.getStatus() : true)
                .category(category)
                .build();
    }

    public void updateEntity(Product product, RequestProduct request, Category category) {
        if (request == null || product == null) return;

        product.setDisplayNo(request.getDisplayNo());
        product.setName(request.getName());
        product.setCode(request.getCode());
        product.setDescription(request.getDescription());
        if (request.getRequiresColdStorage() != null) {
            product.setRequiresColdStorage(request.getRequiresColdStorage());
        }
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        product.setCategory(category);
    }

    public ResponseProduct toResponse(Product product) {
        if (product == null) return null;

        return ResponseProduct.builder()
                .id(product.getId())
                .displayNo(product.getDisplayNo())
                .name(product.getName())
                .code(product.getCode())
                .description(product.getDescription())
                .requiresColdStorage(product.getRequiresColdStorage())
                .status(product.getStatus())
                .category(product.getCategory() != null ? categoryMapper.toResponse(product.getCategory()) : null)
                .createdBy(product.getCreatedBy())
                .updatedBy(product.getUpdatedBy())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
