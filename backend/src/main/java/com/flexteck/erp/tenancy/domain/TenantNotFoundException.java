package com.flexteck.erp.tenancy.domain;

import java.util.UUID;

public class TenantNotFoundException extends RuntimeException {
    public TenantNotFoundException(UUID id) {
        super("Tenant not found with id: " + id);
    }

    public TenantNotFoundException(String code) {
        super("Tenant not found with code: " + code);
    }
}
