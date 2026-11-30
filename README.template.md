# Foundation CMS Service 📄

Content management microservice for the Key Value Platform. Provides centralized page management with hierarchical content structure, multi-language support with en-US fallback, and tenant isolation.

## About

The CMS service owns content management for the platform:

- **Static page management** — create, edit, and publish static pages (legal, marketing, landing pages, etc.) with publishing statuses (`DRAFT`, `PUBLISHED`, `SCHEDULED`) and page templates
- **Full multi-language support** — locale-based content with mandatory English (en-US) fallback, ensuring content is always available
- **Hierarchical content structure** — parent/child page relationships with clean, SEO-friendly slugs
- **SEO-friendly metadata** — per-page SEO fields including title, description, Open Graph tags, and canonical URLs
- **Tenant isolation** — schema-per-tenant architecture ensuring complete data separation between tenants
- **Observability** — instrumented with Micrometer for Prometheus metrics

## Quick Links

- [API Documentation](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

## API

Base path: `/api/v1/cms`

### Pages (Public) — `/api/v1/cms/pages`

No authentication. Tenant is read from the `X-Tenant-ID` request header. Locale comes from the `Accept-Language` header, or is overridden with the `?locale=` query parameter (e.g. `fr-FR`). All lookups apply an English (`en-US`) fallback.

| Method | Path            | Auth                    | Description                                                           |
| ------ | --------------- | ----------------------- | --------------------------------------------------------------------- |
| `GET`  | `/pages`        | None, `X-Tenant-ID` req | List published pages for the resolved locale (en-US fallback)         |
| `GET`  | `/pages/{slug}` | None, `X-Tenant-ID` req | Get a published page by slug for the resolved locale (en-US fallback) |

### Pages (Tenant) — `/api/v1/cms/tenant/pages`

Requires JWT authority `TENANT_OWNER` or `ADMIN`. The tenant is resolved automatically from the JWT `tenant_id` claim (no tenant path variable) — all operations are confined to the caller's schema.

| Method   | Path                      | Auth                       | Description                                            |
| -------- | ------------------------- | -------------------------- | ------------------------------------------------------ |
| `GET`    | `/tenant/pages`           | JWT `TENANT_OWNER`/`ADMIN` | List pages (paginated summary, `?limit=` & `?offset=`) |
| `GET`    | `/tenant/pages/hierarchy` | JWT `TENANT_OWNER`/`ADMIN` | Flat list of pages for the parent-page picker          |
| `GET`    | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Get page by ID (all translations)                      |
| `POST`   | `/tenant/pages`           | JWT `TENANT_OWNER`/`ADMIN` | Create a page                                          |
| `PUT`    | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Update a page                                          |
| `DELETE` | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Delete a page (published pages cannot be deleted)      |

### Pages (Platform Admin) — `/api/v1/cms/admin/{tenantKey}/pages`

Requires JWT authority `PLATFORM_ADMIN`. Operates cross-tenant via the `{tenantKey}` path variable.

| Method   | Path                                 | Auth                 | Description                                            |
| -------- | ------------------------------------ | -------------------- | ------------------------------------------------------ |
| `GET`    | `/admin/{tenantKey}/pages`           | JWT `PLATFORM_ADMIN` | List pages (paginated summary, `?limit=` & `?offset=`) |
| `GET`    | `/admin/{tenantKey}/pages/hierarchy` | JWT `PLATFORM_ADMIN` | Flat list of pages for the parent-page picker          |
| `GET`    | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Get page by ID (all translations)                      |
| `POST`   | `/admin/{tenantKey}/pages`           | JWT `PLATFORM_ADMIN` | Create a page                                          |
| `PUT`    | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Update a page                                          |
| `DELETE` | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Delete a page                                          |

A page has a `slug`, an optional `parentId` (hierarchy), an optional `template`, a `status` (`DRAFT`, `PUBLISHED`, `SCHEDULED`), and one or more locale translations. An `en-US` translation is mandatory. A `PUBLISHED` page cannot be updated or deleted.

## Messaging

The CMS service is a **consumer** of platform lifecycle events — it does not publish page events.

- **Exchange**: `iqkv.events` (topic, shared across services)
- **Queue**: `iqkv.cms.tenant.provisioning`
- **Dead-letter queue**: `iqkv.cms.tenant.provisioning.dlq` (via the `iqkv.dlx` exchange)

| Routing Key      | Trigger                        | Consumer action                                |
| ---------------- | ------------------------------ | ---------------------------------------------- |
| `tenant.created` | New tenant provisioned by IAM  | Run Liquibase tenant migrations for the schema |
| `tenant.updated` | Existing tenant updated by IAM | Replay (idempotent) tenant migrations          |

`TenantProvisioningConsumer` runs the tenant Liquibase changelog against the CMS database. Rejected deliveries are not requeued immediately; after bounded retries (3 attempts) the message is dead-lettered to the DLQ. Messaging is disabled by default (`iqkv.messaging.rabbitmq.enabled=false`) and enabled per profile.

## Tech Stack

- Java 25 / Spring Boot (via `com.iqkv:boot-parent-pom`)
- MyBatis 3.x (no JPA) + PostgreSQL 17
- Liquibase for schema migrations
- RabbitMQ (Spring AMQP) — consumes tenant provisioning events
- Micrometer + Prometheus
- springdoc-openapi (Swagger UI at `/swagger-ui.html`, JSON at `/api-docs`)

## Prerequisites

- JDK 25 (Eclipse Temurin)
- Maven 3.9+
- Node.js >= 22.15.0 & pnpm >= 10.33.2 (git hooks)
- Docker & Docker Compose

## Quick Start

```bash
# Clone the repository
git clone https://github.com/IQKV/foundation-cms-service.git
cd foundation-cms-service

# Install git hooks
pnpm install

# Copy environment variables
cp .env.example .env.local
# Edit .env.local — defaults work for local Docker setup

# Start infrastructure (PostgreSQL, RabbitMQ)
docker compose up -d

# Run the service (locally via IDE or CLI)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
# → API:      http://localhost:8080
# → Actuator: http://localhost:8081/actuator/health
# → Swagger:  http://localhost:8080/swagger-ui.html
```

## Environment Variables

| Variable                        | Default                             | Description                                                            |
| ------------------------------- | ----------------------------------- | ---------------------------------------------------------------------- |
| `DB_HOST`                       | `localhost`                         | PostgreSQL host                                                        |
| `DB_PORT`                       | `5432`                              | PostgreSQL port                                                        |
| `DB_NAME`                       | `cmsservice`                        | Database name                                                          |
| `DB_USERNAME`                   | `svc_cms_dba`                       | Database user                                                          |
| `DB_PASSWORD`                   | `svc_cms_dba`                       | Database password                                                      |
| `RABBITMQ_HOST`                 | `localhost`                         | RabbitMQ host                                                          |
| `RABBITMQ_PORT`                 | `5672`                              | RabbitMQ AMQP port                                                     |
| `RABBITMQ_USERNAME`             | `svc_cms_rmq`                       | RabbitMQ user                                                          |
| `RABBITMQ_PASSWORD`             | `svc_cms_rmq`                       | RabbitMQ password                                                      |
| `JWT_JWKS_URI`                  | _(blank)_                           | IAM JWKS endpoint (K8s); mutually exclusive with `JWT_PUBLIC_KEY_PATH` |
| `JWT_PUBLIC_KEY_PATH`           | `classpath:keys/public.pem`         | Public key for validating IAM-issued JWTs (local dev / tests)          |
| `ROLLOUT_MODE`                  | `MULTI_TENANT`                      | Platform mode: `MULTI_TENANT` or `SINGLE_TENANT`                       |
| `DEFAULT_TENANT_KEY`            | `platform`                          | Default tenant key for `SINGLE_TENANT` mode                            |
| `DEFAULT_TENANT_NAME`           | `Acme Corp.`                        | Display name for the default tenant                                    |
| `BILLING_SERVICE_URI`           | `http://foundation-billing-service` | Billing service base URL for plan catalog refresh                      |
| `BILLING_PLAN_REFRESH_INTERVAL` | `PT10M`                             | Plan catalog cache refresh cadence (ISO-8601)                          |

> Copy `.env.example` to `.env.local` / `.env.uat` / `.env.prd` and fill in values per environment.

## Maven Commands

```bash
# Build and test (skip Checkstyle during development)
./mvnw clean verify -Dcheckstyle.skip=true

# Run tests only
./mvnw test -Dcheckstyle.skip=true

# Explicit Checkstyle check
./mvnw checkstyle:check

# Coverage report → target/site/jacoco/index.html
./mvnw jacoco:report

# Production build
./mvnw clean package -Pproduction
```

## Docker

```bash
# Build image
docker build -t iqkv/foundation-cms-service:latest .

# Run full stack (CMS Service + Infrastructure)
docker compose -f compose.container.yaml up -d
```

Note: The root `compose.yaml` is for development purposes only and is self-contained. It starts all required external services (PostgreSQL with pre-initialized `cmsservice` database, RabbitMQ) but excludes the CMS Service itself, which should be run locally in your IDE for a better development experience.

## Monitoring

Metrics are provided by Spring Boot Actuator + Micrometer (`micrometer-registry-prometheus`) — standard JVM, HTTP server, DataSource and connection-pool instrumentation. No custom business metrics are registered.

| Endpoint                   | Description                 |
| -------------------------- | --------------------------- |
| `GET /actuator/health`     | Liveness + readiness probes |
| `GET /actuator/info`       | Build and app metadata      |
| `GET /actuator/metrics`    | Application metrics         |
| `GET /actuator/prometheus` | Prometheus scrape endpoint  |
| `GET /swagger-ui.html`     | API documentation           |

## Project Structure

```
src/main/java/com/iqkv/foundation/cmsservice/
├── CmsApplication.java     # Spring Boot entry point
├── page/                   # Page management — CRUD, publishing status, multi-language, hierarchical structure
│   ├── dto/                # PageDtos, PageDtoMapper, PageSummaryRow, PageHierarchyRow
│   ├── Page.java           # Page entity
│   ├── PageTranslation.java # Page translation entity (locale + SEO fields)
│   ├── PageStatus.java     # DRAFT | PUBLISHED | SCHEDULED
│   ├── PageService.java    # Page service interface
│   ├── PageServiceImpl.java # Page service implementation (locale fallback chain)
│   ├── PageMapper.java     # MyBatis mapper interface
│   ├── PageRestResource.java       # Public read API (X-Tenant-ID)
│   ├── TenantPageRestResource.java # Tenant-scoped management API (JWT tenant_id)
│   └── AdminPageRestResource.java  # Platform-admin management API (tenantKey path)
├── tenancy/                # TenantExtractionFilter — resolves tenant from X-Tenant-ID / JWT claim
├── shared/                 # Exceptions (PageNotFoundException, InvalidPlatformModeException, ...)
└── infrastructure/         # Spring config, security, MyBatis, RabbitMQ setup
```

## License

This project is licensed under the Apache License. See the [LICENSE](LICENSE) file for details.

## Contributing

Please read our [Contributing Guidelines](.github/CONTRIBUTING.md) and [Code of Conduct](.github/CODE_OF_CONDUCT.md).

---

## 🧩 Boilerplate Architecture

- **Persistence**: MyBatis with XML mappers + PostgreSQL; Liquibase manages schema migrations (tenant-specific tables)
- **Messaging**: RabbitMQ consumer for tenant provisioning events; `iqkv.messaging.rabbitmq.enabled` toggle — disabled in base, enabled per profile
- **Security**: Spring Security + OAuth2 Resource Server; RS256 JWT validated via public key; `@PreAuthorize` on every endpoint
- **Multi-tenancy**: `ROLLOUT_MODE` (`MULTI_TENANT` | `SINGLE_TENANT`); must be identical across all platform services
- **Observability**: Micrometer + Prometheus; structured JSON logging with Logstash encoder; health probes for Kubernetes
- **GitHub Integration**: Issue templates, labels, Dependabot, and CI workflows
- **Quality Tools**: Checkstyle, JaCoCo (60% gate), ArchUnit, commit convention enforcement

> See [AGENTS.md](AGENTS.md) for repository structure, DDD patterns, and agent guidelines.
