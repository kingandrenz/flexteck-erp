package com.flexteck.erp.tenancy.api;

import com.flexteck.erp.tenancy.application.CreateTenantCommand;
import com.flexteck.erp.tenancy.domain.Industry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTenantRequest(
        @NotBlank(message = "Tenant name is required") @Size(max = 150, message = "Tenant name must not exceed 150 characters") String name,
        @NotBlank(message = "Tenant code is required") @Size(max = 50, message = "Tenant code must not exceed 50 characters") @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Tenant code can only contain letters, numbers, underscores, and hyphens") String code,
        @NotBlank(message = "Tenant legal name is required") @Size(max = 200, message = "Tenant legal name must not exceed 200 characters") String legalName,
        @NotNull Industry industry,

        @NotBlank(message = "Tenant base currency is required") @Size(max = 3, message = "Tenant base currency must not exceed 3 characters") @Pattern(regexp = "^[A-Za-z]{3}$", message = "Tenant base currency must be a valid ISO 4217 currency code") String baseCurrency,
        @NotBlank(message = "Tenant timezone is required") @Size(max = 100, message = "Tenant timezone must not exceed 100 characters") String timezone) {
    public CreateTenantCommand toCommand() {
        return new CreateTenantCommand(name, code, legalName, industry, baseCurrency, timezone);
    }

}
