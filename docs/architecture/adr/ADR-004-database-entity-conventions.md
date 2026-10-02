# ADR-004: Database and Entity Conventions

## Status

Accepted

## Context

FlexTeck ERP is a multi-tenant ERP system that will initially serve hospitality businesses and later support additional industries.

The database model must support tenant isolation, branch isolation, financial integrity, concurrency control, auditing, and future module extraction.

## Decision

FERP will use the following database conventions:

- Domain entity identifiers use UUIDs.
- PostgreSQL database names use snake_case.
- Java properties use camelCase.
- Entity creation and modification timestamps use `created_at` and `updated_at`.
- Java application timestamps representing moments in time use `Instant`.
- PostgreSQL stores these timestamps using `TIMESTAMPTZ`.
- Entities that may be concurrently modified use optimistic locking through a `version` column.
- Monetary values use `BigDecimal` in Java and `NUMERIC` in PostgreSQL.
- Floating-point types are not used for monetary values.
- Currency values use ISO-4217 currency codes.
- Database schemas are modified through Flyway migrations.
- Hibernate validates the schema but does not automatically create or update production tables.
- Soft deletion is not implemented globally. Lifecycle and deletion behavior are defined by individual business domains.
- Completed accounting, inventory, payment, and other financial transactions are not destructively deleted. Corrections use voiding, reversals, or compensating transactions.
- `tenant_id` is required for tenant-owned entities.
- `branch_id` is required only for entities that are genuinely branch-scoped.
- Global entities do not receive artificial tenant or branch identifiers.

## Base Entity

The shared persistence base contains:

- `id`
- `created_at`
- `updated_at`
- `version`

Tenant and branch ownership are deliberately excluded from the generic base entity.

## Consequences

This approach provides consistent identifiers, timestamps, concurrency control, and database naming while preserving clear distinctions between global, tenant-scoped, and branch-scoped data.

It also prevents the persistence model from incorrectly assuming that every ERP concept belongs to a particular tenant or branch.