package com.smartatm.repository;

import com.smartatm.entity.IssueHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link IssueHistory} status audit entries.
 */
@Repository
public interface IssueHistoryRepository extends JpaRepository<IssueHistory, Long> {

    @EntityGraph(attributePaths = "changedBy")
    List<IssueHistory> findByIssueReportIssueIdOrderByChangedAtAscHistoryIdAsc(Long issueId);
}
