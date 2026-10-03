package com.flexteck.erp.tenancy.domain;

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
            String name, String code, String legalName, Industry industry, TenantStatus status, String baseCurrency,
            String timezone) {
        this.name = requireText(name, "name");
        this.code = NormalizeCode(code);
        this.legalName = normalizeOptionalText(legalName);
        this.industry = industry;
        this.status = TenantStatus.ACTIVE;
        this.baseCurrency = normalizeCurrency(baseCurrency);
        this.timezone = validateTimezone(timezone);
    }

    private static Tenant create(String name, String code, String legalName, Industry industry, String baseCurrency,
            String timezone) {
        return new Tenant(name, code, legalName, industry, TenantStatus.ACTIVE, baseCurrency, timezone);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value.trim();
    }

    private static String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static String NormalizeCode(String code) {
        String normalize = requireText(code, "code")
                .toUpperCase(Locale.ROOT);

        if (normalize.length() > 50) {
            throw new IllegalArgumentException(code + " must not be longer than 50 characters");
        }

        if (!code.matches("[A-Z0-9_-]+")) {
            throw new IllegalArgumentException("code  may contain only letters, numbers, underscores and hyphens");
        }
        return normalize;
    }

    private static String normalizeCurrency(String currencyCode) {
        String normalize = requireText(currencyCode, "baseCurrency")
                .toUpperCase(Locale.ROOT);

        Currency.getInstance(normalize);

        return normalize;
    }

    private static String validateTimezone(String timezone) {
        String normalized = requireText(timezone, "timezone");

        ZoneId.of(normalized);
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
