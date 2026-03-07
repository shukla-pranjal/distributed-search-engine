/*
 * Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)
 *
 * PROPRIETARY AND INTELLECTUAL PROPERTY NOTICE.
 * All rights reserved. Unauthorized copying, cloning, modification, distribution,
 * re-branding, or claiming ownership of this project or any portion thereof,
 * via any medium is strictly prohibited.
 */
package com.crawler.web_crawler.exception;

public class PermanentCrawlException extends CrawlException {
    public PermanentCrawlException(String message) {
        super(message);
    }

    public PermanentCrawlException(String message, Throwable cause) {
        super(message, cause);
    }
}
