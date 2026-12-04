package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long>, JpaSpecificationExecutor<ProductVariant> {

    boolean existsBySku(String sku);

    boolean existsByProductIdAndPackageLabelIgnoreCase(Long productId, String packageLabel);

    boolean existsByProductId(Long productId);

    @Query("""
            select v from ProductVariant v
            where v.status = true
              and v.reorderLevel is not null
              and coalesce((select sum(b.quantityOnHand) from StockBatch b where b.variant = v), 0L) <= v.reorderLevel
            order by v.id
            """)
    List<ProductVariant> findLowStock();
}
