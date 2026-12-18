
package com.smartatm.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.smartatm.enums.OperationalStatus;

public record AtmResponseDto(
        Long atmId,
        String atmCode,
        String branchName,
        String addressLine,
        String area,
        String city,
        String state,
        String pinCode,
        String contactDetails,
        OperationalStatus operationalStatus,
        boolean active,
        LocalDateTime createdAt,
        List<String> supportedServices
) {
}
