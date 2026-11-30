# API Documentation

REST API for the CMS service. Base URL: `http://localhost:8080`, base path: `/api/v1/cms`.

All payloads are `application/json`. The interactive OpenAPI reference is served at `/swagger-ui.html` (JSON at `/api-docs`) when the active profile exposes it.

## Authentication & tenancy

| Surface | Path prefix                           | Authentication                                  | Tenant resolution                          |
| ------- | ------------------------------------- | ----------------------------------------------- | ------------------------------------------ |
| Public  | `/api/v1/cms/pages`                   | None                                            | `X-Tenant-ID` request header (required)    |
| Tenant  | `/api/v1/cms/tenant/pages`            | JWT bearer, authority `TENANT_OWNER` or `ADMIN` | JWT `tenant_id` claim (no path variable)   |
| Admin   | `/api/v1/cms/admin/{tenantKey}/pages` | JWT bearer, authority `PLATFORM_ADMIN`          | `{tenantKey}` path variable (cross-tenant) |

Authorities are read from the JWT `authorities` claim. The service is an OAuth2 resource server — it validates tokens issued by the IAM service and never issues tokens itself. Requests without the required tenant context are rejected with `400` (`Missing or invalid tenant context`).

## Locale handling

Reads of published content resolve a target locale from:

1. the `?locale=` query parameter (e.g. `fr-FR`), or
2. the `Accept-Language` header, or
3. the default locale.

When a page is served, translations are resolved through a fallback chain: exact match (`fr-FR`) → same-language regional variant (`fr-*`) → language only (`fr`) → English (`en-US`). The response always carries exactly one translation.

## Endpoints

### Public pages

#### `GET /api/v1/cms/pages`

List all published pages for the resolved locale.

| Parameter (header/query) | Required | Description                   |
| ------------------------ | -------- | ----------------------------- |
| `X-Tenant-ID`            | yes      | Tenant key (8-char NanoID)    |
| `locale`                 | no       | Locale override, e.g. `fr-FR` |

Response `200`:

```json
[
    {
        "id": "3f2a4c1e-9b7d-4f1a-8c2e-1d5a6b7c8d90",
        "slug": "home",
        "parentId": null,
        "template": "default",
        "status": "PUBLISHED",
        "createdAt": "2026-06-22T10:15:30",
        "updatedAt": "2026-06-22T10:15:30",
        "translations": [
            {
                "locale": "en-US",
                "title": "Welcome to our Platform",
                "content": "<h1>Welcome!</h1>",
                "seoTitle": "Home - Our Platform",
                "seoDescription": "Welcome to our platform.",
                "seoOpenGraphTitle": null,
                "seoOpenGraphDescription": null,
                "seoCanonicalUrl": null
            }
        ]
    }
]
```

#### `GET /api/v1/cms/pages/{slug}`

Get a single published page by slug. Returns `404` if no published page matches the slug.

| Parameter (header/query/path) | Required | Description     |
| ----------------------------- | -------- | --------------- |
| `X-Tenant-ID`                 | yes      | Tenant key      |
| `slug`                        | yes      | Page slug       |
| `locale`                      | no       | Locale override |

Response `200`: a single page object (shape as above).

### Tenant pages

Requires authority `TENANT_OWNER` or `ADMIN`. The authenticated tenant's schema is used automatically.

| Method   | Path                                 | Description                                                             |
| -------- | ------------------------------------ | ----------------------------------------------------------------------- |
| `GET`    | `/api/v1/cms/tenant/pages`           | Paginated summary list (`?limit=` default `20`, `?offset=` default `0`) |
| `GET`    | `/api/v1/cms/tenant/pages/hierarchy` | Flat list of pages for a parent-page picker                             |
| `GET`    | `/api/v1/cms/tenant/pages/{id}`      | Full page by ID (all translations)                                      |
| `POST`   | `/api/v1/cms/tenant/pages`           | Create a page                                                           |
| `PUT`    | `/api/v1/cms/tenant/pages/{id}`      | Update a page                                                           |
| `DELETE` | `/api/v1/cms/tenant/pages/{id}`      | Delete a page                                                           |

### Admin pages

Requires authority `PLATFORM_ADMIN`. Operates cross-tenant through the `{tenantKey}` path variable.

| Method   | Path                                            | Description                                                             |
| -------- | ----------------------------------------------- | ----------------------------------------------------------------------- |
| `GET`    | `/api/v1/cms/admin/{tenantKey}/pages`           | Paginated summary list (`?limit=` default `20`, `?offset=` default `0`) |
| `GET`    | `/api/v1/cms/admin/{tenantKey}/pages/hierarchy` | Flat list of pages for a parent-page picker                             |
| `GET`    | `/api/v1/cms/admin/{tenantKey}/pages/{id}`      | Full page by ID (all translations)                                      |
| `POST`   | `/api/v1/cms/admin/{tenantKey}/pages`           | Create a page                                                           |
| `PUT`    | `/api/v1/cms/admin/{tenantKey}/pages/{id}`      | Update a page                                                           |
| `DELETE` | `/api/v1/cms/admin/{tenantKey}/pages/{id}`      | Delete a page                                                           |

## Data model

### Page

| Field          | Type           | Notes                                  |
| -------------- | -------------- | -------------------------------------- |
| `id`           | UUID           | Server-generated                       |
| `slug`         | string         | Unique, SEO-friendly                   |
| `parentId`     | UUID \| null   | Parent page for hierarchical structure |
| `template`     | string \| null | Rendering template identifier          |
| `status`       | enum           | `DRAFT`, `PUBLISHED`, `SCHEDULED`      |
| `createdAt`    | datetime       | Timestamp                              |
| `updatedAt`    | datetime       | Timestamp                              |
| `translations` | Translation[]  | One entry per locale                   |

### Translation

| Field                     | Type           | Notes                 |
| ------------------------- | -------------- | --------------------- |
| `locale`                  | string         | e.g. `en-US`, `fr-FR` |
| `title`                   | string         |                       |
| `content`                 | string \| null | HTML                  |
| `seoTitle`                | string \| null |                       |
| `seoDescription`          | string \| null |                       |
| `seoOpenGraphTitle`       | string \| null |                       |
| `seoOpenGraphDescription` | string \| null |                       |
| `seoCanonicalUrl`         | string \| null |                       |

### Create / update request

```json
{
    "slug": "about-us",
    "parentId": null,
    "template": "default",
    "status": "DRAFT",
    "translations": [
        {
            "locale": "en-US",
            "title": "About Us",
            "content": "<h1>About Us</h1>",
            "seoTitle": "About Us",
            "seoDescription": "Learn more about our company.",
            "seoOpenGraphTitle": null,
            "seoOpenGraphDescription": null,
            "seoCanonicalUrl": null
        }
    ]
}
```

An `en-US` translation is mandatory. On update, the existing translations are replaced by the submitted set.

### Paginated summary response

```json
{
    "items": [
        {
            "id": "3f2a4c1e-9b7d-4f1a-8c2e-1d5a6b7c8d90",
            "slug": "home",
            "parentId": null,
            "template": "default",
            "status": "DRAFT",
            "title": "Welcome to our Platform",
            "createdAt": "2026-06-22T10:15:30",
            "updatedAt": "2026-06-22T10:15:30"
        }
    ],
    "totalElements": 1
}
```

### Hierarchy item response

```json
[
    {
        "id": "3f2a4c1e-9b7d-4f1a-8c2e-1d5a6b7c8d90",
        "slug": "home",
        "parentId": null,
        "title": "Welcome to our Platform"
    }
]
```

## Business rules

- Every page must have an `en-US` translation; create/update requests without one are rejected.
- A `PUBLISHED` page cannot be updated or deleted.
- `slug` is unique per tenant.

## Errors

Errors follow [RFC 7807](https://www.rfc-editor.org/rfc/rfc7807) `application/problem+json`:

```json
{
    "type": "about:blank",
    "title": "Not Found",
    "status": 404,
    "detail": "Page not found: no-such-slug",
    "instance": "/api/v1/cms/pages/no-such-slug",
    "correlationId": "8f2c1a9e4b7d",
    "requestId": "req-1a2b3c4d"
}
```

| Status | Meaning                                                              |
| ------ | -------------------------------------------------------------------- |
| `400`  | Validation failure, missing required header/parameter, type mismatch |
| `401`  | Missing or invalid credentials                                       |
| `403`  | Authenticated but lacking the required authority (or plan quota)     |
| `404`  | Page or resource not found                                           |
| `405`  | Method not allowed                                                   |
| `409`  | Conflict with existing data (e.g. duplicate slug)                    |
| `415`  | Unsupported media type                                               |
| `500`  | Unhandled server error                                               |
| `502`  | Upstream billing service error                                       |
| `503`  | Database unavailable                                                 |

Every response carries the `correlationId` (from the request correlation ID filter) and a generated `requestId` for tracing.
