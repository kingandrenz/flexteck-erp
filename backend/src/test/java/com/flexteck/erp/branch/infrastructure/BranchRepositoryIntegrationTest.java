package com.flexteck.erp.branch.infrastructure;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.flexteck.erp.branch.domain.Branch;
import com.flexteck.erp.branch.domain.BranchType;
import com.flexteck.erp.tenancy.domain.Industry;
import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.tenancy.infrastructure.TenantRepository;
import com.flexteck.erp.testsupport.PostgresTestConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.transaction.Transactional;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
@Transactional
public class BranchRepositoryIntegrationTest {

        @Autowired
        private BranchRepository branchRepository;

        @Autowired
        private TenantRepository tenantRepository;

        @Test
        void shouldPersistAndRetrieveBranch() {
                Tenant tenant = createTenant(
                                "FLEX LOUNGE",
                                "FLEX_LOUNGE");

                Branch branch = createBranch(
                                tenant.getId(), "Lagos Main Outlet", "MAIN", "NG", "Africa/Lagos");

                Branch saved = branchRepository.saveAndFlush(branch);

                assertThat(saved.getId()).isNotNull();

                assertThat(saved.getTenantId()).isEqualTo(tenant.getId());

                assertThat(saved.getName()).isEqualTo("Lagos Main Outlet");

                assertThat(saved.getCode()).isEqualTo("MAIN");

                assertThat(saved.getCountryCode()).isEqualTo("NG");

                assertThat(saved.getCreatedAt()).isNotNull();

                assertThat(saved.getVersion()).isNotNull();

                Branch retrieved = branchRepository.findByTenantIdAndCodeIgnoreCase(
                                tenant.getId(), "main").orElseThrow();

                assertThat(
                                retrieved.getName()).isEqualTo("Lagos Main Outlet");

        }

        @Test
        void shouldAllowsameBranchCodeDifferentTenants() {
                Tenant firstTenat = createTenant("Flex Lounge", "FLEX_LOUNGE");

                Tenant secondTenant = createTenant("Flex Restaurant", "FLEX_RESTAURANT");

                Branch firstBranch = createBranch(firstTenat.getId(), "Main Outlet", "MAIN", "NG", null);

                Branch secondBranch = createBranch(secondTenant.getId(), "Main Outlet", "MAIN", "NG", null);

                branchRepository.saveAndFlush(firstBranch);

                branchRepository.saveAndFlush(secondBranch);

                assertThat(
                                branchRepository.findAllByTenantIdOrderByNameAsc(
                                                firstTenat.getId()))
                                .hasSize(1);

                assertThat(branchRepository.findAllByTenantIdOrderByNameAsc(
                                secondTenant.getId())).hasSize(1);

        }

        @Test
        void shouldRejectDuplicateBranchCodeWithinSameTenant() {

                Tenant tenant = createTenant(
                                "Flex Lounge",
                                "FLEX_LOUNGE");

                Branch firstBranch = createBranch(
                                tenant.getId(),
                                "Lagos Main Outlet",
                                "MAIN",
                                "NG",
                                null);

                Branch duplicateBranch = createBranch(
                                tenant.getId(),
                                "Abuja Main Outlet",
                                "MAIN",
                                "NG",
                                null);

                branchRepository.saveAndFlush(firstBranch);

                assertThatThrownBy(
                                () -> branchRepository.saveAndFlush(duplicateBranch))
                                .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void shouldRejectBranchWithNonExistentTenanant() {

                Branch branch = createBranch(
                                UUID.randomUUID(), "Lagos Main Outlet", "MAIN", "NG", null);

                assertThatThrownBy(
                                () -> branchRepository.saveAndFlush(branch))
                                .isInstanceOf(DataIntegrityViolationException.class);
        }

        private Tenant createTenant(String name, String code) {

                Tenant tenant = Tenant.create(name, code, name, Industry.HOSPITALITY, "NGN", "Africa/Lagos");

                return tenantRepository.saveAndFlush(tenant);
        }

        private Branch createBranch(
                        UUID tenantId,
                        String name,
                        String code,
                        String countryCode,
                        String timezone) {
                return Branch.create(tenantId, name, code, BranchType.OUTLET, "123 Business Street", null, "Lagos",
                                "Lagos state", null, countryCode, timezone);
        }
}
