package com.iqkv.foundation.cmsservice.page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.iqkv.foundation.cmsservice.page.dto.PageHierarchyRow;
import com.iqkv.foundation.cmsservice.page.dto.PageSummaryRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PageMapper {

  void insert(Page page);

  void insertTranslation(PageTranslation translation);

  void update(Page page);

  void deleteTranslations(@Param("pageId") UUID pageId);

  void delete(@Param("id") UUID id);

  Optional<Page> findById(@Param("id") UUID id);

  Optional<Page> findBySlug(@Param("slug") String slug);

  List<Page> findAll(@Param("limit") int limit, @Param("offset") int offset);

  List<PageSummaryRow> findAllSummary(@Param("limit") int limit, @Param("offset") int offset);

  List<PageHierarchyRow> findAllForHierarchy();

  long countAll();

  List<Page> findPublished();

  Optional<Page> findPublishedBySlug(@Param("slug") String slug);

}
