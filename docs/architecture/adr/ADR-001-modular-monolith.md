# ADR-001: Modular Monolith Architecture

## Status
Accepted

## Context

FlexTeck ERP is designed as a multi-tenant ERP platform initially targeting hospitality businesses while supporting future industries.

The platform requires:
- Fast MVP development
- Clear module boundaries
- Future extraction into microservices if required

## Decision

FERP will initially use a modular monolith architecture.

Business capabilities will be separated into independent modules:

- Core
- Inventory
- Purchasing
- POS
- Accounting
- Employees
- Hospitality
- Reporting

Modules will communicate through explicit application services and domain events.

## Consequences

Advantages:
- Faster development
- Simpler deployment
- Easier transactions
- Strong architectural boundaries

Future:
Individual modules may be extracted into microservices if scale requires it.