package com.iqkv.foundation.cmsservice.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InvalidPlatformModeExceptionTest {

  @Test
  void constructWithMessage_storesMessage() {
    final var ex = new InvalidPlatformModeException("rollout mode not configured");

    assertThat(ex).isInstanceOf(RuntimeException.class);
    assertThat(ex.getMessage()).isEqualTo("rollout mode not configured");
    assertThat(ex.getCause()).isNull();
  }

  @Test
  void constructWithMessageAndCause_storesBoth() {
    final var cause = new IllegalArgumentException("bad value");

    final var ex = new InvalidPlatformModeException("invalid mode: XYZ", cause);

    assertThat(ex.getMessage()).isEqualTo("invalid mode: XYZ");
    assertThat(ex.getCause()).isSameAs(cause);
  }

  @Test
  void isRuntimeException_doesNotRequireDeclaration() {
    // Verify it is unchecked — assignable to RuntimeException
    final RuntimeException ex = new InvalidPlatformModeException("msg");

    assertThat(ex).isNotNull();
  }
}
