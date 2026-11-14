package com.flexteck.erp.tenancy.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.flexteck.erp.tenancy.application.CreateTenantCommand;
import com.flexteck.erp.tenancy.application.TenantService;
import com.flexteck.erp.tenancy.domain.Industry;
import com.flexteck.erp.tenancy.domain.Tenant;
import com.flexteck.erp.tenancy.domain.TenantStatus;
import com.flexteck.erp.tenancy.domain.TenantNotFoundException;
import com.flexteck.erp.tenancy.domain.TenantCodeAlreadyExistsException;

@WebMvcTest(TenantController.class)
public class TenantControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private TenantService tenantService;

    @Test
    void shouldCreateTenant() throws Exception {
        UUID tenantId = UUID.fromString("0ef8ca93-6d38-42ed-96d4-d1f210cd94ca");

        Tenant tenant = mockTenant(tenantId);

        when(tenantService.create(any(CreateTenantCommand.class))).thenReturn(tenant);

        mockMvc.perform(
                post("/api/v1/tenants")
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Flex Lounge",
                                    "code": "FLEX_LOUNGE",
                                    "legalName": "Flex Lounge Limited",
                                    "industry": "HOSPITALITY",
                                    "baseCurrency": "NGN",
                                    "timezone": "Africa/Lagos"
                                    }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "http://localhost/api/v1/tenants/" + tenantId))

                .andExpect(jsonPath("$.id").value(tenantId.toString()))
                .andExpect(jsonPath("$.name").value("Flex Lounge"))
                .andExpect(jsonPath("$.code").value("FLEX_LOUNGE"))
                .andExpect(jsonPath("$.legalName").value("Flex Lounge Limited"))
                .andExpect(jsonPath("$.industry").value("HOSPITALITY"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.baseCurrency").value("NGN"))
                .andExpect(jsonPath("$.timezone").value("Africa/Lagos"));
    }

    @Test
    void shouldFindTenantById() throws Exception {
        UUID tenantId = UUID.fromString("0ef8ca93-6d38-42ed-96d4-d1f210cd94ca");

        Tenant tenant = mockTenant(tenantId);
        when(tenantService.findById(tenantId)).thenReturn(tenant);

        mockMvc.perform(
                get("/api/v1/tenants/{id}", tenantId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tenantId.toString()))
                .andExpect(jsonPath("$.name").value("Flex Lounge"))
                .andExpect(jsonPath("$.code").value("FLEX_LOUNGE"));
    }

    @Test
    void shouldFindTenantByCode() throws Exception {
        UUID tenantId = UUID.fromString("0ef8ca93-6d38-42ed-96d4-d1f210cd94ca");

        Tenant tenant = mockTenant(tenantId);
        when(tenantService.findTenantByCode("FLEX_LOUNGE")).thenReturn(tenant);

        mockMvc.perform(
                get("/api/v1/tenants/by-code/FLEX_LOUNGE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("FLEX_LOUNGE"))
                .andExpect(jsonPath("$.name").value("Flex Lounge"));
    }

    @Test
    void shouldReturn404WhenTenantDoesNotExist() throws Exception {
        UUID tenantId = UUID.fromString("639379bc-a3f1-4760-b10f-d13b38047d5d");

        when(tenantService.findById(tenantId))
                .thenThrow(new TenantNotFoundException(tenantId));

        mockMvc.perform(
                get("/api/v1/tenants/{id}", tenantId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Tenant not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("tenant not found"));
    }

    @Test
    void shouldReturn409DuplicateTenantCode() throws Exception {
        when(tenantService.create(any(CreateTenantCommand.class)))
                .thenThrow(new TenantCodeAlreadyExistsException("FLEX_LOUNGE"));

        mockMvc.perform(
                post("/api/v1/tenants")
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Another Flex Lounge",
                                    "code": "FLEX_LOUNGE",
                                    "legalName": "Another Flex Lounge Limited",
                                    "industry": "HOSPITALITY",
                                    "baseCurrency": "NGN",
                                    "timezone": "Africa/Lagos"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Tenant code conflict"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("tenant.code_conflict"));
    }

    private Tenant mockTenant(UUID tenantId) {
        Tenant tenant = mock(Tenant.class);

        when(tenant.getId()).thenReturn(tenantId);
        when(tenant.getName()).thenReturn("Flex Lounge");
        when(tenant.getCode()).thenReturn("FLEX_LOUNGE");
        when(tenant.getLegalName()).thenReturn("Flex Lounge Limited");
        when(tenant.getIndustry()).thenReturn(Industry.HOSPITALITY);
        when(tenant.getStatus()).thenReturn(TenantStatus.ACTIVE);
        when(tenant.getBaseCurrency()).thenReturn("NGN");
        when(tenant.getTimezone()).thenReturn("Africa/Lagos");
        when(tenant.getCreatedAt()).thenReturn(Instant.parse("2026-10-31T05:00:00Z"));
        when(tenant.getUpdatedAt()).thenReturn(Instant.parse("2026-10-31T05:00:00Z"));
        when(tenant.getVersion()).thenReturn(0L);

        return tenant;

    }
}
