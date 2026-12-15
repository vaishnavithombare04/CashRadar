package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.entity.Atm;
import com.smartatm.entity.AtmServiceType;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.AtmServiceTypeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for Module 4 (AtmServiceTypeService): master service creation and ATM mapping.
 */
@ExtendWith(MockitoExtension.class)
class AtmServiceTypeServiceTest {

    @Mock
    private AtmServiceTypeRepository serviceTypeRepository;

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private AuditService auditService;

    private AtmServiceTypeService service;

    @BeforeEach
    void setUp() {
        service = new AtmServiceTypeService(serviceTypeRepository, atmRepository, auditService);
    }

    @Test
    void createService_validName_savesAndLogsAudit() {
        when(serviceTypeRepository.existsByServiceNameIgnoreCase("Cash Deposit")).thenReturn(false);
        when(serviceTypeRepository.save(any(AtmServiceType.class))).thenAnswer(inv -> {
            AtmServiceType saved = inv.getArgument(0);
            saved.setServiceId(10L);
            return saved;
        });

        AtmServiceType created = service.createService("  Cash Deposit ");

        assertEquals("Cash Deposit", created.getServiceName());
        verify(auditService).logAction(
                eq(AtmServiceTypeService.ACTION_CREATE_SERVICE),
                eq("ATM_SERVICE"),
                eq(10L),
                contains("Cash Deposit"));
    }

    @Test
    void createService_duplicateName_throwsIllegalArgumentException() {
        when(serviceTypeRepository.existsByServiceNameIgnoreCase("Cash Withdrawal")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.createService("Cash Withdrawal"));
        verify(serviceTypeRepository, never()).save(any());
    }

    @Test
    void assignServicesToAtm_multipleIds_updatesAtmAndLogsAudit() {
        Atm atm = new Atm();
        atm.setAtmId(1L);
        atm.setAtmCode("ATM-PUN-001");

        AtmServiceType s1 = new AtmServiceType("Cash Withdrawal");
        s1.setServiceId(1L);
        AtmServiceType s2 = new AtmServiceType("Cash Deposit");
        s2.setServiceId(3L);

        when(atmRepository.findById(1L)).thenReturn(Optional.of(atm));
        when(serviceTypeRepository.findAllById(List.of(1L, 3L))).thenReturn(List.of(s1, s2));

        service.assignServicesToAtm(1L, List.of(1L, 3L));

        assertEquals(2, atm.getSupportedServices().size());
        verify(atmRepository).save(atm);
        verify(auditService).logAction(
                eq(AtmServiceTypeService.ACTION_MAP_SERVICES),
                eq(AuditService.ENTITY_ATM),
                eq(1L),
                contains("ATM-PUN-001"));
    }
}

