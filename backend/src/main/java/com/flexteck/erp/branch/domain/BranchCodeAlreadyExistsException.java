package com.flexteck.erp.branch.domain;

public class BranchCodeAlreadyExistsException extends RuntimeException {

    public BranchCodeAlreadyExistsException(String code) {
        super("Branch code already exists within this tenant: " + code);
    }
}
