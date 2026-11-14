package com.flexteck.erp.tenancy.api;

import com.flexteck.erp.tenancy.domain.Industry;
import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.tenancy.domain.TenantStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantResponse(
        UUID id,
        String name,
        String code,
        String legalName,
        Industry industry,
        TenantStatus status,
        String baseCurrency,
        String timezone,
        Instant createdAt,
        Instant updatedAt,
        Long version) {
    public static TenantResponse from(Tenant tenant) {
        return new TenantResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getCode(),
                tenant.getLegalName(),
                tenant.getIndustry(),
                tenant.getStatus(),
                tenant.getBaseCurrency(),
                tenant.getTimezone(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt(),
                tenant.getVersion());
    }
}
