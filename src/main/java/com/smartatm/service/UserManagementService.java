package com.smartatm.service;

import com.smartatm.dto.UserSummaryDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.repository.UserRepository;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages System Administrator user directory listing, role assignment,
 * and account status toggling with self-demotion and last-sysadmin safeguards.
 */
@Service
public class UserManagementService {

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final UserRepository userRepository;
    private final AuditService auditService;

    public UserManagementService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDescUserIdDesc().stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Long findUserIdByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(email.trim())
                .map(User::getUserId)
                .orElse(null);
    }

    /**
     * Assigns a new {@link Role} to a user while preventing self-demotion and protecting
     * the last active {@link Role#ROLE_SYS_ADMIN}. Records an audit log on actual role change.
     */
    @Transactional
    public User updateUserRole(Long targetUserId, Role newRole, Long currentAdminUserId) {
        if (targetUserId == null) {
            throw new IllegalArgumentException("User ID must be provided.");
        }
        if (newRole == null) {
            throw new IllegalArgumentException("Please select a valid role.");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + targetUserId));

        Role oldRole = targetUser.getRole();
        if (oldRole == newRole) {
            return targetUser;
        }

        if (currentAdminUserId != null
                && currentAdminUserId.equals(targetUserId)
                && newRole != Role.ROLE_SYS_ADMIN) {
            throw new IllegalStateException("Administrators cannot demote their own role.");
        }

        if (oldRole == Role.ROLE_SYS_ADMIN
                && targetUser.isActive()
                && newRole != Role.ROLE_SYS_ADMIN
                && userRepository.countByRoleAndActiveTrue(Role.ROLE_SYS_ADMIN) <= 1) {
            throw new IllegalStateException("Cannot demote the last active System Administrator.");
        }

        targetUser.setRole(newRole);
        User saved = userRepository.save(targetUser);

        auditService.logAction(
                AuditService.ACTION_UPDATE_USER_ROLE,
                AuditService.ENTITY_USER,
                saved.getUserId(),
                "Updated role for " + saved.getEmail() + " from " + oldRole + " to " + newRole
        );

        return saved;
    }

    /**
     * Enables or disables a user account while preventing self-deactivation and protecting
     * the last active {@link Role#ROLE_SYS_ADMIN}.
     */
    @Transactional
    public User toggleUserActive(Long targetUserId, Long currentAdminUserId) {
        if (targetUserId == null) {
            throw new IllegalArgumentException("User ID must be provided.");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + targetUserId));

        boolean currentlyActive = targetUser.isActive();
        if (currentlyActive) {
            if (currentAdminUserId != null && currentAdminUserId.equals(targetUserId)) {
                throw new IllegalStateException("Administrators cannot deactivate their own account.");
            }
            if (targetUser.getRole() == Role.ROLE_SYS_ADMIN
                    && userRepository.countByRoleAndActiveTrue(Role.ROLE_SYS_ADMIN) <= 1) {
                throw new IllegalStateException("Cannot deactivate the last active System Administrator.");
            }
        }

        targetUser.setActive(!currentlyActive);
        User saved = userRepository.save(targetUser);

        String action = saved.isActive() ? "ACTIVATE_USER" : "DEACTIVATE_USER";
        String verb = saved.isActive() ? "Activated" : "Deactivated";
        auditService.logAction(
                action,
                AuditService.ENTITY_USER,
                saved.getUserId(),
                verb + " user account " + saved.getEmail()
                        + " [active: " + currentlyActive + " -> " + saved.isActive() + "]"
        );

        return saved;
    }

    private UserSummaryDto toSummaryDto(User user) {
        UserSummaryDto dto = new UserSummaryDto();
        dto.setUserId(user.getUserId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setFormattedCreatedAt(
                user.getCreatedAt() != null ? user.getCreatedAt().format(DISPLAY_DATE_FORMAT) : "-"
        );
        return dto;
    }
}
