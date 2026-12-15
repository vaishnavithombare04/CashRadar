package com.smartatm.repository;

import com.smartatm.entity.IssueReport;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link IssueReport} complaints and Module 9 complaint aggregations.
 */
@Repository
public interface IssueReportRepository extends JpaRepository<IssueReport, Long> {

    Optional<IssueReport> findByReferenceNumber(String referenceNumber);

    boolean existsByReferenceNumber(String referenceNumber);

    Optional<IssueReport> findTopByReferenceNumberStartingWithOrderByReferenceNumberDesc(String prefix);

    @EntityGraph(attributePaths = {"atm", "customer"})
    Optional<IssueReport> findWithDetailsByIssueId(Long issueId);

    @EntityGraph(attributePaths = {"atm", "customer"})
    List<IssueReport> findByCustomerUserIdOrderByCreatedAtDescIssueIdDesc(Long customerId);

    @EntityGraph(attributePaths = {"atm", "customer"})
    List<IssueReport> findAllByOrderByCreatedAtDescIssueIdDesc();

    @Query("SELECT i FROM IssueReport i JOIN FETCH i.atm JOIN FETCH i.customer "
         + "WHERE (:status IS NULL OR i.status = :status) "
         + "AND (:issueType IS NULL OR i.issueType = :issueType) "
         + "ORDER BY i.createdAt DESC, i.issueId DESC")
    List<IssueReport> findFilteredForAdmin(
            @Param("status") IssueStatus status,
            @Param("issueType") IssueType issueType);

    @Query("SELECT i.issueType, COUNT(i) FROM IssueReport i GROUP BY i.issueType")
    List<Object[]> countIssuesByType();

    @Query("SELECT i.status, COUNT(i) FROM IssueReport i GROUP BY i.status")
    List<Object[]> countIssuesByStatus();
}
