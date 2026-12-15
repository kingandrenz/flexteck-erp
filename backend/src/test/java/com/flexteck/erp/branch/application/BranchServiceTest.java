package com.flexteck.erp.branch.application;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.flexteck.erp.branch.domain.Branch;
import com.flexteck.erp.branch.domain.BranchNotFoundException;
import com.flexteck.erp.branch.domain.BranchTenantNotFoundException;
import com.flexteck.erp.branch.domain.BranchType;
import com.flexteck.erp.branch.infrastructure.BranchRepository;
import com.flexteck.erp.tenancy.contract.TenantExistence;

@ExtendWith(MockitoExtension.class)
public class BranchServiceTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private TenantExistence tenantExistence;

    private BranchService branchService;

    private UUID tenantId;

    @BeforeEach
    void setUp() {
        branchService = new BranchService(branchRepository, tenantExistence);

        tenantId = UUID.randomUUID();
    }

    @Test
    void shouldCreateBranch() {

        when(tenantExistence.exists(tenantId)).thenReturn(true);

        when(branchRepository.existsByTenantIdAndCodeIgnoreCase(tenantId, "LAGOS_MAIN")).thenReturn(false);

        when(branchRepository.saveAndFlush(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Branch branch = branchService.create(tenantId, createCommand(
                "Flex Lounge Lagos",
                "lagos_main"

        ));

        assertThat(branch.getTenantId()).isEqualTo(tenantId);
        assertThat(branch.getName()).isEqualTo("Flex Lounge Lagos");

        assertThat(branch.getCode()).isEqualTo("LAGOS_MAIN");

        assertThat(branch.getCountryCode()).isEqualTo("NG");

        verify(tenantExistence).exists(tenantId);

        verify(branchRepository).saveAndFlush(any(Branch.class));

    }

    @Test
    void shouldRejectBranchWhenTenantDoesNotExist() {

        when(tenantExistence.exists(tenantId)).thenReturn(false);

        assertThatThrownBy(
                () -> branchService.create(
                        tenantId,
                        createCommand(
                                "Flex Lounge Lagos",
                                "LAGOS_MAIN")))
                .isInstanceOf(BranchTenantNotFoundException.class);

        verify(branchRepository, never()).saveAndFlush(any(Branch.class));
    }

    @Test
    void shouldFindBranchUsingTenantAndBranchId() {
        UUID branchId = UUID.randomUUID();

        Branch branch = createBranch(tenantId, "Flex Lounge Lagos", "LAGOS_MAIN");

        when(tenantExistence.exists(tenantId)).thenReturn(true);

        when(branchRepository.findByTenantIdAndId(
                tenantId,
                branchId)).thenReturn(Optional.of(branch));

        Branch result = branchService.findById(tenantId, branchId);

        assertThat(result).isSameAs(branch);

        verify(branchRepository).findByTenantIdAndId(tenantId, branchId);

    }

    @Test
    void shouldNotReturnBranchOutsideTenantScope() {

        UUID branchId = UUID.randomUUID();

        when(tenantExistence.exists(tenantId))
                .thenReturn(true);

        when(
                branchRepository.findByTenantIdAndId(
                        tenantId,
                        branchId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> branchService.findById(
                        tenantId,
                        branchId))
                .isInstanceOf(
                        BranchNotFoundException.class);
    }

    @Test
    void shouldListBranchesForTenantOnly() {

        when(tenantExistence.exists(tenantId))
                .thenReturn(true);

        List<Branch> branches = List.of(
                createBranch(
                        tenantId,
                        "Flex Lounge Abuja",
                        "ABUJA"),
                createBranch(
                        tenantId,
                        "Flex Lounge Lagos",
                        "LAGOS"));

        when(
                branchRepository
                        .findAllByTenantIdOrderByNameAsc(
                                tenantId))
                .thenReturn(branches);

        List<Branch> result = branchService.findAll(tenantId);

        assertThat(result)
                .hasSize(2);

        verify(branchRepository)
                .findAllByTenantIdOrderByNameAsc(
                        tenantId);
    }

    private CreateBranchCommand createCommand(String name, String code) {
        return new CreateBranchCommand(
                name,
                code,
                BranchType.OUTLET,
                "123 Business Street",
                null,
                "Lagos",
                "Lagos State",
                null,
                "NG",
                "Africa/Lagos");
    }

    private Branch createBranch(
            UUID tenantId,
            String name,
            String code) {
        return Branch.create(tenantId, name, code, BranchType.OUTLET, "123 Business Street", null, "Lagos",
                "Lagos State", null, "NG", "Africa/Lagos");
    }

}
