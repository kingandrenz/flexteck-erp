package com.flexteck.erp.tenancy.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.flexteck.erp.tenancy.application.TenantService;
import com.flexteck.erp.tenancy.domain.Tenant;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {
    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    public ResponseEntity<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        Tenant tenant = tenantService.create(request.toCommand());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(tenant.getId())
                .toUri();

        return ResponseEntity.created(location).body(TenantResponse.from(tenant));
    }

    @GetMapping("/{id}")
    public TenantResponse findById(@PathVariable UUID id) {
        return TenantResponse.from(tenantService.findById(id));
    }

    @GetMapping("/by-code/{code}")
    public TenantResponse findByCode(@PathVariable String code) {
        return TenantResponse.from(tenantService.findTenantByCode(code));
    }

}
