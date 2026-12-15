package com.flexteck.erp.branch.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flexteck.erp.branch.domain.BranchCodeAlreadyExistsException;
import com.flexteck.erp.branch.domain.BranchNotFoundException;
import com.flexteck.erp.branch.domain.BranchTenantNotFoundException;
import com.flexteck.erp.branch.domain.InvalidBranchException;

@RestControllerAdvice(assignableTypes = BranchController.class)
public class BranchExceptionHandler {
    @ExceptionHandler(BranchTenantNotFoundException.class)
    ProblemDetail handleTenantNotFound(
            BranchTenantNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());

        problem.setTitle("Tenant not found");
        problem.setProperty("code", "branch.tenant_not_found");

        return problem;
    }

    @ExceptionHandler(BranchNotFoundException.class)
    ProblemDetail handleBranchNotFound(
            BranchNotFoundException exception) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());

        problem.setTitle("Branch not found");
        problem.setProperty("code", "branch.not_found");

        return problem;
    }

    @ExceptionHandler(BranchCodeAlreadyExistsException.class)
    public ProblemDetail handleDuplicateCode(
            BranchCodeAlreadyExistsException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problem.setTitle("Branch code conflict");
        problem.setProperty("code", "branch.code_conflict");

        return problem;
    }

    @ExceptionHandler(InvalidBranchException.class)
    public ProblemDetail handleInvalidBranch(
            InvalidBranchException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, exception.getMessage());

        problem.setTitle("Invalid branch");
        problem.setProperty("code", "branch.invalid");

        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataConflict(
            DataIntegrityViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The branch conflicts with an existing database constraint");

        problem.setTitle("Branch data conflict");
        problem.setProperty("code", "branch.data_conflict");

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");

        problem.setTitle("Validation failed");
        problem.setProperty("code", "validation.failed");
        problem.setProperty("errors", errors);

        return problem;

    }

}
