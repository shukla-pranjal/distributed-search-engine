/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler.controller;

import com.crawler.web_crawler.entity.PageEntity;
import com.crawler.web_crawler.repository.PageRepository;
import com.crawler.web_crawler.service.KafkaProducerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class SearchController {

    private final PageRepository pageRepository;
    private final KafkaProducerService kafkaProducerService;

    public SearchController(PageRepository pageRepository, KafkaProducerService kafkaProducerService) {
        this.pageRepository = pageRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam String q) {
        // Format query for MySQL IN BOOLEAN MODE syntax (e.g., "react web" -> "+react* +web*")
        String formattedQuery = java.util.Arrays.stream(q.trim().split("\\s+"))
                .filter(term -> !term.isEmpty())
                .map(term -> "+" + term + "*")
                .collect(Collectors.joining(" "));
        
        List<PageEntity> results = pageRepository.searchFullText(formattedQuery);
        
        return results.stream()
                .map(page -> new SearchResult(page.getTitle(), page.getUrl(), page.getDescription()))
                .collect(Collectors.toList());
    }

    @GetMapping("/seed")
    public String seed(@RequestParam String url) {
        kafkaProducerService.sendUrl(url);
        return "📥 Seeded URL: " + url;
    }

    // Small inner DTO record for clean JSON output representation
    public record SearchResult(String title, String url, String description) {}
}
