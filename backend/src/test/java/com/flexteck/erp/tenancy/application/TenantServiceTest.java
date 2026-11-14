package com.flexteck.erp.tenancy.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.flexteck.erp.tenancy.domain.Industry;
import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.tenancy.domain.TenantCodeAlreadyExistsException;
import com.flexteck.erp.tenancy.domain.TenantNotFoundException;
import com.flexteck.erp.tenancy.infrastructure.TenantRepository;

@ExtendWith(MockitoExtension.class)
public class TenantServiceTest {
    @Mock
    private TenantRepository tenantRepository;

    private TenantService tenantService;

    @BeforeEach
    void setup() {
        tenantService = new TenantService(tenantRepository);
    }

    @Test
    void shouldCreateTenant() {
        CreateTenantCommand command = new CreateTenantCommand(
                "FLEX LOUNGE",
                "flex_lounge",
                "Flex Lounge Limited",
                Industry.HOSPITALITY,
                "ngn",
                "Africa/Lagos");

        when(
                tenantRepository.existsByCodeIgnoreCase("FLEX_LOUNGE")).thenReturn(false);

        when(
                tenantRepository.saveAndFlush(any(Tenant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tenant tenant = tenantService.create(command);

        assertEquals("FLEX LOUNGE", tenant.getName());
        assertEquals("FLEX_LOUNGE", tenant.getCode());
        assertEquals(
                Industry.HOSPITALITY,
                tenant.getIndustry());

        assertEquals("NGN", tenant.getBaseCurrency());
        assertEquals("Africa/Lagos", tenant.getTimezone());

        verify(tenantRepository).existsByCodeIgnoreCase("FLEX_LOUNGE");

        verify(tenantRepository).saveAndFlush(any(Tenant.class));
    }

    @Test
    void shouldRejectDuplicateCode() {

        CreateTenantCommand command = new CreateTenantCommand(
                "FLEX LOUNGE",
                "FLEX_LOUNGE",
                null,
                Industry.HOSPITALITY,
                "ngn",
                "Africa/Lagos");

        when(
                tenantRepository.existsByCodeIgnoreCase("FLEX_LOUNGE")).thenReturn(true);

        assertThrows(
                TenantCodeAlreadyExistsException.class,
                () -> tenantService.create(command));
    }

    @Test
    void shouldFindTenantById() {
        UUID id = UUID.randomUUID();

        Tenant tenant = Tenant.create("FLEX LOUNGE", "FLEX_LOUNGE", null, Industry.HOSPITALITY, "NGN", "Africa/Lagos");

        when(tenantRepository.findById(id)).thenReturn(Optional.of(tenant));

        Tenant result = tenantService.findById(id);

        assertSame(tenant, result);
    }

    @Test
    void shouldThrowWhenTenantIdDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(tenantRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                TenantNotFoundException.class,
                () -> tenantService.findById(id));

    }

    @Test
    void shouldFindTenatByCode() {

        Tenant tenant = Tenant.create("Flex Lounge", "FLEX_LOUNGE", null, Industry.HOSPITALITY, "NGN", "Africa/Lagos");

        when(tenantRepository.findByCodeIgnoreCase("Flex_Lounge")).thenReturn(Optional.of(tenant));

        Tenant result = tenantService.findTenantByCode("Flex_Lounge");

        assertSame(tenant, result);
    }
}
