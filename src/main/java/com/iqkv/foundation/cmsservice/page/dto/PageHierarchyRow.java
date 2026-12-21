package com.iqkv.foundation.cmsservice.page.dto;

import java.util.UUID;

/**
 * Flat MyBatis result class for the hierarchy query.
 * Maps the LEFT JOIN result (page + single en-US translation title)
 * used to build the parent-page picker in the admin UI.
 */
public class PageHierarchyRow {

  private UUID id;
  private String slug;
  private UUID parentId;
  private String title;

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

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }
}
