package com.flexteck.erp.tenancy.domain;

public class InvalidTenantException extends RuntimeException {
    public InvalidTenantException(String message) {
        super(message);
    }

    public InvalidTenantException(String message, Throwable cause) {
        super(message, cause);
    }
}
