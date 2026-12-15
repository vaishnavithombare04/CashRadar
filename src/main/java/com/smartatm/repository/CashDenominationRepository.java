package com.smartatm.repository;

import com.smartatm.entity.CashDenomination;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for configurable {@link CashDenomination} records.
 */
@Repository
public interface CashDenominationRepository extends JpaRepository<CashDenomination, Long> {

    List<CashDenomination> findByActiveTrueOrderByDenominationValueAsc();

    boolean existsByDenominationValue(Integer denominationValue);
}

