package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.StockBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockBatchRepository extends JpaRepository<StockBatch, Long>, JpaSpecificationExecutor<StockBatch> {

    boolean existsByVariantIdAndBatchNumber(Long variantId, String batchNumber);

    boolean existsByVariantId(Long variantId);

    @Query("select coalesce(sum(b.quantityOnHand), 0L) from StockBatch b where b.variant.id = :variantId")
    Long sumQuantityOnHand(@Param("variantId") Long variantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select b from StockBatch b
            where b.variant.id = :variantId
              and b.quantityOnHand > 0
              and b.expiryDate >= :today
            order by b.expiryDate asc, b.id asc
            """)
    List<StockBatch> findAvailableForSale(@Param("variantId") Long variantId, @Param("today") LocalDate today);
}
