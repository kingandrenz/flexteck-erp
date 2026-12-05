package com.flexteck.erp.branch.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flexteck.erp.branch.domain.Branch;

public interface BranchRepository extends JpaRepository<Branch, UUID> {
    List<Branch> findAllByTenantIdOrderByNameAsc(UUID tenantId);

    Optional<Branch> findByTenantIdAndId(UUID tenantId, UUID branchId);

    Optional<Branch> findByTenantIdAndCodeIgnoreCase(UUID tenantId, String code);

    boolean existsByTenantIdAndCodeIgnoreCase(UUID tenantId, String code);
}
