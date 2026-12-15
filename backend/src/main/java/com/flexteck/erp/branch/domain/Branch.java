package com.flexteck.erp.branch.domain;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import com.flexteck.erp.core.common.persistence.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "branches")
public class Branch extends BaseEntity {
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "code", nullable = false, length = 50)
    String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "branch_type", nullable = false, length = 30)
    private BranchType branchType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BranchStatus status;

    @Column(name = "address_line_1", length = 200)
    private String addressLine1;

    @Column(name = "address_line_2", length = 200)
    private String addressLine2;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state_province", length = 100)
    private String stateProvince;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "timezone", length = 100)
    private String timezone;

    protected Branch() {
    }

    private Branch(
            UUID tenantId,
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
        if (tenantId == null) {
            throw new InvalidBranchException("TenantId must not be null");
        }

        this.tenantId = tenantId;
        this.name = requireText(name, "name", 150);
        this.code = normalizeCode(code);

        this.branchType = Objects.requireNonNull(
                branchType,
                "branchType must not be null");

        this.status = BranchStatus.ACTIVE;

        this.addressLine1 = optionalText(addressLine1, "addressLine1", 200);
        this.addressLine2 = optionalText(addressLine2, "addressLine2", 200);
        this.city = optionalText(city, "city", 100);

        this.stateProvince = optionalText(stateProvince, "stateProvince", 100);

        this.postalCode = optionalText(postalCode, "postalCode", 20);
        this.countryCode = normalizeCountryCode(countryCode);

        this.timezone = normalizeTimezone(timezone);

    }

    public static Branch create(
            UUID tenantId,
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
        return new Branch(
                tenantId,
                name,
                code,
                branchType,
                addressLine1,
                addressLine2,
                city,
                stateProvince,
                postalCode,
                countryCode,
                timezone

        );
    }

    private static String requireText(
            String value, String field, int maxLength) {

        if (value == null || value.isBlank()) {
            throw new InvalidBranchException(field + " must not be blank");
        }
        if (value.length() > maxLength) {
            throw new InvalidBranchException(field + " must not exceed " + maxLength + " characters");
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {
            throw new InvalidBranchException(field + " must not exceed " + maxLength + " characters");
        }

        return normalized;
    }

    private static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {
            throw new InvalidBranchException(field + "must not exceed " + maxLength + " characters");

        }

        return normalized;
    }

    private static String normalizeCode(String code) {
        String normalized = requireText(code, "code", 150).toUpperCase(Locale.ROOT);

        if (!normalized.matches("[A-z0-9_-]+")) {
            throw new InvalidBranchException(
                    "code may contain only letters, numbers, underscores and hyphens");
        }

        return normalized;
    }

    private static String normalizeCountryCode(String countryCode) {

        String normalized = requireText(countryCode, countryCode, 2).toUpperCase(Locale.ROOT);

        if (!normalized.matches("[A-Z]{2}") || !Arrays.asList(Locale.getISOCountries()).contains(normalized)) {
            throw new InvalidBranchException(
                    "Invalid ISO 3166-1 alpha-2 country code");
        }

        return normalized;
    }

    private static String normalizeTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return null;
        }

        String normalized = timezone.trim();

        if (normalized.length() > 100) {
            throw new InvalidBranchException(
                    "timezone must not exceed 100 characters");
        }

        try {
            ZoneId.of(normalized);
        } catch (DateTimeException exception) {
            throw new InvalidBranchException(
                    "Invalid timezone: " + normalized,
                    exception);
        }

        return normalized;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getCode() {
        return code;
    }

    public BranchType getBranchType() {
        return branchType;
    }

    public BranchStatus getStatus() {
        return status;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public String getCity() {
        return city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getTimezone() {
        return timezone;
    }

    public String getName() {
        return name;
    }

}
