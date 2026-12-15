package com.flexteck.erp.branch.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.flexteck.erp.branch.application.BranchService;
import com.flexteck.erp.branch.domain.Branch;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/branches")
public class BranchController {
    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    public ResponseEntity<BranchResponse> create(@PathVariable UUID tenantId,
            @Valid @RequestBody CreateBranchRequest request) {
        Branch branch = branchService.create(tenantId, request.toCommand());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(branch.getId())
                .toUri();

        return ResponseEntity.created(location).body(BranchResponse.from(branch));
    }

    @GetMapping
    public List<BranchResponse> findAll(@PathVariable UUID tenantId) {
        return branchService.findAll(tenantId)
                .stream()
                .map(BranchResponse::from)
                .toList();
    }

    @GetMapping("/{branchId}")
    public BranchResponse findById(
            @PathVariable UUID tenantId,
            @PathVariable UUID branchId) {

        return BranchResponse.from(
                branchService.findById(tenantId, branchId));
    }

    @GetMapping("/by-code/{code}")
    public BranchResponse findByCode(
            @PathVariable UUID tenantId,
            @PathVariable String code) {

        return BranchResponse.from(
                branchService.findByCode(tenantId, code));
    }

}
