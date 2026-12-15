package com.flexteck.erp.tenancy.contract;

import java.util.UUID;

public interface TenantExistence {
    boolean exists(UUID tenantId);
}
