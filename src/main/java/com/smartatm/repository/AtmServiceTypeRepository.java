package com.smartatm.repository;

import com.smartatm.entity.AtmServiceType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link AtmServiceType} master records.
 */
@Repository
public interface AtmServiceTypeRepository extends JpaRepository<AtmServiceType, Long> {

    List<AtmServiceType> findAllByOrderByServiceNameAsc();

    Optional<AtmServiceType> findByServiceNameIgnoreCase(String serviceName);

    boolean existsByServiceNameIgnoreCase(String serviceName);
}
