package com.smartatm.service;

import com.smartatm.entity.Atm;
import com.smartatm.entity.AtmServiceType;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.AtmServiceTypeRepository;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages master ATM service types and their many-to-many mapping to ATMs.
 */
@Service
public class AtmServiceTypeService {

    public static final String ACTION_CREATE_SERVICE = "CREATE_ATM_SERVICE";
    public static final String ACTION_MAP_SERVICES = "MAP_ATM_SERVICES";

    private final AtmServiceTypeRepository serviceTypeRepository;
    private final AtmRepository atmRepository;
    private final AuditService auditService;

    public AtmServiceTypeService(
            AtmServiceTypeRepository serviceTypeRepository,
            AtmRepository atmRepository,
            AuditService auditService) {
        this.serviceTypeRepository = serviceTypeRepository;
        this.atmRepository = atmRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AtmServiceType> getAllServices() {
        return serviceTypeRepository.findAllByOrderByServiceNameAsc();
    }

    @Transactional
    public AtmServiceType createService(String serviceName) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name is required.");
        }
        String trimmed = serviceName.trim();
        if (serviceTypeRepository.existsByServiceNameIgnoreCase(trimmed)) {
            throw new IllegalArgumentException("ATM service '" + trimmed + "' already exists.");
        }

        AtmServiceType serviceType = new AtmServiceType(trimmed);
        AtmServiceType saved = serviceTypeRepository.save(serviceType);
        auditService.logAction(
                ACTION_CREATE_SERVICE,
                "ATM_SERVICE",
                saved.getServiceId(),
                "Created ATM service '" + saved.getServiceName() + "'"
        );
        return saved;
    }

    /**
     * Replaces the supported services mapped to an ATM in atm_service_mapping.
     */
    @Transactional
    public void assignServicesToAtm(Long atmId, List<Long> serviceIds) {
        Atm atm = atmRepository.findById(atmId)
                .orElseThrow(() -> new AtmNotFoundException("ATM not found with id: " + atmId));

        List<Long> cleanIds = serviceIds == null
                ? Collections.emptyList()
                : serviceIds.stream().filter(Objects::nonNull).distinct().toList();

        Set<AtmServiceType> mappedServices = cleanIds.isEmpty()
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(serviceTypeRepository.findAllById(cleanIds));

        atm.setSupportedServices(mappedServices);
        atmRepository.save(atm);

        String serviceNames = mappedServices.stream()
                .map(AtmServiceType::getServiceName)
                .sorted()
                .collect(Collectors.joining(", "));
        auditService.logAction(
                ACTION_MAP_SERVICES,
                AuditService.ENTITY_ATM,
                atm.getAtmId(),
                "Mapped services for ATM " + atm.getAtmCode() + ": [" + serviceNames + "]"
        );
    }

    @Transactional(readOnly = true)
    public List<Long> getAssignedServiceIds(Long atmId) {
        Atm atm = atmRepository.findById(atmId)
                .orElseThrow(() -> new AtmNotFoundException("ATM not found with id: " + atmId));
        if (atm.getSupportedServices() == null) {
            return Collections.emptyList();
        }
        return atm.getSupportedServices().stream()
                .map(AtmServiceType::getServiceId)
                .toList();
    }
}

