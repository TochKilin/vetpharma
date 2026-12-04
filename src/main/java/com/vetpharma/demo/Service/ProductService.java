package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestProduct;
import com.vetpharma.demo.DTO.ResponseProduct;
import com.vetpharma.demo.Exceptions.BusinessException;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.ProductMapper;
import com.vetpharma.demo.Model.Category;
import com.vetpharma.demo.Repository.CategoryRepository;
import com.vetpharma.demo.Repository.ProductRepository;
import com.vetpharma.demo.Repository.ProductVariantRepository;
import com.vetpharma.demo.Util.PageUtil;
import lombok.RequiredArgsConstructor;
import com.vetpharma.demo.Model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ResponseProduct createProduct(RequestProduct request) {
        if (productRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Product with code " + request.getCode() + " already exists");
        }

        Category category = findCategory(request.getCategoryId());

        Product product = productMapper.toEntity(request, category);
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    public ResponseProduct getProductById(Long id) {
        return productMapper.toResponse(findProduct(id));
    }

    public PageResponse<ResponseProduct> getAllProducts(int pageNumber, int pageSize, String sortBy, String sortDir) {
        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir,
                List.of("id", "displayNo", "name", "code", "createdAt"));

        Page<Product> page = productRepository.findAll(pageable);
        return PageResponse.mapFrom(page, productMapper::toResponse);
    }

    public ResponseProduct updateProduct(Long id, RequestProduct request) {
        Product product = findProduct(id);

        if (!product.getCode().equals(request.getCode()) && productRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Product with code " + request.getCode() + " already exists");
        }

        Category category = findCategory(request.getCategoryId());

        productMapper.updateEntity(product, request, category);
        Product updatedProduct = productRepository.save(product);
        return productMapper.toResponse(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        if (productVariantRepository.existsByProductId(id)) {
            throw new BusinessException("Cannot delete product that has variants. Delete the variants first or set status to inactive");
        }
        productRepository.delete(product);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}
