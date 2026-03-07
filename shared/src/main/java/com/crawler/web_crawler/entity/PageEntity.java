/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "VARCHAR(768)", unique = true)
    private String url;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime crawledAt;
}
