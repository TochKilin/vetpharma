package com.vetpharma.demo.Service;

import com.vetpharma.demo.DTO.PageResponse;
import com.vetpharma.demo.DTO.RequestSale;
import com.vetpharma.demo.DTO.RequestSaleItem;
import com.vetpharma.demo.DTO.ResponseSale;
import com.vetpharma.demo.Enums.MovementType;
import com.vetpharma.demo.Enums.PaymentMethod;
import com.vetpharma.demo.Enums.PaymentStatus;
import com.vetpharma.demo.Enums.ReferenceType;
import com.vetpharma.demo.Exceptions.BusinessException;
import com.vetpharma.demo.Exceptions.ResourceNotFoundException;
import com.vetpharma.demo.Mapper.ProductVariantMapper;
import com.vetpharma.demo.Mapper.SaleMapper;
import com.vetpharma.demo.Model.ProductVariant;
import com.vetpharma.demo.Model.Sale;
import com.vetpharma.demo.Model.SaleItem;
import com.vetpharma.demo.Model.StockBatch;
import com.vetpharma.demo.Repository.ProductVariantRepository;
import com.vetpharma.demo.Repository.SaleRepository;
import com.vetpharma.demo.Repository.SaleSpecification;
import com.vetpharma.demo.Repository.StockBatchRepository;
import com.vetpharma.demo.Util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductVariantRepository variantRepository;
    private final StockBatchRepository batchRepository;
    private final StockMovementService movementService;
    private final SaleMapper saleMapper;

    private record Allocation(ProductVariant variant, StockBatch batch, int quantity) {}

    @Transactional
    public ResponseSale create(RequestSale request) {
        LocalDate today = LocalDate.now();
        BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;

        Sale sale = Sale.builder()
                .invoiceNumber("TMP-" + UUID.randomUUID())
                .saleDate(OffsetDateTime.now())
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .discount(discount)
                .totalAmount(BigDecimal.ZERO)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(request.getPaymentStatus())
                .build();

        List<Allocation> allocations = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (RequestSaleItem line : request.getItems()) {
            ProductVariant variant = variantRepository.findById(line.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product variant not found with id: " + line.getVariantId()));
            if (!Boolean.TRUE.equals(variant.getStatus())) {
                throw new BusinessException(ProductVariantMapper.label(variant) + " is inactive");
            }

            BigDecimal unitPrice = line.getUnitPrice() != null ? line.getUnitPrice() : variant.getSellingPrice();

            int remaining = line.getQuantity();
            for (StockBatch batch : batchRepository.findAvailableForSale(variant.getId(), today)) {
                if (remaining == 0) break;

                int take = Math.min(remaining, batch.getQuantityOnHand());
                batch.setQuantityOnHand(batch.getQuantityOnHand() - take);
                remaining -= take;

                BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(take));
                subtotal = subtotal.add(lineSubtotal);

                sale.addItem(SaleItem.builder()
                        .variant(variant)
                        .batch(batch)
                        .quantity(take)
                        .unitPrice(unitPrice)
                        .subtotal(lineSubtotal)
                        .build());
                allocations.add(new Allocation(variant, batch, take));
            }

            if (remaining > 0) {
                int available = line.getQuantity() - remaining;
                throw new BusinessException("Insufficient stock for " + ProductVariantMapper.label(variant)
                        + ": requested " + line.getQuantity() + ", available " + available);
            }
        }

        if (discount.compareTo(subtotal) > 0) {
            throw new BusinessException("Discount cannot be greater than the sale subtotal");
        }
        sale.setTotalAmount(subtotal.subtract(discount));

        Sale saved = saleRepository.saveAndFlush(sale);
        saved.setInvoiceNumber(String.format("INV-%d-%06d", today.getYear(), saved.getId()));
        saved = saleRepository.save(saved);

        for (Allocation a : allocations) {
            movementService.record(a.variant(), a.batch(), MovementType.OUT, -a.quantity(),
                    ReferenceType.SALE, saved.getId(), "Sale " + saved.getInvoiceNumber());
        }
        return saleMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResponseSale getById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
        return saleMapper.toResponse(sale);
    }

    @Transactional(readOnly = true)
    public PageResponse<ResponseSale> filter(
            String keyword, PaymentStatus paymentStatus, PaymentMethod paymentMethod,
            LocalDate startDate, LocalDate endDate,
            String sortBy, String sortDir, int pageNumber, int pageSize
    ) {
        Specification<Sale> spec = Specification.where(SaleSpecification.keyword(keyword))
                .and(SaleSpecification.hasPaymentStatus(paymentStatus))
                .and(SaleSpecification.hasPaymentMethod(paymentMethod))
                .and(SaleSpecification.saleDateBetween(PageUtil.startOfDay(startDate), PageUtil.endOfDay(endDate)));

        Pageable pageable = PageUtil.of(pageNumber, pageSize, sortBy, sortDir,
                List.of("id", "invoiceNumber", "saleDate", "totalAmount", "paymentStatus"));

        Page<Sale> page = saleRepository.findAll(spec, pageable);
        return PageResponse.mapFrom(page, saleMapper::toResponse);
    }
}
