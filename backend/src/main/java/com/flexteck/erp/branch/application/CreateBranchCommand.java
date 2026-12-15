package com.flexteck.erp.branch.application;

import com.flexteck.erp.branch.domain.BranchType;

public record CreateBranchCommand(
        String name,
        String code,
        BranchType branchType,
        String addressLine1,
        String addressLine2,
        String city,
        String stateProvince,
        String postalCode,
        String countryCode,
        String timezone) {

}
