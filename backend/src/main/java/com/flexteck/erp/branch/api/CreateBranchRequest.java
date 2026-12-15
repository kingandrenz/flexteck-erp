package com.flexteck.erp.branch.api;

import com.flexteck.erp.branch.application.CreateBranchCommand;
import com.flexteck.erp.branch.domain.BranchType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateBranchRequest(
        @NotBlank @Size(max = 150) String name,

        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Invalid branch code") String code,

        @NotNull BranchType branchType,

        @Size(max = 200) String addressLine1,

        @Size(max = 200) String addressLine2,

        @Size(max = 100) String city,

        @Size(max = 100) String stateProvince,

        @Size(max = 20) String postalCode,

        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "country code must contain two letters") String countryCode,

        @Size(max = 100) String timezone

) {

    public CreateBranchCommand toCommand() {
        return new CreateBranchCommand(
                name,
                code,
                branchType,
                addressLine1,
                addressLine2,
                city,
                stateProvince,
                postalCode,
                countryCode,
                timezone);
    }
}
