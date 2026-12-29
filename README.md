> ## What is this template all about?
>
> A production-ready starter kit that comes with the routine checks already in place — CI build, commit-message and pull-request title validation, and automated dependency updates. It lets you start from working functionality rather than wiring the basics from scratch.

---

# iQ Key Value CMS Service

Content management microservice for the iQ Key Value Platform. Provides centralized page
management with hierarchical content structure, multi-language support (with en-US
fallback), and tenant isolation.

![CI](https://img.shields.io/github/actions/workflow/status/IQKV/foundation-cms-service/build-maven-project.yml?label=CI)
![License](https://img.shields.io/github/license/IQKV/foundation-cms-service)

## Quick Links

- [API Documentation](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

---

## What this service does

The CMS service manages static content pages for the platform — legal documents, marketing
pages, landing pages, and anything else a tenant wants to publish under their domain.

Pages have a publishing lifecycle (`DRAFT`, `PUBLISHED`, `SCHEDULED`), an optional parent
for hierarchical structure, SEO metadata fields (title, description, Open Graph tags,
canonical URL), and one or more locale translations. An `en-US` translation is mandatory;
every read falls back to it when the requested locale has no content. A `PUBLISHED` page
cannot be updated or deleted.

Tenant isolation is enforced at the schema level — each tenant's pages live in their own
database schema. When IAM provisions a new tenant, the CMS receives a `tenant.created`
event over RabbitMQ and runs the tenant Liquibase migrations automatically.

---

## API

Base path: `/api/v1/cms`

### Pages (Public) — `/api/v1/cms/pages`

No authentication. Tenant is read from `X-Tenant-ID`. Locale comes from `Accept-Language`
or the `?locale=` query parameter. All lookups apply an en-US fallback.

| Method | Path            | Auth                    | Description                                          |
| ------ | --------------- | ----------------------- | ---------------------------------------------------- |
| `GET`  | `/pages`        | None, `X-Tenant-ID` req | List published pages for the resolved locale         |
| `GET`  | `/pages/{slug}` | None, `X-Tenant-ID` req | Get a published page by slug for the resolved locale |

### Pages (Tenant) — `/api/v1/cms/tenant/pages`

Tenant resolved from JWT `tenant_id` claim — no tenant path variable.

| Method   | Path                      | Auth                       | Description                                       |
| -------- | ------------------------- | -------------------------- | ------------------------------------------------- |
| `GET`    | `/tenant/pages`           | JWT `TENANT_OWNER`/`ADMIN` | List pages (paginated, `?limit=` & `?offset=`)    |
| `GET`    | `/tenant/pages/hierarchy` | JWT `TENANT_OWNER`/`ADMIN` | Flat list for the parent-page picker              |
| `GET`    | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Get page by ID (all translations)                 |
| `POST`   | `/tenant/pages`           | JWT `TENANT_OWNER`/`ADMIN` | Create a page                                     |
| `PUT`    | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Update a page                                     |
| `DELETE` | `/tenant/pages/{id}`      | JWT `TENANT_OWNER`/`ADMIN` | Delete a page (published pages cannot be deleted) |

### Pages (Platform Admin) — `/api/v1/cms/admin/{tenantKey}/pages`

Cross-tenant operations via `{tenantKey}` path variable.

| Method   | Path                                 | Auth                 | Description                          |
| -------- | ------------------------------------ | -------------------- | ------------------------------------ |
| `GET`    | `/admin/{tenantKey}/pages`           | JWT `PLATFORM_ADMIN` | List pages (paginated)               |
| `GET`    | `/admin/{tenantKey}/pages/hierarchy` | JWT `PLATFORM_ADMIN` | Flat list for the parent-page picker |
| `GET`    | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Get page by ID (all translations)    |
| `POST`   | `/admin/{tenantKey}/pages`           | JWT `PLATFORM_ADMIN` | Create a page                        |
| `PUT`    | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Update a page                        |
| `DELETE` | `/admin/{tenantKey}/pages/{id}`      | JWT `PLATFORM_ADMIN` | Delete a page                        |

---

## Messaging

The CMS service consumes platform lifecycle events — it does not publish page events.

- **Exchange**: `iqkv.events` (topic)
- **Queue**: `iqkv.cms.tenant.provisioning`
- **DLQ**: `iqkv.cms.tenant.provisioning.dlq` (via `iqkv.dlx`, after 3 attempts)

| Routing Key      | Action                                         |
| ---------------- | ---------------------------------------------- |
| `tenant.created` | Run Liquibase tenant migrations for the schema |
| `tenant.updated` | Replay (idempotent) tenant migrations          |

Messaging is disabled by default (`iqkv.messaging.rabbitmq.enabled=false`) and enabled per
profile.

---

## Tech Stack

- Java 25 / Spring Boot (via `com.iqkv:boot-parent-pom`)
- MyBatis + PostgreSQL 17 · Liquibase (system + per-tenant migrations)
- RabbitMQ (Spring AMQP) — tenant provisioning events only
- Micrometer + Prometheus · springdoc-openapi

---

## Prerequisites

- JDK 25 (Eclipse Temurin)
- Maven 3.9+
- Node.js >= 22.15.0 & pnpm >= 10.33.2 (git hooks)
- Docker & Docker Compose

## Quick Start

```bash
git clone https://github.com/IQKV/foundation-cms-service.git
cd foundation-cms-service

pnpm install          # git hooks

cp .env.example .env.local
# Edit .env.local — defaults work for local Docker setup

docker compose up -d  # PostgreSQL, RabbitMQ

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
| `JWT_PUBLIC_KEY_PATH`           | `classpath:keys/public.pem`         | RS256 public key (local dev / tests)                                   |
| `ROLLOUT_MODE`                  | `MULTI_TENANT`                      | `MULTI_TENANT` or `SINGLE_TENANT`                                      |
| `DEFAULT_TENANT_KEY`            | `platform`                          | Default tenant key for `SINGLE_TENANT` mode                            |
| `DEFAULT_TENANT_NAME`           | `Acme Corp.`                        | Display name for the default tenant                                    |
| `BILLING_SERVICE_URI`           | `http://foundation-billing-service` | Billing service base URL for plan catalog                              |
| `BILLING_PLAN_REFRESH_INTERVAL` | `PT10M`                             | Plan catalog cache refresh cadence (ISO-8601)                          |

> Copy `.env.example` to `.env.local` / `.env.uat` / `.env.prd` and fill in values per environment.

## Maven Commands

```bash
./mvnw clean verify -Dcheckstyle.skip=true   # Build and test
./mvnw test -Dcheckstyle.skip=true           # Tests only
./mvnw checkstyle:check                       # Explicit style check
./mvnw jacoco:report                          # Coverage → target/site/jacoco/
./mvnw clean package -Pproduction            # Production build
```

## Docker

```bash
# Infrastructure only (run service from IDE)
docker compose up -d

# Full stack including service container
docker build -t iqkv/foundation-cms-service:latest .
docker compose -f compose.container.yaml up -d
```

## Monitoring

| Endpoint                   | Description                 |
| -------------------------- | --------------------------- |
| `GET /actuator/health`     | Liveness + readiness probes |
| `GET /actuator/info`       | Build and app metadata      |
| `GET /actuator/prometheus` | Prometheus scrape endpoint  |
| `GET /swagger-ui.html`     | Swagger UI                  |

Standard JVM, HTTP server, and connection-pool metrics via Micrometer. No custom business
metrics.

## Project Structure

```
src/main/java/com/iqkv/foundation/cmsservice/
├── CmsApplication.java
├── page/                         # Page management bounded context (flat layout)
│   ├── Page.java / PageTranslation.java / PageStatus.java
│   ├── PageService.java / PageServiceImpl.java
│   ├── PageMapper.java           # MyBatis mapper
│   ├── PageRestResource.java     # Public read API
│   ├── TenantPageRestResource.java # Tenant-scoped management
│   ├── AdminPageRestResource.java  # Platform-admin management
│   └── dto/                      # PageDtos, PageDtoMapper, summary/hierarchy rows
├── tenancy/                      # TenantExtractionFilter (X-Tenant-ID / JWT claim)
├── shared/                       # Exceptions (PageNotFoundException, ...)
└── infrastructure/               # Spring config, security, MyBatis, RabbitMQ setup
```

> See [AGENTS.md](AGENTS.md) for repository structure, development patterns, and agent guidelines.

---

## License

Apache License 2.0 — see [LICENSE](LICENSE).

## Contributing

[Contributing Guidelines](.github/CONTRIBUTING.md) · [Code of Conduct](.github/CODE_OF_CONDUCT.md)
