package com.flexteck.erp.tenancy.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import com.flexteck.erp.tenancy.domain.Industry;
import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.testsupport.PostgresTestConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
@Transactional
class TenantRepositoryIntegrationTest {

    @Autowired
    private TenantRepository tenantRepository;

    @Test
    void shouldPersistAndRetrieveTenant() {
        Tenant tenant = createTenant("FLEX LOUNGE", "FLEX_LOUNGE");

        Tenant saved = tenantRepository.saveAndFlush(tenant);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getVersion()).isNotNull();

        Tenant retrieved = tenantRepository.findById(saved.getId()).orElseThrow();

        assertThat(retrieved.getName()).isEqualTo("FLEX LOUNGE");

        assertThat(retrieved.getCode()).isEqualTo("FLEX_LOUNGE");

        assertThat(retrieved.getIndustry()).isEqualTo(Industry.HOSPITALITY);

        assertThat(retrieved.getBaseCurrency()).isEqualTo("NGN");

        assertThat(retrieved.getTimezone()).isEqualTo("Africa/Lagos");

    }

    @Test
    void shouldFindByTenantCodeIgnoreCase() {
        Tenant tenant = createTenant("Flex Lounge", "FLEX_LOUNGE");

        tenantRepository.saveAndFlush(tenant);

        Tenant retrieved = tenantRepository.findByCodeIgnoreCase("flex_lounge").orElseThrow();

        assertThat(retrieved.getName()).isEqualTo("Flex Lounge");

    }

    @Test
    void shouldEnforceUniqueTenantCode() {

        Tenant firstTenant = createTenant("Flex Lounge", "FLEX_LOUNGE");

        Tenant tenantDuplicate = createTenant("Another Lounge", "FLEX_LOUNGE");

        tenantRepository.saveAndFlush(firstTenant);

        assertThatThrownBy(() -> tenantRepository.saveAndFlush(tenantDuplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Tenant createTenant(String name, String code) {
        return Tenant.create(name, code, name + "Limited", Industry.HOSPITALITY, "NGN", "Africa/Lagos");
    }
}