package com.flexteck.erp.tenancy.application;

import com.flexteck.erp.tenancy.contract.TenancyExistence;

import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.tenancy.domain.TenantCodeAlreadyExistsException;
import com.flexteck.erp.tenancy.domain.TenantNotFoundException;
import com.flexteck.erp.tenancy.infrastructure.TenantRepository;

@Service
public class TenantService implements TenancyExistence {
    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Tenant create(CreateTenantCommand command) {
        String normalizeCode = command.code()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (tenantRepository.existsByCodeIgnoreCase(normalizeCode)) {
            throw new TenantCodeAlreadyExistsException(normalizeCode);
        }

        Tenant tenant = Tenant.create(command.name(), normalizeCode, command.legalName(), command.industry(),
                command.baseCurrency(), command.timezone());

        try {
            return tenantRepository.saveAndFlush(tenant);
        } catch (DataIntegrityViolationException e) {
            throw new TenantCodeAlreadyExistsException(command.code());
        }
    }

    @Transactional(readOnly = true)
    public Tenant findById(UUID id) {
        return tenantRepository
                .findById(id)
                .orElseThrow(() -> new TenantNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Tenant findTenantByCode(String code) {

        return tenantRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new TenantNotFoundException(code));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(UUID tenantId) {
        return tenantRepository.existsById(tenantId);
    }

}
