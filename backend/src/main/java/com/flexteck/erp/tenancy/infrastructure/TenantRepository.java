package com.flexteck.erp.tenancy.infrastructure;

import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flexteck.erp.tenancy.domain.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    Boolean existsByCodeIgnoreCase(String code);

    Optional<Tenant> findByCodeIgnoreCase(String code);
}
