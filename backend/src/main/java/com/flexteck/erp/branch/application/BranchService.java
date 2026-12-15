package com.flexteck.erp.branch.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flexteck.erp.branch.domain.Branch;
import com.flexteck.erp.branch.domain.BranchCodeAlreadyExistsException;
import com.flexteck.erp.branch.domain.BranchNotFoundException;
import com.flexteck.erp.branch.domain.BranchTenantNotFoundException;
import com.flexteck.erp.branch.infrastructure.BranchRepository;
import com.flexteck.erp.tenancy.contract.TenantExistence;

@Service
public class BranchService {
    private final BranchRepository branchRepository;
    private final TenantExistence tenantExistence;

    public BranchService(BranchRepository branchRepository, TenantExistence tenantExistence) {
        this.branchRepository = branchRepository;
        this.tenantExistence = tenantExistence;
    }

    public Branch create(UUID tenantId, CreateBranchCommand command) {
        ensureTenantExists(tenantId);

        Branch branch = Branch.create(tenantId, command.name(), command.code(), command.branchType(),
                command.addressLine1(), command.addressLine2(), command.city(), command.stateProvince(),
                command.postalCode(), command.countryCode(), command.timezone());

        if (branchRepository.existsByTenantIdAndCodeIgnoreCase(tenantId, branch.getCode())) {
            throw new BranchCodeAlreadyExistsException(branch.getCode());
        }

        return branchRepository.saveAndFlush(branch);
    }

    @Transactional(readOnly = true)
    public List<Branch> findAll(UUID tenantId) {
        ensureTenantExists(tenantId);

        return branchRepository.findAllByTenantIdOrderByNameAsc(tenantId);
    }

    @Transactional(readOnly = true)
    public Branch findById(UUID tenantId, UUID branchId) {
        ensureTenantExists(tenantId);

        return branchRepository.findByTenantIdAndId(tenantId, branchId)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found: " + branchId));
    }

    @Transactional(readOnly = true)
    public Branch findByCode(UUID tenantId, String code) {
        ensureTenantExists(tenantId);

        return branchRepository.findByTenantIdAndCodeIgnoreCase(tenantId, code)
                .orElseThrow(() -> new BranchNotFoundException("Branch not dound with code: " + code));
    }

    private void ensureTenantExists(UUID tenantId) {
        if (!tenantExistence.exists(tenantId)) {
            throw new BranchTenantNotFoundException(tenantId);
        }
    }
}
