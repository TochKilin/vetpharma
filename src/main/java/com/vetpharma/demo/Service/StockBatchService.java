package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestStockAdjust;
import com.vetpharma.demo.DTO.RequestStockBatch;
import com.vetpharma.demo.DTO.ResponseStockBatch;
import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.ReferenceType;
import com.vetpharma.demo.Exceptions.BusinessException;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.StockBatchMapper;
import com.vetpharma.demo.Model.ProductVariant;
import com.vetpharma.demo.Model.StockBatch;
import com.vetpharma.demo.Model.Supplier;
import com.vetpharma.demo.Repository.ProductVariantRepository;
import com.vetpharma.demo.Repository.StockBatchRepository;
import com.vetpharma.demo.Repository.StockBatchSpecification;
import com.vetpharma.demo.Repository.SupplierRepository;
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
public class StockBatchService {

    private final StockBatchRepository batchRepository;
    private final ProductVariantRepository variantRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementService movementService;
    private final StockBatchMapper batchMapper;

    // ទទួលស្តុកដោយផ្ទាល់ (មិនឆ្លងកាត់ PurchaseOrder) ឧ. ស្តុកដើមគ្រា
    @Transactional
    public ResponseStockBatch create(RequestStockBatch request) {
        ProductVariant variant = variantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found with id: " + request.getVariantId()));

        Supplier supplier = null;
        if (request.getSupplierId() != null) {
            supplier = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + request.getSupplierId()));
        }

        String batchNumber = request.getBatchNumber().trim();
        if (batchRepository.existsByVariantIdAndBatchNumber(variant.getId(), batchNumber)) {
            throw new DuplicateResourceException("Batch " + batchNumber + " already exists for this variant");
        }
        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot receive a batch that is already expired");
        }
        if (request.getManufactureDate() != null && request.getManufactureDate().isAfter(request.getExpiryDate())) {
            throw new BusinessException("Manufacture date cannot be after expiry date");
        }

        StockBatch batch = batchRepository.save(StockBatch.builder()
                .variant(variant)
                .supplier(supplier)
                .batchNumber(batchNumber)
                .manufactureDate(request.getManufactureDate())
                .expiryDate(request.getExpiryDate())
                .quantityReceived(request.getQuantity())
                .quantityOnHand(request.getQuantity())
                .costPrice(request.getCostPrice())
                .receivedDate(request.getReceivedDate() != null ? request.getReceivedDate() : LocalDate.now())
                .build());

        movementService.record(variant, batch, MovementType.IN, request.getQuantity(),
                ReferenceType.MANUAL, null, "Manual stock receive");
        return batchMapper.toResponse(batch);
    }

    @Transactional(readOnly = true)
    public ResponseStockBatch getById(Long id) {
        return batchMapper.toResponse(find(id));
    }

    // expiringWithinDays: ឧ. 90 => Batch ដែលផុតកំណត់ក្នុង 90 ថ្ងៃខាងមុខ (រួមទាំងដែលផុតរួច)
    @Transactional(readOnly = true)
    public PageResponse<ResponseStockBatch> filter(
            Long variantId, Long supplierId, Boolean inStockOnly, Integer expiringWithinDays,
            String sortBy, String sortDir, int pageNumber, int pageSize
    ) {
        LocalDate expiryLimit = expiringWithinDays != null ? LocalDate.now().plusDays(expiringWithinDays) : null;

        Specification<StockBatch> spec = Specification.where(StockBatchSpecification.hasVariantId(variantId))
                .and(StockBatchSpecification.hasSupplierId(supplierId))
                .and(StockBatchSpecification.inStockOnly(inStockOnly))
                .and(StockBatchSpecification.expiresOnOrBefore(expiryLimit));

        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir,
                List.of("id", "expiryDate", "receivedDate", "quantityOnHand", "createdAt"));

        Page<StockBatch> page = batchRepository.findAll(spec, pageable);
        return PageResponse.mapFrom(page, batchMapper::toResponse);
    }

    // កែចំនួនស្តុកតាមការរាប់ជាក់ស្តែង
    @Transactional
    public ResponseStockBatch adjust(Long id, RequestStockAdjust request) {
        StockBatch batch = find(id);
        int delta = request.getNewQuantity() - batch.getQuantityOnHand();
        if (delta == 0) {
            throw new BusinessException("New quantity is the same as the current quantity");
        }
        batch.setQuantityOnHand(request.getNewQuantity());
        StockBatch saved = batchRepository.save(batch);
        movementService.record(saved.getVariant(), saved, MovementType.ADJUST, delta,
                ReferenceType.ADJUSTMENT, saved.getId(), request.getReason());
        return batchMapper.toResponse(saved);
    }

    // ដកស្តុកចោលពេល Batch ផុតកំណត់
    @Transactional
    public ResponseStockBatch expire(Long id) {
        StockBatch batch = find(id);
        if (!batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Batch has not expired yet. Use adjust instead");
        }
        if (batch.getQuantityOnHand() <= 0) {
            throw new BusinessException("Batch has no stock left");
        }
        int removed = batch.getQuantityOnHand();
        batch.setQuantityOnHand(0);
        StockBatch saved = batchRepository.save(batch);
        movementService.record(saved.getVariant(), saved, MovementType.EXPIRED, -removed,
                ReferenceType.ADJUSTMENT, saved.getId(), "Batch expired on " + saved.getExpiryDate());
        return batchMapper.toResponse(saved);
    }

    private StockBatch find(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock batch not found with id: " + id));
    }
}
