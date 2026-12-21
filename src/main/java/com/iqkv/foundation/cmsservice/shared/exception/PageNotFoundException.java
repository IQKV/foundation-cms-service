package com.iqkv.foundation.cmsservice.shared.exception;

import java.util.UUID;

public class PageNotFoundException extends ResourceNotFoundException {
  public PageNotFoundException(final UUID id) {
    super("Page not found: " + id);
  }

  public PageNotFoundException(final String slug) {
    super("Page not found: " + slug);
  }
}
