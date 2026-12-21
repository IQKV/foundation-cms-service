package com.iqkv.foundation.cmsservice.page;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.iqkv.foundation.cmsservice.page.dto.PageDtos;

public interface PageService {

  PageDtos.PageResponse create(PageDtos.CreatePageRequest request);

  PageDtos.PageResponse update(UUID id, PageDtos.UpdatePageRequest request);

  void delete(UUID id);

  PageDtos.PageResponse getById(UUID id);

  PageDtos.PageResponse getBySlug(String slug, Locale locale);

  PageDtos.PageListResponse getAll(int limit, int offset);

  PageDtos.PageSummaryListResponse getAllSummary(int limit, int offset);

  List<PageDtos.PageHierarchyItem> getHierarchyItems();

  List<PageDtos.PageResponse> getPublishedByLocale(Locale locale);

}
