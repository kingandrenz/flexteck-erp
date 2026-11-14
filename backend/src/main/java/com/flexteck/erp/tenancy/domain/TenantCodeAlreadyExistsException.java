package com.flexteck.erp.tenancy.domain;

public class TenantCodeAlreadyExistsException extends RuntimeException {
    public TenantCodeAlreadyExistsException(String code) {
        super("A tenant already exists with code: " + code);
    }
}