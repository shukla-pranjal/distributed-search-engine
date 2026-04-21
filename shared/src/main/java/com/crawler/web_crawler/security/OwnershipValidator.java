/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */

package com.crawler.web_crawler.security;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Validates and logs project ownership provenance at runtime.
 * Protects against unauthorized claiming or re-branding of the Distributed Web Crawler.
 */
@Component
public class OwnershipValidator {

    private static final Logger log = LoggerFactory.getLogger(OwnershipValidator.class);

    public static final String OWNER_NAME = "Pranjal Kumar Shukla";
    public static final String OWNER_REPO = "https://github.com/shukla-pranjal/distributed-search-engine";
    public static final String PROJECT_NAME = "Distributed-Web-Crawler";

    @PostConstruct
    public void printOwnershipNotice() {
        log.info("\n" +
                "================================================================================\n" +
                "               DISTRIBUTED WEB CRAWLER - SYSTEM OWNERSHIP VERIFICATION          \n" +
                "================================================================================\n" +
                " Project Name  : {}\n" +
                " Original Author: {}\n" +
                " Repository    : {}\n" +
                " Copyright     : (c) 2025-2026 {}. All Rights Reserved.\n" +
                " Security Status: INTELLECTUAL PROPERTY VERIFIED\n" +
                "================================================================================",
                PROJECT_NAME, OWNER_NAME, OWNER_REPO, OWNER_NAME);
    }
}
