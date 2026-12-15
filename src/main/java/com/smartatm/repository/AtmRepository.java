package com.smartatm.repository;

import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Atm} entities, including Module 2 ATM Master lookups
 * and Module 3 dynamic customer search queries.
 */
@Repository
public interface AtmRepository extends JpaRepository<Atm, Long> {

    Optional<Atm> findByAtmCode(String atmCode);

    boolean existsByAtmCode(String atmCode);

    boolean existsByAtmCodeAndAtmIdNot(String atmCode, Long atmId);

    List<Atm> findByActiveTrue();

    List<Atm> findByOperationalStatus(OperationalStatus status);

    List<Atm> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "supportedServices")
    Optional<Atm> findByAtmIdAndActiveTrue(Long atmId);

    List<Atm> findTop6ByActiveTrueAndOperationalStatusOrderByCreatedAtDesc(OperationalStatus operationalStatus);

    /**
     * Searches active ATMs matching optional city, area, PIN code, operational status,
     * and supported service filters with pagination. Inactive ATMs (active = false)
     * are always excluded from customer search results.
     */
    @Query(
        value = "SELECT a FROM Atm a "
              + "WHERE a.active = true "
              + "AND (:city IS NULL OR LOWER(a.city) LIKE LOWER(CONCAT('%', :city, '%'))) "
              + "AND (:area IS NULL OR LOWER(a.area) LIKE LOWER(CONCAT('%', :area, '%'))) "
              + "AND (:pinCode IS NULL OR a.pinCode LIKE CONCAT('%', :pinCode, '%')) "
              + "AND (:status IS NULL OR a.operationalStatus = :status) "
              + "AND (:filterByServices = false OR EXISTS ("
              + "    SELECT s FROM a.supportedServices s WHERE s.serviceId IN :serviceIds"
              + "))",
        countQuery = "SELECT COUNT(a) FROM Atm a "
              + "WHERE a.active = true "
              + "AND (:city IS NULL OR LOWER(a.city) LIKE LOWER(CONCAT('%', :city, '%'))) "
              + "AND (:area IS NULL OR LOWER(a.area) LIKE LOWER(CONCAT('%', :area, '%'))) "
              + "AND (:pinCode IS NULL OR a.pinCode LIKE CONCAT('%', :pinCode, '%')) "
              + "AND (:status IS NULL OR a.operationalStatus = :status) "
              + "AND (:filterByServices = false OR EXISTS ("
              + "    SELECT s FROM a.supportedServices s WHERE s.serviceId IN :serviceIds"
              + "))"
    )
    Page<Atm> searchActiveAtms(
            @Param("city") String city,
            @Param("area") String area,
            @Param("pinCode") String pinCode,
            @Param("status") OperationalStatus status,
            @Param("filterByServices") boolean filterByServices,
            @Param("serviceIds") Collection<Long> serviceIds,
            Pageable pageable);

    @Query("SELECT a.city, COUNT(a), SUM(CASE WHEN a.active = true THEN 1 ELSE 0 END) "
         + "FROM Atm a GROUP BY a.city ORDER BY COUNT(a) DESC, a.city ASC")
    List<Object[]> countAtmsByCity();

    @Query("SELECT a.city, a.area, COUNT(a), SUM(CASE WHEN a.active = true THEN 1 ELSE 0 END) "
         + "FROM Atm a GROUP BY a.city, a.area ORDER BY a.city ASC, a.area ASC")
    List<Object[]> countAtmsByArea();

    @Query("SELECT a.operationalStatus, COUNT(a) FROM Atm a WHERE a.active = true GROUP BY a.operationalStatus")
    List<Object[]> countActiveAtmsByOperationalStatus();

    long countByActiveTrue();

    long countByActiveFalse();
}
