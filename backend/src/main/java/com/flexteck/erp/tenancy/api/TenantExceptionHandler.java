package com.flexteck.erp.tenancy.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flexteck.erp.tenancy.domain.TenantNotFoundException;
import com.flexteck.erp.tenancy.domain.TenantCodeAlreadyExistsException;
import com.flexteck.erp.tenancy.domain.InvalidTenantException;

@RestControllerAdvice(assignableTypes = TenantController.class)
public class TenantExceptionHandler {
    @ExceptionHandler(TenantNotFoundException.class)
    ProblemDetail handleNotFound(
            TenantNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, exception.getMessage());

        problem.setTitle("Tenant not found");
        problem.setProperty("code", "tenant not found");
        return problem;
    }

    @ExceptionHandler(TenantCodeAlreadyExistsException.class)
    ProblemDetail handleDuplicateCode(
            TenantCodeAlreadyExistsException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());

        problem.setTitle("Tenant code conflict");
        problem.setProperty("code", "tenant.code_conflict");

        return problem;
    }

    @ExceptionHandler(InvalidTenantException.class)
    ProblemDetail handleInvalidTenant(
            InvalidTenantException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());

        problem.setTitle("Invalid tenant");
        problem.setProperty("code", "tenant.invalid");

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(
            MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception
                .getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");

        problem.setTitle("Validation failed");
        problem.setProperty("code", "validation.failed");
        problem.setProperty("errors", errors);

        return problem;
    }

}
