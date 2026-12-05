package com.flexteck.erp.tenancy.contract;

import java.util.UUID;

public interface TenancyExistence {
    boolean exists(UUID tenantId);
}
