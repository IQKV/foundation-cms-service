package com.iqkv.foundation.cmsservice.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class PageNotFoundExceptionTest {

  @Test
  void constructWithUuid_messageContainsId() {
    final var id = UUID.randomUUID();

    final var ex = new PageNotFoundException(id);

    assertThat(ex).isInstanceOf(RuntimeException.class);
    assertThat(ex.getMessage()).contains(id.toString());
  }

  @Test
  void constructWithSlug_messageContainsSlug() {
    final var ex = new PageNotFoundException("about-us");

    assertThat(ex).isInstanceOf(RuntimeException.class);
    assertThat(ex.getMessage()).contains("about-us");
  }

  @Test
  void constructWithUuid_noCause() {
    final var ex = new PageNotFoundException(UUID.randomUUID());

    assertThat(ex.getCause()).isNull();
  }

  @Test
  void constructWithSlug_noCause() {
    final var ex = new PageNotFoundException("slug");

    assertThat(ex.getCause()).isNull();
  }

  @Test
  void twoDistinctUuids_produceDistinctMessages() {
    final var id1 = UUID.randomUUID();
    final var id2 = UUID.randomUUID();

    assertThat(new PageNotFoundException(id1).getMessage())
        .isNotEqualTo(new PageNotFoundException(id2).getMessage());
  }
}
