/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.crawler.web_crawler.entity.PageEntity;
import java.util.List;

@Repository
public interface PageRepository extends JpaRepository<PageEntity, Long> {
    
    boolean existsByUrl(String url);
    
    java.util.Optional<PageEntity> findByUrl(String url);

    // High-performance Native MySQL Full-Text Search lookup
    @Query(value = "SELECT * FROM pages WHERE MATCH(title, content) AGAINST(:searchQuery IN BOOLEAN MODE)", nativeQuery = true)
    List<PageEntity> searchFullText(@Param("searchQuery") String searchQuery);
}
