package com.flexteck.erp.branch.api;

import com.flexteck.erp.branch.domain.BranchType;
import com.flexteck.erp.branch.domain.BranchStatus;

import com.flexteck.erp.branch.domain.Branch;

import java.time.Instant;
import java.util.UUID;

public record BranchResponse(
        UUID id,
        UUID tenantId,
        String name,
        String code,
        BranchType branchType,
        BranchStatus status,
        String addressLine1, String addressLine2,
        String city,
        String stateProvince,
        String postalCode,
        String countryCode,
        String timezone,
        Instant createdAt,
        Instant updatedAt,
        Long version) {

    public static BranchResponse from(Branch branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getTenantId(),
                branch.getName(),
                branch.getCode(),
                branch.getBranchType(),
                branch.getStatus(),
                branch.getAddressLine1(),
                branch.getAddressLine2(),
                branch.getCity(),
                branch.getStateProvince(),
                branch.getPostalCode(),
                branch.getCountryCode(),
                branch.getTimezone(),
                branch.getCreatedAt(),
                branch.getUpdatedAt(),
                branch.getVersion());
    }
}
