package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.ResponseStockMovement;
import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Mapper.StockMovementMapper;
import com.vetpharma.demo.Model.ProductVariant;
import com.vetpharma.demo.Model.StockBatch;
import com.vetpharma.demo.Model.StockMovement;
import com.vetpharma.demo.Repository.StockMovementRepository;
import com.vetpharma.demo.Repository.StockMovementSpecification;
import com.vetpharma.demo.Util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vetpharma.demo.Enums.ReferenceType;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository movementRepository;
    private final StockMovementMapper movementMapper;

    public StockMovement record(ProductVariant variant, StockBatch batch, MovementType type, int quantity,
                                ReferenceType referenceType, Long referenceId, String reason) {
        return movementRepository.save(StockMovement.builder()
                .variant(variant)
                .batch(batch)
                .type(type)
                .quantity(quantity)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .reason(reason)
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<ResponseStockMovement> filter(
            Long variantId, Long batchId, MovementType type, ReferenceType referenceType,
            LocalDate startDate, LocalDate endDate,
            String sortBy, String sortDir, int pageNumber, int pageSize
    ) {
        Specification<StockMovement> spec = Specification.where(StockMovementSpecification.hasVariantId(variantId))
                .and(StockMovementSpecification.hasBatchId(batchId))
                .and(StockMovementSpecification.hasType(type))
                .and(StockMovementSpecification.hasReferenceType(referenceType))
                .and(StockMovementSpecification.createdBetween(PageUtil.startOfDay(startDate), PageUtil.endOfDay(endDate)));

        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir, List.of("id", "type", "quantity", "createdAt"));
        Page<StockMovement> page = movementRepository.findAll(spec, pageable);
        return PageResponse.mapFrom(page, movementMapper::toResponse);
    }
}
