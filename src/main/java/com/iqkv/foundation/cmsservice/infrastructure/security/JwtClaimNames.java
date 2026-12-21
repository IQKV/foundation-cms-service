package com.iqkv.foundation.cmsservice.infrastructure.security;

/**
 * JWT claim name constants used by the CMS service.
 *
 * <p>These claims are issued by the IAM service ({@code foundation-iam-service}) and consumed
 * here for tenant resolution and authority mapping.
 *
 * <p>Only the claims actually read by this service are declared here.
 * The authoritative full list lives in {@code JwtClaimNames} inside {@code foundation-iam-service}.
 */
public final class JwtClaimNames {

  /**
   * Tenant key (8-character NanoID).
   * Used by {@code TenantExtractionFilter} as the fallback source when the
   * {@code X-Tenant-ID} header is absent.
   * Absent on platform-admin tokens — those operate cross-tenant.
   */
  public static final String TENANT_ID = "tenant_id";

  /**
   * Granted authority strings, e.g. {@code ["ROLE_USER", "TENANT_OWNER"]}.
   * Mapped to Spring Security {@code GrantedAuthority} instances by the
   * {@code JwtAuthenticationConverter}.
   */
  public static final String AUTHORITIES = "authorities";

  private JwtClaimNames() {
  }
}
