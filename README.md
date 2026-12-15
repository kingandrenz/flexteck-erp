# FlexTeck ERP (FERP)

### A Modular, Multi-Tenant Enterprise Resource Planning Platform

FlexTeck ERP is a multi-tenant ERP platform designed to bring business operations into one integrated system.

The platform is initially being developed for the **hospitality industry**, with an architecture that supports future expansion into other industries without requiring a complete redesign of the core platform.

The initial target businesses include:

- Restaurants
- Lounges
- Bars
- Hotels
- Clubs
- Hybrid hospitality businesses

**Project status:** Active Development — Backend Foundation

---

## 1. Technology Stack

### Backend
- Java 21
- Spring Boot 4.1.1
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Modulith 2.1.1

### Database
- PostgreSQL 17
- Flyway Database Migration
- Hibernate Schema Validation

### Testing
- JUnit 5
- Mockito
- Spring MockMvc
- Spring Boot Test
- Testcontainers (PostgreSQL)

### Development & Infrastructure
- Maven
- Docker
- Docker Compose
- Git
- GitHub

---

## 2. Architecture

FlexTeck ERP follows a **Modular Monolith Architecture**.

Rather than starting with multiple independent microservices, the application is organised into clearly separated business modules within one deployable backend application.

This approach provides:

- Clear separation of business responsibilities.
- Easier development and maintenance.
- Simpler deployment and transaction management.
- Strong boundaries between business modules.
- The possibility of extracting individual modules into microservices when necessary.

### Planned Business Modules

The architecture provides for the following business capabilities:

| Module | Responsibility |
|---|---|
| Core | Shared platform functionality |
| Inventory | Stock and inventory management |
| Purchasing | Procurement and supplier operations |
| POS | Point-of-sale operations |
| Accounting | Financial operations |
| Employees | Employee management |
| Hospitality | Hospitality-specific operations |
| Reporting | Business reports and analytics |

These are architectural targets; not all modules have been implemented.

---

## 3. Multi-Tenancy

Multi-tenancy is a foundational architectural consideration in FlexTeck ERP.

The platform is designed to support multiple independent businesses within one application while maintaining appropriate separation of business data.

The database conventions distinguish between:

- Global entities.
- Tenant-owned entities.
- Branch-scoped entities.

Tenant ownership is represented through `tenant_id`, while `branch_id` is reserved for entities that genuinely belong to a particular branch.

The architecture is intended to support business expansion across different industries and geographical locations.

---

## 4. Current Implementation

Development is currently focused on establishing a reliable platform foundation.

### Implemented Foundation

**Tenant Management**
- Tenant creation.
- Tenant retrieval by unique identifier.
- Tenant retrieval by business code.
- Tenant validation.
- Duplicate tenant-code conflict handling.
- Structured API error responses.

**Persistence Foundation**
- PostgreSQL integration.
- Spring Data JPA and Hibernate.
- Flyway database migrations.
- Initial database schema.
- Tenant foundation schema.
- Optimistic locking conventions.

**Application Architecture**
- Modular application structure.
- Separation of API, application, domain and infrastructure responsibilities.
- Spring Modulith integration.

### Initial Tenant API

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/tenants` | Create a tenant |
| GET | `/api/v1/tenants/{id}` | Retrieve tenant by ID |
| GET | `/api/v1/tenants/by-code/{code}` | Retrieve tenant by code |

These endpoints are covered by controller tests.

---

## 5. Database Design Principles

FlexTeck ERP follows established database and entity conventions.

Key design decisions include:

- UUID identifiers for domain entities.
- Snake_case database naming.
- camelCase Java properties.
- `Instant` for application timestamps.
- PostgreSQL `TIMESTAMPTZ` for timestamps.
- `BigDecimal` for monetary calculations.
- PostgreSQL `NUMERIC` for monetary storage.
- ISO-4217 currency codes.
- Optimistic locking through version columns.
- Flyway-managed database migrations.

Hibernate is configured to validate the database schema rather than automatically create or modify production tables.

---

## 6. Project Structure

The backend follows a modular package organisation.

```text
flexteck-erp/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/flexteck/erp/
│   │   │   │       ├── core/
│   │   │   │       ├── common/
│   │   │   │       ├── persistence/
│   │   │   │       └── tenancy/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/
│   │   │
│   │   └── test/
│   │       └── java/com/flexteck/erp/
│   │
│   ├── .mvn/
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── docs/
│   └── architecture/
│       └── adr/
│
└── infrastructure/
    └── docker/
        └── docker-compose.yml
```

---

## 7. Running the Application Locally

### Prerequisites

- Java Development Kit 21.
- Docker.
- Docker Compose.
- Git.

### Step 1: Clone the repository

```bash
git clone https://github.com/kingandrenz/flexteck-erp.git

cd flexteck-erp
```

### Step 2: Start PostgreSQL

```bash
cd infrastructure/docker

docker compose up -d
```

### Step 3: Start the backend

```bash
cd ../../backend

./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### Step 4: Check application health

```text
http://localhost:8080/actuator/health
```

### Step 5: Run tests

From the backend directory:

```bash
./mvnw test
```

Docker should be running for integration tests that use Testcontainers.

---

## 8. Database Migrations

Database schema management is handled through Flyway.

Current migrations include:

- `V1` — Initial database schema.
- `V2` — Tenant foundation.

Flyway applies database changes in a controlled and versioned manner.

---

## 9. Development Roadmap

The project is being developed incrementally.

### Phase 1: Platform Foundation
- Tenant management.
- Database foundation.
- Modular architecture.
- Persistence conventions.
- Application testing.

### Phase 2: Business Structure
- Branch management.
- Tenant and branch ownership.
- Core business configurations.

### Phase 3: Hospitality Operations
- Inventory management.
- Purchasing.
- Point of Sale.
- Hospitality operations.
- Employee management.

### Phase 4: Financial Management
- Accounting.
- Financial transactions.
- Reporting and analytics.

### Phase 5: Expansion
- Additional industry-specific modules.
- International business support.
- Further scalability and deployment improvements.

*Roadmap items are planned capabilities, not claims of completed functionality.*

---

## 10. Architecture Decision Records

Important architectural decisions are documented to provide transparency into the reasoning behind the system design.

The documentation is available under:

`docs/architecture/adr/`

These records cover:

- Modular monolith architecture.
- Multi-tenancy.
- Database strategy.
- Database and entity conventions.

---

## About FlexTeck ERP

FlexTeck ERP is being developed with a long-term goal of providing an adaptable business management platform for businesses across multiple industries.

The initial implementation focuses on hospitality, while the underlying platform is designed to support future expansion.

**Built with Java, Spring Boot and PostgreSQL.**

