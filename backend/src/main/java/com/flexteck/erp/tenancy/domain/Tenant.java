package com.flexteck.erp.tenancy.domain;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Locale;

import com.flexteck.erp.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "tenants")
public class Tenant extends BaseEntity {
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    @Column(name = "legal_name", length = 200)
    private String legalName;

    @Enumerated(EnumType.STRING)
    @Column(name = "industry", nullable = false, length = 50)
    private Industry industry;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private TenantStatus status;

    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;

    @Column(name = "timezone", nullable = false, length = 100)
    private String timezone;

    protected Tenant() {

    }

    public Tenant(
            String name, String code, String legalName, Industry industry, String baseCurrency,
            String timezone) {
        this.name = requireText(name, "name", 150);
        this.code = normalizeCode(code);
        this.legalName = normalizeOptionalText(legalName, "legalName", 200);
        if (industry == null) {
            throw new InvalidTenantException("industry must not be null");
        }
        this.industry = industry;
        this.status = TenantStatus.ACTIVE;
        this.baseCurrency = normalizeCurrency(baseCurrency);
        this.timezone = validateTimezone(timezone);
    }

    public static Tenant create(String name, String code, String legalName, Industry industry, String baseCurrency,
            String timezone) {
        return new Tenant(name, code, legalName, industry, baseCurrency, timezone);
    }

    private static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new InvalidTenantException(fieldName + " must not be blank");
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {
            throw new InvalidTenantException(fieldName + " must not be longer than " + maxLength + " characters");
        }

        return normalized;
    }

    public static String normalizeOptionalText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {
            throw new InvalidTenantException(fieldName + " must not be longer than " + maxLength + " characters");
        }
        return normalized;
    }

    private static String normalizeCode(String code) {
        String normalize = requireText(code, "code", 50)
                .toUpperCase(Locale.ROOT);

        if (!normalize.matches("[A-Z0-9_-]+")) {
            throw new InvalidTenantException("code may contain only letters, numbers, underscores and hyphens");
        }
        return normalize;
    }

    private static String normalizeCurrency(String currencyCode) {
        String normalize = requireText(currencyCode, "baseCurrency", 3)
                .toUpperCase(Locale.ROOT);

        try {
            Currency.getInstance(normalize);
        } catch (IllegalArgumentException e) {
            throw new InvalidTenantException("Invalid currency code: " + normalize, e);
        }
        return normalize;
    }

    private static String validateTimezone(String timezone) {
        String normalized = requireText(timezone, "timezone", 100);

        try {
            ZoneId.of(normalized);
        } catch (DateTimeException e) {
            throw new InvalidTenantException("Invalid timezone: " + normalized, e);
        }
        return normalized;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getLegalName() {
        return legalName;
    }

    public Industry getIndustry() {
        return industry;
    }

    public TenantStatus getStatus() {
        return status;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public String getTimezone() {
        return timezone;
    }
}
