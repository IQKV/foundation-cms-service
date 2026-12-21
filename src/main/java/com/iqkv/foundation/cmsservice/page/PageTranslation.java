package com.iqkv.foundation.cmsservice.page;

import java.util.UUID;

public class PageTranslation {

  private UUID pageId;
  private String locale;
  private String title;
  private String content;
  private String seoTitle;
  private String seoDescription;
  private String seoOpenGraphTitle;
  private String seoOpenGraphDescription;
  private String seoCanonicalUrl;

  public UUID getPageId() {
    return pageId;
  }

  public void setPageId(final UUID pageId) {
    this.pageId = pageId;
  }

  public String getLocale() {
    return locale;
  }

  public void setLocale(final String locale) {
    this.locale = locale;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }

  public String getContent() {
    return content;
  }

  public void setContent(final String content) {
    this.content = content;
  }

  public String getSeoTitle() {
    return seoTitle;
  }

  public void setSeoTitle(final String seoTitle) {
    this.seoTitle = seoTitle;
  }

  public String getSeoDescription() {
    return seoDescription;
  }

  public void setSeoDescription(final String seoDescription) {
    this.seoDescription = seoDescription;
  }

  public String getSeoOpenGraphTitle() {
    return seoOpenGraphTitle;
  }

  public void setSeoOpenGraphTitle(final String seoOpenGraphTitle) {
    this.seoOpenGraphTitle = seoOpenGraphTitle;
  }

  public String getSeoOpenGraphDescription() {
    return seoOpenGraphDescription;
  }

  public void setSeoOpenGraphDescription(final String seoOpenGraphDescription) {
    this.seoOpenGraphDescription = seoOpenGraphDescription;
  }

  public String getSeoCanonicalUrl() {
    return seoCanonicalUrl;
  }

  public void setSeoCanonicalUrl(final String seoCanonicalUrl) {
    this.seoCanonicalUrl = seoCanonicalUrl;
  }
}
