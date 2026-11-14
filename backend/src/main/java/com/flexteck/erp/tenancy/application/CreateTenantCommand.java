package com.flexteck.erp.tenancy.application;

import com.flexteck.erp.tenancy.domain.Industry;

public record CreateTenantCommand(
        String name, String code, String legalName, Industry industry, String baseCurrency, String timezone) {

}
