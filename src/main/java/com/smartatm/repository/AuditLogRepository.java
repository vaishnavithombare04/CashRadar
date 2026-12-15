package com.smartatm.repository;

import com.smartatm.entity.AuditLog;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link AuditLog} persistence, pagination, and filtered audit queries.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @EntityGraph(attributePaths = "actorUser")
    Page<AuditLog> findByEntityTypeOrderByCreatedAtDesc(String entityType, Pageable pageable);

    @EntityGraph(attributePaths = "actorUser")
    Page<AuditLog> findByActionOrderByCreatedAtDesc(String action, Pageable pageable);

    @EntityGraph(attributePaths = "actorUser")
    Page<AuditLog> findByActorUserUserIdOrderByCreatedAtDesc(Long actorUserId, Pageable pageable);

    @EntityGraph(attributePaths = "actorUser")
    Page<AuditLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            Pageable pageable);

    @Query("SELECT DISTINCT a.entityType FROM AuditLog a ORDER BY a.entityType ASC")
    List<String> findDistinctEntityTypes();

    @Query("SELECT DISTINCT a.action FROM AuditLog a ORDER BY a.action ASC")
    List<String> findDistinctActions();

    /**
     * Searches audit logs with optional filters for entity type, action, actor (user ID or keyword),
     * and creation timestamp range. Uses a separate countQuery to avoid pagination issues with fetch joins.
     */
    @Query(
        value = "SELECT a FROM AuditLog a LEFT JOIN FETCH a.actorUser u "
              + "WHERE (:entityType IS NULL OR UPPER(a.entityType) = UPPER(:entityType)) "
              + "AND (:action IS NULL OR UPPER(a.action) = UPPER(:action)) "
              + "AND (:actorUserId IS NULL OR (u IS NOT NULL AND u.userId = :actorUserId)) "
              + "AND (:actorKeyword IS NULL OR ("
              + "    (u IS NOT NULL AND ("
              + "        LOWER(u.fullName) LIKE LOWER(CONCAT('%', :actorKeyword, '%')) "
              + "        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :actorKeyword, '%'))"
              + "    )) "
              + "    OR (u IS NULL AND LOWER('SYSTEM') LIKE LOWER(CONCAT('%', :actorKeyword, '%')))"
              + ")) "
              + "AND (:startDateTime IS NULL OR a.createdAt >= :startDateTime) "
              + "AND (:endDateTime IS NULL OR a.createdAt <= :endDateTime)",
        countQuery = "SELECT COUNT(a) FROM AuditLog a LEFT JOIN a.actorUser u "
              + "WHERE (:entityType IS NULL OR UPPER(a.entityType) = UPPER(:entityType)) "
              + "AND (:action IS NULL OR UPPER(a.action) = UPPER(:action)) "
              + "AND (:actorUserId IS NULL OR (u IS NOT NULL AND u.userId = :actorUserId)) "
              + "AND (:actorKeyword IS NULL OR ("
              + "    (u IS NOT NULL AND ("
              + "        LOWER(u.fullName) LIKE LOWER(CONCAT('%', :actorKeyword, '%')) "
              + "        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :actorKeyword, '%'))"
              + "    )) "
              + "    OR (u IS NULL AND LOWER('SYSTEM') LIKE LOWER(CONCAT('%', :actorKeyword, '%')))"
              + ")) "
              + "AND (:startDateTime IS NULL OR a.createdAt >= :startDateTime) "
              + "AND (:endDateTime IS NULL OR a.createdAt <= :endDateTime)"
    )
    Page<AuditLog> searchAuditLogs(
            @Param("entityType") String entityType,
            @Param("action") String action,
            @Param("actorUserId") Long actorUserId,
            @Param("actorKeyword") String actorKeyword,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            Pageable pageable);

    @Query("SELECT a.entityType, a.action, COUNT(a), MAX(a.createdAt) "
         + "FROM AuditLog a "
         + "GROUP BY a.entityType, a.action "
         + "ORDER BY COUNT(a) DESC, a.entityType ASC, a.action ASC")
    List<Object[]> summarizeAuditActivities();
}
