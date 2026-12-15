package com.smartatm.repository;

import com.smartatm.entity.CashUpdate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link CashUpdate} cash availability snapshots.
 */
@Repository
public interface CashUpdateRepository extends JpaRepository<CashUpdate, Long> {

    @EntityGraph(attributePaths = {"details", "details.denomination"})
    Optional<CashUpdate> findTopByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(Long atmId);

    @EntityGraph(attributePaths = {"updatedBy", "details", "details.denomination"})
    List<CashUpdate> findByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(Long atmId);

    @Query("SELECT c FROM CashUpdate c JOIN FETCH c.atm WHERE c.atm.atmId IN :atmIds "
         + "ORDER BY c.updateTime DESC, c.cashUpdateId DESC")
    List<CashUpdate> findByAtmIdsOrderByUpdateTimeDesc(@Param("atmIds") Collection<Long> atmIds);

    @Query("SELECT c FROM CashUpdate c JOIN FETCH c.atm a "
         + "WHERE a.active = true AND a.operationalStatus = com.smartatm.enums.OperationalStatus.ACTIVE "
         + "AND c.cashUpdateId = ("
         + "    SELECT MAX(c2.cashUpdateId) FROM CashUpdate c2 "
         + "    WHERE c2.atm.atmId = a.atmId "
         + "    AND c2.updateTime = (SELECT MAX(c3.updateTime) FROM CashUpdate c3 WHERE c3.atm.atmId = a.atmId)"
         + ") "
         + "ORDER BY c.updateTime DESC")
    List<CashUpdate> findLatestUpdatesForActiveAtms(Pageable pageable);

    @Query("SELECT c FROM CashUpdate c JOIN FETCH c.atm LEFT JOIN FETCH c.updatedBy "
         + "ORDER BY c.updateTime DESC, c.cashUpdateId DESC")
    List<CashUpdate> findRecentCashUpdates(Pageable pageable);

    @Query("SELECT d.denomination.denominationValue, COALESCE(SUM(d.noteCount), 0), "
         + "COALESCE(SUM(d.estimatedAmount), 0) "
         + "FROM CashUpdateDetail d "
         + "WHERE d.cashUpdate.cashUpdateId IN :cashUpdateIds "
         + "GROUP BY d.denomination.denominationValue "
         + "ORDER BY d.denomination.denominationValue DESC")
    List<Object[]> sumDenominationBreakdownForUpdates(@Param("cashUpdateIds") Collection<Long> cashUpdateIds);
}
