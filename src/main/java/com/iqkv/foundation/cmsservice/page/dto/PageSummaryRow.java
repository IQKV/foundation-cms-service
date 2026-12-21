package com.iqkv.foundation.cmsservice.page.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.iqkv.foundation.cmsservice.page.PageStatus;

/**
 * Flat MyBatis result class for the admin summary list query.
 * Maps the LEFT JOIN result (page + single en-US translation title) without the full
 * collection overhead of {@link com.iqkv.foundation.cmsservice.page.Page}.
 */
public class PageSummaryRow {

  private UUID id;
  private String slug;
  private UUID parentId;
  private String template;
  private PageStatus status;
  private String title;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public String getSlug() {
    return slug;
  }

  public void setSlug(final String slug) {
    this.slug = slug;
  }

  public UUID getParentId() {
    return parentId;
  }

  public void setParentId(final UUID parentId) {
    this.parentId = parentId;
  }

  public String getTemplate() {
    return template;
  }

  public void setTemplate(final String template) {
    this.template = template;
  }

  public PageStatus getStatus() {
    return status;
  }

  public void setStatus(final PageStatus status) {
    this.status = status;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(final LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }
}
