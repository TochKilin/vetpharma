package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByVariantIdOrderByEffectiveFromDescIdDesc(Long variantId);

    Optional<PriceHistory> findFirstByVariantIdAndEffectiveToIsNullOrderByEffectiveFromDescIdDesc(Long variantId);
}
