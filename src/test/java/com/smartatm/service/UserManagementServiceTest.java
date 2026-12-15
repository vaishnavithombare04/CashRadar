package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.smartatm.dto.UserSummaryDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link UserManagementService} covering user listing, role assignment,
 * invalid role rejection, self-demotion protection, last active sysadmin protection, and audit logging.
 */
@ExtendWith(MockitoExtension.class)
class UserManagementServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    private UserManagementService userManagementService;

    @BeforeEach
    void setUp() {
        userManagementService = new UserManagementService(userRepository, auditService);
    }

    @Test
    void getAllUsers_mapsEntityFieldsToSummaryDtos() {
        User u = buildUser(3L, "Asha Rao", "asha@cashradar.in", Role.ROLE_CUSTOMER, true);
        u.setCreatedAt(LocalDateTime.of(2026, 12, 15, 9, 30));
        when(userRepository.findAllByOrderByCreatedAtDescUserIdDesc()).thenReturn(List.of(u));

        List<UserSummaryDto> users = userManagementService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals(3L, users.get(0).getUserId());
        assertEquals("Asha Rao", users.get(0).getFullName());
        assertEquals(Role.ROLE_CUSTOMER, users.get(0).getRole());
    }

    @Test
    void updateUserRole_validPromotion_updatesRoleAndLogsOldAndNewRole() {
        User target = buildUser(10L, "Ravi Verma", "ravi@cashradar.in", Role.ROLE_CUSTOMER, true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = userManagementService.updateUserRole(10L, Role.ROLE_OPS_ADMIN, 1L);

        assertEquals(Role.ROLE_OPS_ADMIN, updated.getRole());
        verify(userRepository).save(target);
        verify(auditService).logAction(
                eq(AuditService.ACTION_UPDATE_USER_ROLE),
                eq(AuditService.ENTITY_USER),
                eq(10L),
                contains("ROLE_CUSTOMER to ROLE_OPS_ADMIN")
        );
    }

    @Test
    void updateUserRole_nullRole_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> userManagementService.updateUserRole(10L, null, 1L));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void updateUserRole_selfDemotion_throwsIllegalStateException() {
        User self = buildUser(1L, "Sys Admin", "sys@cashradar.in", Role.ROLE_SYS_ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(self));

        assertThrows(IllegalStateException.class,
                () -> userManagementService.updateUserRole(1L, Role.ROLE_OPS_ADMIN, 1L));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void updateUserRole_demoteLastActiveSysAdmin_throwsIllegalStateException() {
        User otherSysAdmin = buildUser(2L, "Last SysAdmin", "last@cashradar.in", Role.ROLE_SYS_ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(otherSysAdmin));
        when(userRepository.countByRoleAndActiveTrue(Role.ROLE_SYS_ADMIN)).thenReturn(1L);

        assertThrows(IllegalStateException.class,
                () -> userManagementService.updateUserRole(2L, Role.ROLE_CUSTOMER, 99L));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void updateUserRole_demoteSysAdminWhenAnotherActiveSysAdminExists_succeeds() {
        User targetSysAdmin = buildUser(2L, "Second SysAdmin", "second@cashradar.in", Role.ROLE_SYS_ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(targetSysAdmin));
        when(userRepository.countByRoleAndActiveTrue(Role.ROLE_SYS_ADMIN)).thenReturn(2L);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = userManagementService.updateUserRole(2L, Role.ROLE_OPS_ADMIN, 1L);

        assertEquals(Role.ROLE_OPS_ADMIN, updated.getRole());
        verify(auditService).logAction(
                eq(AuditService.ACTION_UPDATE_USER_ROLE),
                eq(AuditService.ENTITY_USER),
                eq(2L),
                contains("ROLE_SYS_ADMIN to ROLE_OPS_ADMIN")
        );
    }

    @Test
    void toggleUserActive_deactivateLastActiveSysAdmin_throwsIllegalStateException() {
        User lastSysAdmin = buildUser(2L, "Last SysAdmin", "last@cashradar.in", Role.ROLE_SYS_ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(lastSysAdmin));
        when(userRepository.countByRoleAndActiveTrue(Role.ROLE_SYS_ADMIN)).thenReturn(1L);

        assertThrows(IllegalStateException.class,
                () -> userManagementService.toggleUserActive(2L, 99L));
        verify(userRepository, never()).save(any());
    }

    @Test
    void toggleUserActive_deactivateRegularUser_updatesStatusAndLogsAudit() {
        User customer = buildUser(5L, "Customer", "cust@cashradar.in", Role.ROLE_CUSTOMER, true);
        when(userRepository.findById(5L)).thenReturn(Optional.of(customer));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = userManagementService.toggleUserActive(5L, 1L);

        assertFalse(updated.isActive());
        verify(auditService).logAction(
                eq("DEACTIVATE_USER"),
                eq(AuditService.ENTITY_USER),
                eq(5L),
                contains("active: true -> false")
        );
    }

    private User buildUser(Long id, String fullName, String email, Role role, boolean active) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash("hashed");
        user.setRole(role);
        user.setActive(active);
        return user;
    }
}
