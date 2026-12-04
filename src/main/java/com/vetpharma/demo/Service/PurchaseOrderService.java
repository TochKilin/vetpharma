package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.*;
import com.vetpharma.demo.Exceptions.BusinessException;
import com.vetpharma.demo.Exceptions.DuplicateResourceException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.PurchaseOrderMapper;
import com.vetpharma.demo.Model.*;
import com.vetpharma.demo.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.PurchaseStatus;
import com.vetpharma.demo.Enums.ReferenceType;
import com.vetpharma.demo.Util.PageUtil;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductVariantRepository variantRepository;
    private final StockBatchRepository batchRepository;
    private final StockMovementService movementService;
    private final PurchaseOrderMapper purchaseOrderMapper;

    @Transactional
    public ResponsePurchaseOrder create(RequestPurchaseOrder request) {
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + request.getSupplierId()));
        if (!Boolean.TRUE.equals(supplier.getStatus())) {
            throw new BusinessException("Supplier is inactive");
        }

        LocalDate orderDate = request.getOrderDate() != null ? request.getOrderDate() : LocalDate.now();
        if (request.getExpectedDate() != null && request.getExpectedDate().isBefore(orderDate)) {
            throw new BusinessException("Expected date cannot be before order date");
        }

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber("TMP-" + UUID.randomUUID())
                .supplier(supplier)
                .orderDate(orderDate)
                .expectedDate(request.getExpectedDate())
                .status(PurchaseStatus.DRAFT)
                .note(request.getNote())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (RequestPurchaseOrderItem line : request.getItems()) {
            ProductVariant variant = variantRepository.findById(line.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product variant not found with id: " + line.getVariantId()));
            BigDecimal subtotal = line.getUnitCost().multiply(BigDecimal.valueOf(line.getQuantity()));
            total = total.add(subtotal);
            po.addItem(PurchaseOrderItem.builder()
                    .variant(variant)
                    .quantity(line.getQuantity())
                    .unitCost(line.getUnitCost())
                    .subtotal(subtotal)
                    .build());
        }
        po.setTotalAmount(total);

        PurchaseOrder saved = purchaseOrderRepository.saveAndFlush(po);
        saved.setPoNumber(String.format("PO-%d-%04d", orderDate.getYear(), saved.getId()));
        return purchaseOrderMapper.toResponse(purchaseOrderRepository.save(saved));
    }

    @Transactional(readOnly = true)
    public ResponsePurchaseOrder getById(Long id) {
        return purchaseOrderMapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ResponsePurchaseOrder> filter(
            String keyword, PurchaseStatus status, Long supplierId, LocalDate startDate, LocalDate endDate,
            String sortBy, String sortDir, int pageNumber, int pageSize
    ) {
        Specification<PurchaseOrder> spec = Specification.where(PurchaseOrderSpecification.keyword(keyword))
                .and(PurchaseOrderSpecification.hasStatus(status))
                .and(PurchaseOrderSpecification.hasSupplierId(supplierId))
                .and(PurchaseOrderSpecification.orderDateBetween(startDate, endDate));

        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir,
                List.of("id", "poNumber", "orderDate", "status", "totalAmount", "createdAt"));

        Page<PurchaseOrder> page = purchaseOrderRepository.findAll(spec, pageable);
        return PageResponse.mapFrom(page, purchaseOrderMapper::toResponse);
    }

    // DRAFT -> ORDERED
    @Transactional
    public ResponsePurchaseOrder markOrdered(Long id) {
        PurchaseOrder po = find(id);
        if (po.getStatus() != PurchaseStatus.DRAFT) {
            throw new BusinessException("Only DRAFT purchase orders can be marked as ORDERED");
        }
        po.setStatus(PurchaseStatus.ORDERED);
        return purchaseOrderMapper.toResponse(purchaseOrderRepository.save(po));
    }

    // DRAFT | ORDERED -> CANCELLED
    @Transactional
    public ResponsePurchaseOrder cancel(Long id) {
        PurchaseOrder po = find(id);
        if (po.getStatus() == PurchaseStatus.RECEIVED || po.getStatus() == PurchaseStatus.CANCELLED) {
            throw new BusinessException("Purchase order is already " + po.getStatus());
        }
        po.setStatus(PurchaseStatus.CANCELLED);
        return purchaseOrderMapper.toResponse(purchaseOrderRepository.save(po));
    }

    // ទទួលទំនិញ => បង្កើត StockBatch + StockMovement(IN) ហើយ status = RECEIVED
    @Transactional
    public ResponsePurchaseOrder receive(Long id, RequestReceivePurchaseOrder request) {
        PurchaseOrder po = find(id);
        if (po.getStatus() == PurchaseStatus.RECEIVED || po.getStatus() == PurchaseStatus.CANCELLED) {
            throw new BusinessException("Purchase order is already " + po.getStatus());
        }

        // ត្រូវទទួលគ្រប់មុខទំនិញក្នុង PO ម្តងគត់
        Set<Long> itemIds = new HashSet<>();
        po.getItems().forEach(i -> itemIds.add(i.getId()));
        Set<Long> lineIds = new HashSet<>();
        for (RequestReceiveLine line : request.getLines()) {
            if (!lineIds.add(line.getItemId())) {
                throw new BusinessException("Item " + line.getItemId() + " appears more than once");
            }
        }
        if (!itemIds.equals(lineIds)) {
            throw new BusinessException("Receive lines must cover every item of the purchase order exactly once");
        }

        LocalDate today = LocalDate.now();
        LocalDate receivedDate = request.getReceivedDate() != null ? request.getReceivedDate() : today;

        for (RequestReceiveLine line : request.getLines()) {
            PurchaseOrderItem item = po.getItems().stream()
                    .filter(i -> i.getId().equals(line.getItemId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("Item " + line.getItemId() + " not in this purchase order"));

            if (line.getExpiryDate().isBefore(today)) {
                throw new BusinessException("Cannot receive an expired batch: " + line.getBatchNumber());
            }
            if (line.getManufactureDate() != null && line.getManufactureDate().isAfter(line.getExpiryDate())) {
                throw new BusinessException("Manufacture date cannot be after expiry date: " + line.getBatchNumber());
            }

            String batchNumber = line.getBatchNumber().trim();
            if (batchRepository.existsByVariantIdAndBatchNumber(item.getVariant().getId(), batchNumber)) {
                throw new DuplicateResourceException("Batch " + batchNumber + " already exists for this variant");
            }

            int qty = line.getQuantityReceived() != null ? line.getQuantityReceived() : item.getQuantity();

            StockBatch batch = batchRepository.save(StockBatch.builder()
                    .variant(item.getVariant())
                    .supplier(po.getSupplier())
                    .batchNumber(batchNumber)
                    .manufactureDate(line.getManufactureDate())
                    .expiryDate(line.getExpiryDate())
                    .quantityReceived(qty)
                    .quantityOnHand(qty)
                    .costPrice(item.getUnitCost())
                    .receivedDate(receivedDate)
                    .build());

            movementService.record(item.getVariant(), batch, MovementType.IN, qty,
                    ReferenceType.PURCHASE, po.getId(), "Receive " + po.getPoNumber());
        }

        po.setStatus(PurchaseStatus.RECEIVED);
        return purchaseOrderMapper.toResponse(purchaseOrderRepository.save(po));
    }

    private PurchaseOrder find(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
    }
}
