package com.flexteck.erp.branch.api;

import com.flexteck.erp.branch.application.BranchService;
import com.flexteck.erp.branch.domain.Branch;
import com.flexteck.erp.branch.domain.BranchCodeAlreadyExistsException;
import com.flexteck.erp.branch.domain.BranchNotFoundException;
import com.flexteck.erp.branch.domain.BranchStatus;
import com.flexteck.erp.branch.domain.BranchTenantNotFoundException;
import com.flexteck.erp.branch.domain.BranchType;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BranchController.class)
class BranchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BranchService branchService;

    @Test
    void shouldCreateBranch() throws Exception {

        UUID tenantId = UUID.fromString(
                "fd04900a-42fc-4cbb-8199-c23f30722450");

        UUID branchId = UUID.fromString(
                "bddb5767-bac5-4f5c-b8cf-a357e1715074");

        Branch branch = mockBranch(
                tenantId,
                branchId,
                "Flex Lounge Lagos",
                "LAGOS_MAIN");

        when(
                branchService.create(
                        eq(tenantId),
                        any()))
                .thenReturn(branch);

        mockMvc.perform(
                post(
                        "/api/v1/tenants/{tenantId}/branches",
                        tenantId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Flex Lounge Lagos",
                                  "code": "LAGOS_MAIN",
                                  "branchType": "HEAD_OFFICE",
                                  "addressLine1": "123 Business Street",
                                  "city": "Lagos",
                                  "stateProvince": "Lagos State",
                                  "countryCode": "NG",
                                  "timezone": "Africa/Lagos"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(
                        header().string(
                                "Location",
                                "http://localhost/api/v1/tenants/"
                                        + tenantId
                                        + "/branches/"
                                        + branchId))
                .andExpect(
                        jsonPath("$.id")
                                .value(branchId.toString()))
                .andExpect(
                        jsonPath("$.tenantId")
                                .value(tenantId.toString()))
                .andExpect(
                        jsonPath("$.name")
                                .value("Flex Lounge Lagos"))
                .andExpect(
                        jsonPath("$.code")
                                .value("LAGOS_MAIN"))
                .andExpect(
                        jsonPath("$.status")
                                .value("ACTIVE"));
    }

    @Test
    void shouldListTenantBranches() throws Exception {

        UUID tenantId = UUID.randomUUID();

        Branch lagos = mockBranch(
                tenantId,
                UUID.randomUUID(),
                "Flex Lounge Lagos",
                "LAGOS");

        Branch abuja = mockBranch(
                tenantId,
                UUID.randomUUID(),
                "Flex Lounge Abuja",
                "ABUJA");

        when(branchService.findAll(tenantId))
                .thenReturn(
                        List.of(
                                abuja,
                                lagos));

        mockMvc.perform(
                get(
                        "/api/v1/tenants/{tenantId}/branches",
                        tenantId))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.length()")
                                .value(2))
                .andExpect(
                        jsonPath("$[0].tenantId")
                                .value(tenantId.toString()));
    }

    @Test
    void shouldFindBranchById() throws Exception {

        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Branch branch = mockBranch(tenantId, branchId, "Flex Lounge Lagos", "LAGOS");
        when(
                branchService.findById(
                        tenantId,
                        branchId))
                .thenReturn(branch);

        mockMvc.perform(
                get(
                        "/api/v1/tenants/{tenantId}/branches/{branchId}",
                        tenantId,
                        branchId))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.id")
                                .value(branchId.toString()))
                .andExpect(
                        jsonPath("$.tenantId")
                                .value(tenantId.toString()));
    }

    @Test
    void shouldReturn404ForUnknownBranch() throws Exception {

        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        when(
                branchService.findById(
                        tenantId,
                        branchId))
                .thenThrow(
                        new BranchNotFoundException(
                                "Branch not found: " + branchId));

        mockMvc.perform(
                get(
                        "/api/v1/tenants/{tenantId}/branches/{branchId}",
                        tenantId,
                        branchId))
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.title")
                                .value("Branch not found"))
                .andExpect(
                        jsonPath("$.code")
                                .value("branch.not_found"));
    }

    @Test
    void shouldReturn404ForUnknownTenant() throws Exception {

        UUID tenantId = UUID.randomUUID();

        when(branchService.findAll(tenantId))
                .thenThrow(
                        new BranchTenantNotFoundException(
                                tenantId));

        mockMvc.perform(
                get(
                        "/api/v1/tenants/{tenantId}/branches",
                        tenantId))
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.title")
                                .value("Tenant not found"))
                .andExpect(
                        jsonPath("$.code")
                                .value("branch.tenant_not_found"));
    }

    @Test
    void shouldReturn409ForDuplicateBranchCode()
            throws Exception {

        UUID tenantId = UUID.randomUUID();

        when(
                branchService.create(
                        eq(tenantId),
                        any()))
                .thenThrow(
                        new BranchCodeAlreadyExistsException(
                                "LAGOS_MAIN"));

        mockMvc.perform(
                post(
                        "/api/v1/tenants/{tenantId}/branches",
                        tenantId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Another Lagos Outlet",
                                  "code": "LAGOS_MAIN",
                                  "branchType": "OUTLET",
                                  "countryCode": "NG"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(
                        jsonPath("$.title")
                                .value("Branch code conflict"))
                .andExpect(
                        jsonPath("$.code")
                                .value("branch.code_conflict"));
    }

    @Test
    void shouldReturn400ForInvalidRequest()
            throws Exception {

        UUID tenantId = UUID.randomUUID();

        mockMvc.perform(
                post(
                        "/api/v1/tenants/{tenantId}/branches",
                        tenantId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "",
                                  "code": "BAD CODE!",
                                  "branchType": null,
                                  "countryCode": "NIGERIA"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.title")
                                .value("Validation failed"))
                .andExpect(
                        jsonPath("$.code")
                                .value("validation.failed"))
                .andExpect(
                        jsonPath("$.errors.name").exists())
                .andExpect(
                        jsonPath("$.errors.code").exists())
                .andExpect(
                        jsonPath("$.errors.branchType").exists())
                .andExpect(
                        jsonPath("$.errors.countryCode").exists());
    }

    private Branch mockBranch(
            UUID tenantId,
            UUID branchId,
            String name,
            String code) {

        Branch branch = mock(Branch.class);

        when(branch.getId())
                .thenReturn(branchId);

        when(branch.getTenantId())
                .thenReturn(tenantId);

        when(branch.getName())
                .thenReturn(name);

        when(branch.getCode())
                .thenReturn(code);

        when(branch.getBranchType())
                .thenReturn(BranchType.OUTLET);

        when(branch.getStatus())
                .thenReturn(BranchStatus.ACTIVE);

        when(branch.getAddressLine1())
                .thenReturn("123 Business Street");

        when(branch.getCity())
                .thenReturn("Lagos");

        when(branch.getStateProvince())
                .thenReturn("Lagos State");

        when(branch.getCountryCode())
                .thenReturn("NG");

        when(branch.getTimezone())
                .thenReturn("Africa/Lagos");

        when(branch.getCreatedAt())
                .thenReturn(
                        Instant.parse(
                                "2026-12-09T06:00:00Z"));

        when(branch.getUpdatedAt())
                .thenReturn(
                        Instant.parse(
                                "2026-12-09T06:00:00Z"));

        when(branch.getVersion())
                .thenReturn(0L);

        return branch;
    }
}
