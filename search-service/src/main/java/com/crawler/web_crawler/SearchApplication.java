/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler;

import com.crawler.web_crawler.service.KafkaProducerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.TimeZone;

@SpringBootApplication
public class SearchApplication {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static void main(String[] args) {
        SpringApplication.run(SearchApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(KafkaProducerService kafkaProducerService, org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                jdbcTemplate.execute("CREATE FULLTEXT INDEX idx_ft_title_content ON pages(title, content)");
                System.out.println("✅ MySQL FULLTEXT index 'idx_ft_title_content' initialized successfully.");
            } catch (Exception e) {
                // Index already exists or created by DDL
            }
            System.out.println("🚀 Search Application Online. Sending Seed URL to Kafka Frontier...");
            String seedUrl = "https://react.dev";
            kafkaProducerService.sendUrl(seedUrl);
            System.out.println("📥 Seed URL pushed to 'url-queue' from Search Coordinator.");
        };
    }
}
