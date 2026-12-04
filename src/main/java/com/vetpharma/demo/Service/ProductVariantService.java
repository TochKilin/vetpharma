package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestProductVariant;
import com.vetpharma.demo.DTO.ResponsePriceHistory;
import com.vetpharma.demo.DTO.ResponseProductVariant;
import com.vetpharma.demo.Exceptions.BusinessException;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.ProductVariantMapper;
import com.vetpharma.demo.Model.PriceHistory;
import com.vetpharma.demo.Model.Product;
import com.vetpharma.demo.Model.ProductVariant;
import com.vetpharma.demo.Repository.*;
import com.vetpharma.demo.Util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final StockBatchRepository stockBatchRepository;
    private final ProductVariantMapper variantMapper;

    @Transactional
    public ResponseProductVariant create(RequestProductVariant request) {
        Product product = findProduct(request.getProductId());

        String sku = normalizeSku(request.getSku());
        if (sku != null && variantRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("SKU " + sku + " already exists");
        }
        String label = request.getPackageLabel().trim();
        if (variantRepository.existsByProductIdAndPackageLabelIgnoreCase(product.getId(), label)) {
            throw new DuplicateResourceException("Variant '" + label + "' already exists for product " + product.getName());
        }

        ProductVariant saved = variantRepository.save(variantMapper.toEntity(request, product));
        openPriceHistory(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResponseProductVariant getById(Long id) {
        return toResponse(findVariant(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ResponseProductVariant> filter(
            String keyword, Boolean status, Long productId, Long categoryId,
            String sortBy, String sortDir, int pageNumber, int pageSize
    ) {
        Specification<ProductVariant> spec = Specification.where(ProductVariantSpecification.keyword(keyword))
                .and(ProductVariantSpecification.hasStatus(status))
                .and(ProductVariantSpecification.hasProductId(productId))
                .and(ProductVariantSpecification.hasCategoryId(categoryId));

        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir,
                List.of("id", "packageLabel", "sellingPrice", "costPrice", "status", "createdAt"));

        Page<ProductVariant> page = variantRepository.findAll(spec, pageable);
        return PageResponse.mapFrom(page, this::toResponse);
    }

    // Variant ដែលស្តុកសរុប <= reorderLevel
    @Transactional(readOnly = true)
    public List<ResponseProductVariant> lowStock() {
        return variantRepository.findLowStock().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ResponsePriceHistory> priceHistory(Long id) {
        findVariant(id);
        return priceHistoryRepository.findByVariantIdOrderByEffectiveFromDescIdDesc(id)
                .stream().map(variantMapper::toResponse).toList();
    }

    @Transactional
    public ResponseProductVariant update(Long id, RequestProductVariant request) {
        ProductVariant variant = findVariant(id);
        Product product = findProduct(request.getProductId());

        String sku = normalizeSku(request.getSku());
        if (sku != null && !sku.equals(variant.getSku()) && variantRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("SKU " + sku + " already exists");
        }

        String label = request.getPackageLabel().trim();
        boolean sameIdentity = label.equalsIgnoreCase(variant.getPackageLabel())
                && product.getId().equals(variant.getProduct().getId());
        if (!sameIdentity && variantRepository.existsByProductIdAndPackageLabelIgnoreCase(product.getId(), label)) {
            throw new DuplicateResourceException("Variant '" + label + "' already exists for product " + product.getName());
        }

        java.math.BigDecimal oldPrice = variant.getSellingPrice();
        variantMapper.updateEntity(variant, request, product);
        ProductVariant saved = variantRepository.save(variant);

        if (oldPrice.compareTo(saved.getSellingPrice()) != 0) {
            priceHistoryRepository
                    .findFirstByVariantIdAndEffectiveToIsNullOrderByEffectiveFromDescIdDesc(saved.getId())
                    .ifPresent(h -> {
                        h.setEffectiveTo(LocalDate.now());
                        priceHistoryRepository.save(h);
                    });
            openPriceHistory(saved);
        }
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        ProductVariant variant = findVariant(id);
        if (stockBatchRepository.existsByVariantId(id)) {
            throw new BusinessException("Cannot delete variant that has stock batches. Set status to inactive instead");
        }
        priceHistoryRepository.deleteAll(priceHistoryRepository.findByVariantIdOrderByEffectiveFromDescIdDesc(id));
        variantRepository.delete(variant);
    }

    // helpers
    private void openPriceHistory(ProductVariant variant) {
        priceHistoryRepository.save(PriceHistory.builder()
                .variant(variant)
                .price(variant.getSellingPrice())
                .effectiveFrom(LocalDate.now())
                .build());
    }

    private ResponseProductVariant toResponse(ProductVariant v) {
        Long stock = stockBatchRepository.sumQuantityOnHand(v.getId());
        return variantMapper.toResponse(v, stock == null ? 0L : stock);
    }

    private ProductVariant findVariant(Long id) {
        return variantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found with id: " + id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private String normalizeSku(String sku) {
        return (sku == null || sku.isBlank()) ? null : sku.trim();
    }
}
