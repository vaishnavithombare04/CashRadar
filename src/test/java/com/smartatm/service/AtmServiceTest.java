package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.smartatm.dto.AtmFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.DuplicateAtmCodeException;
import com.smartatm.repository.AtmRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for AtmService CRUD, duplicate atmCode validation, soft deactivation,
 * and transactional AuditService integration.
 */
@ExtendWith(MockitoExtension.class)
class AtmServiceTest {

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private AuditService auditService;

    private AtmService atmService;

    @BeforeEach
    void setUp() {
        atmService = new AtmService(atmRepository, auditService);
    }

    @Test
    void createAtm_validDto_normalizesCodeSavesAndLogsAudit() {
        AtmFormDto dto = buildValidDto("  atm-mum-001 ");

        when(atmRepository.existsByAtmCode("ATM-MUM-001")).thenReturn(false);
        when(atmRepository.save(any(Atm.class))).thenAnswer(invocation -> {
            Atm arg = invocation.getArgument(0);
            arg.setAtmId(101L);
            return arg;
        });

        Atm saved = atmService.createAtm(dto);

        assertEquals("ATM-MUM-001", saved.getAtmCode());
        assertEquals("Andheri West", saved.getBranchName());
        assertEquals("400058", saved.getPinCode());
        assertEquals(OperationalStatus.ACTIVE, saved.getOperationalStatus());
        assertTrue(saved.isActive());
        verify(atmRepository).save(any(Atm.class));
        verify(auditService).logAction(
                eq(AuditService.ACTION_CREATE_ATM),
                eq(AuditService.ENTITY_ATM),
                eq(101L),
                contains("ATM-MUM-001")
        );
    }

    @Test
    void createAtm_duplicateAtmCode_throwsAndDoesNotLogAudit() {
        AtmFormDto dto = buildValidDto("ATM-MUM-001");

        when(atmRepository.existsByAtmCode("ATM-MUM-001")).thenReturn(true);

        assertThrows(DuplicateAtmCodeException.class, () -> atmService.createAtm(dto));
        verify(atmRepository, never()).save(any(Atm.class));
        verifyNoInteractions(auditService);
    }

    @Test
    void updateAtm_validDtoWithStatusChange_updatesAndLogsUpdateAndStatusChange() {
        Atm existing = buildExistingAtm(10L, "ATM-MUM-001", true);
        AtmFormDto updateDto = buildValidDto("atm-mum-002");
        updateDto.setBranchName("Bandra West");
        updateDto.setOperationalStatus(OperationalStatus.OUT_OF_SERVICE);

        when(atmRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(atmRepository.existsByAtmCodeAndAtmIdNot("ATM-MUM-002", 10L)).thenReturn(false);
        when(atmRepository.save(any(Atm.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Atm updated = atmService.updateAtm(10L, updateDto);

        assertEquals("ATM-MUM-002", updated.getAtmCode());
        assertEquals("Bandra West", updated.getBranchName());
        assertEquals(OperationalStatus.OUT_OF_SERVICE, updated.getOperationalStatus());
        verify(atmRepository).save(existing);
        verify(auditService).logAction(
                eq(AuditService.ACTION_UPDATE_ATM),
                eq(AuditService.ENTITY_ATM),
                eq(10L),
                contains("ATM-MUM-001 -> ATM-MUM-002")
        );
        verify(auditService).logAction(
                eq(AuditService.ACTION_ATM_STATUS_CHANGE),
                eq(AuditService.ENTITY_ATM),
                eq(10L),
                contains("ACTIVE to OUT_OF_SERVICE")
        );
    }

    @Test
    void updateAtm_duplicateCodeOnOtherAtm_throwsAndDoesNotLogAudit() {
        Atm existing = buildExistingAtm(10L, "ATM-MUM-001", true);
        AtmFormDto updateDto = buildValidDto("ATM-MUM-999");

        when(atmRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(atmRepository.existsByAtmCodeAndAtmIdNot("ATM-MUM-999", 10L)).thenReturn(true);

        assertThrows(DuplicateAtmCodeException.class, () -> atmService.updateAtm(10L, updateDto));
        verify(atmRepository, never()).save(any(Atm.class));
        verifyNoInteractions(auditService);
    }

    @Test
    void updateOperationalStatus_recordsOldAndNewStatusInAuditLog() {
        Atm existing = buildExistingAtm(12L, "ATM-PUN-012", true);

        when(atmRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(atmRepository.save(any(Atm.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Atm updated = atmService.updateOperationalStatus(12L, OperationalStatus.TEMPORARILY_CLOSED);

        assertEquals(OperationalStatus.TEMPORARILY_CLOSED, updated.getOperationalStatus());
        verify(auditService).logAction(
                eq(AuditService.ACTION_ATM_STATUS_CHANGE),
                eq(AuditService.ENTITY_ATM),
                eq(12L),
                contains("ACTIVE to TEMPORARILY_CLOSED")
        );
    }

    @Test
    void deactivateAtm_marksInactivePreservesHistoryAndLogsAudit() {
        Atm existing = buildExistingAtm(5L, "ATM-DEL-001", true);

        when(atmRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(atmRepository.save(any(Atm.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Atm deactivated = atmService.deactivateAtm(5L);

        assertFalse(deactivated.isActive());
        verify(atmRepository).save(existing);
        verify(atmRepository, never()).delete(any(Atm.class));
        verify(atmRepository, never()).deleteById(any());
        verify(auditService).logAction(
                eq(AuditService.ACTION_DEACTIVATE_ATM),
                eq(AuditService.ENTITY_ATM),
                eq(5L),
                contains("preserved")
        );
    }

    @Test
    void toggleActive_inactiveAtm_reactivatesRecordAndLogsAudit() {
        Atm existing = buildExistingAtm(5L, "ATM-DEL-001", false);

        when(atmRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(atmRepository.save(any(Atm.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Atm toggled = atmService.toggleActive(5L);

        assertTrue(toggled.isActive());
        verify(atmRepository).save(existing);
        verify(auditService).logAction(
                eq(AuditService.ACTION_ACTIVATE_ATM),
                eq(AuditService.ENTITY_ATM),
                eq(5L),
                contains("Activated ATM ATM-DEL-001")
        );
    }

    @Test
    void getAtmById_missingId_throwsAtmNotFoundException() {
        when(atmRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AtmNotFoundException.class, () -> atmService.getAtmById(999L));
    }

    private AtmFormDto buildValidDto(String atmCode) {
        AtmFormDto dto = new AtmFormDto();
        dto.setAtmCode(atmCode);
        dto.setBranchName("Andheri West");
        dto.setAddressLine("Shop 4, SV Road");
        dto.setArea("Andheri West");
        dto.setCity("Mumbai");
        dto.setState("Maharashtra");
        dto.setPinCode("400058");
        dto.setContactDetails("022-26701234");
        dto.setOperationalStatus(OperationalStatus.ACTIVE);
        dto.setActive(true);
        return dto;
    }

    private Atm buildExistingAtm(Long id, String atmCode, boolean active) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(atmCode);
        atm.setBranchName("Old Branch");
        atm.setAddressLine("Old Street");
        atm.setArea("Old Area");
        atm.setCity("Mumbai");
        atm.setState("Maharashtra");
        atm.setPinCode("400001");
        atm.setOperationalStatus(OperationalStatus.ACTIVE);
        atm.setActive(active);
        return atm;
    }
}
