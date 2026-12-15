package com.flexteck.erp.branch.domain;

import java.util.UUID;

public class BranchTenantNotFoundException extends RuntimeException {

    public BranchTenantNotFoundException(UUID tenantId) {
        super("Tenant not found: " + tenantId);
    }
}