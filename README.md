# 🕷️ Distributed Web Crawler & Full-Text Search Engine

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square&logo=openjdk)](https://openjdk.org/)
[![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Distributed-black.svg?style=flat-square&logo=apachekafka)](https://kafka.apache.org/)
[![Redis](https://img.shields.io/badge/Redis-Redisson-red.svg?style=flat-square&logo=redis)](https://redis.io/)
[![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-blue.svg?style=flat-square&logo=mysql)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?style=flat-square&logo=docker)](https://www.docker.com/)

> **Author**: Pranjal Kumar Shukla ([@shukla-pranjal](https://github.com/shukla-pranjal))  
> **Repository**: [https://github.com/shukla-pranjal/distributed-search-engine](https://github.com/shukla-pranjal/distributed-search-engine)  
> **Copyright**: &copy; 2025-2026 Pranjal Kumar Shukla. All rights reserved.  
> **Notice**: Proprietary intellectual property. Unauthorized cloning, re-branding, or claiming ownership is strictly prohibited. See [LICENSE](LICENSE) and [COPYRIGHT.md](COPYRIGHT.md).

---

## 📌 Executive Summary

**Distributed Web Crawler & Search Engine** is an enterprise-grade, event-driven web indexing platform designed for massive concurrency, fault-tolerant rendering, and real-time document search.

Built on **Java 21 Virtual Threads**, **Spring Boot 3.4**, **Apache Kafka (KRaft mode)**, **Redisson Bloom Filters**, and **Microsoft Playwright**, the system dynamically scales across worker nodes to index both static HTML and dynamic single-page applications (SPAs).

---

## 🏗️ System Architecture

![Distributed Search Engine Architecture](image1_Architecture.png)

### Component Topology

```mermaid
flowchart TD
    Client([🌐 Client / User]) -->|HTTP GET /seed| SearchAPI[search-service\nREST API - Port 8081]
    Client -->|HTTP GET /search| SearchAPI
    
    subgraph Event Infrastructure [Apache Kafka Cluster]
        HighQ[url-queue-high\n.edu / .gov Priority]
        StdQ[url-queue\nStandard URLs]
        DLQ[url-queue-dlt\nDead Letter Queue]
    end

    SearchAPI -->|Produce Target URL| EventInfrastructure
    
    subgraph Crawler Workers [crawler-service - Port 8082]
        Consumer[Kafka Concurrent Consumer]
        BloomCheck{Redis Bloom Filter\nVisited?}
        RobotsCheck{Robots.txt & Rate Limit\nAllowed?}
        Renderer[Hybrid Renderer\nJsoup Fast-Path / Playwright Browser]
    end

    Consumer --> BloomCheck
    BloomCheck -->|New URL| RobotsCheck
    RobotsCheck -->|Permitted| Renderer
    
    subgraph Data Stores
        RedisDB[(Redis Cache & Bloom Filter)]
        MySQLDB[(MySQL 8.0 Database\nFULLTEXT Index)]
    end

    BloomCheck <-->|Atomic Check| RedisDB
    RobotsCheck <-->|Domain Rate Limit| RedisDB
    Renderer -->|Extracted Page & Links| MySQLDB
    Renderer -->|Discovered Links| EventInfrastructure
```

---

## 🔄 Sequence Workflow

### End-to-End Crawl & Indexing Pipeline

```mermaid
sequenceDiagram
    autonumber
    actor User as Client
    participant Search as Search Service
    participant Kafka as Kafka Queue
    participant Crawler as Crawler Service
    participant Redis as Redis (Bloom/Rate)
    participant MySQL as MySQL Database

    User->>Search: GET /seed?url=https://example.com
    Search->>Kafka: Publish target URL (Priority/Standard topic)
    Kafka->>Crawler: Consume URL event
    Crawler->>Redis: Check URL in Visited Bloom Filter
    alt Already Visited
        Redis-->>Crawler: Duplicate URL
        Crawler->>Crawler: Skip processing
    else New URL
        Redis-->>Crawler: Unique URL
        Crawler->>Redis: Check Domain Rate Limit & Robots.txt
        Crawler->>Crawler: Render Page (Jsoup fallback or Playwright virtual thread)
        Crawler->>MySQL: Save Page Entity (Title, Content, Metadata)
        Crawler->>Kafka: Publish newly discovered outgoing links
        Crawler->>Redis: Add URL to Visited Bloom Filter
        Search-->>User: 200 OK (Seed Queued)
    end
```

---

## 🌟 Key Technical Features

### ⚡ 1. Java 21 Virtual Threads & Hybrid Rendering Engine
- **Virtual-Thread Kafka Consumers**: Kafka listener consumer loops run on Java virtual threads, with listener concurrency bounded by `KAFKA_LISTENER_CONCURRENCY` (default `3`) and Kafka partition assignment.
- **Fast-Path Static Parser (Jsoup)**: Executes high-throughput parsing for static HTML pages with minimal memory footprint.
- **Headless Browser Engine (Playwright)**: Renders dynamic JavaScript frameworks (React, Vue, Angular, Next.js) using headless Chromium instances.
- **Resource Optimization**: Intercepts browser network requests to block images, fonts, stylesheets, and media. Measure crawl throughput and latency on your target workload before quoting a performance improvement.

### 📈 Prometheus Metrics & Grafana Dashboard
- Both services expose health and Prometheus metrics at `/actuator/prometheus`.
- Docker Compose starts Prometheus on `http://localhost:9090` and Grafana on `http://localhost:3000` (default login `admin` / `admin`; set `GRAFANA_PASSWORD` before deployment).
- The provisioned **Crawler and Search Overview** dashboard reports search request rate and p95 HTTP duration alongside JVM heap and crawler CPU metrics. Search latency depends on the workload and environment; no fixed latency target is claimed here.

### 🎯 2. Atomic Deduplication with Redisson Bloom Filters
![Redis Bloom Filter Strategy](image2_redis.png)
- **Memory-Efficient Deduplication**: Utilizes Redis-backed `RBloomFilter` configured for 1,000,000 URLs at a 3% false-positive rate.
- **Constant Time $O(1)$ Checks**: Prevents infinite crawling loops across distributed nodes before triggering network requests.

### 🚦 3. Domain Politeness & Distributed Rate Limiting
- **Robots.txt Adherence**: Downloads, parses, and caches `robots.txt` directives per host.
- **Domain Sliding Window**: Enforces domain rate limits using Redis atomic buckets to prevent overloading target web servers.

### 🔀 4. Event Streaming & Priority Topics
- **Priority Topic Routing**: Routes `.edu`, `.gov`, and high-authority domains to `url-queue-high` for immediate ingestion.
- **Dead Letter Queue (DLQ)**: Retries transient errors (e.g. timeout, network blip) 3 times with exponential backoff before sending to `url-queue-dlt`. Bypasses retries for permanent errors (404 Not Found, Forbidden).

### 🔍 5. MySQL 8.0 Full-Text Search Engine
- **Boolean Mode Searching**: Native MySQL `FULLTEXT` indexing on page titles, URLs, and parsed body content.
- **Relevance Scoring**: Ranks search results by term frequency and match relevance.

---

## 📁 Repository Structure

```text
Distributed-Web-Crawler/
├── pom.xml                        # Parent Multi-Module POM (License Enforcer)
├── docker-compose.yml             # Full-Stack Container Orchestration
├── LICENSE                        # Proprietary Software License
├── NOTICE                         # Original Author Provenance Notice
├── COPYRIGHT.md                   # Anti-Plagiarism & IP Declarations
├── license-header.txt             # License Header Template
├── crawler-service/               # Worker Microservice (Playwright + Kafka Consumer)
│   ├── Dockerfile                 # Multi-stage Docker Build (Playwright Chromium)
│   └── src/main/java/com/crawler/web_crawler/
│       ├── config/                # Kafka & Thread Pool Configurations
│       └── service/               # Playwright, Robots.txt & Crawl Services
├── search-service/                # Ingestion & REST Search API Microservice
│   ├── Dockerfile                 # Alpine JRE Light Build
│   └── src/main/java/com/crawler/web_crawler/
│       ├── controller/            # REST Endpoints (/seed, /search)
│       └── service/               # Kafka Seed Producer Service
└── shared/                        # Shared Domain Model & Utilities
    └── src/main/java/com/crawler/web_crawler/
        ├── entity/                # JPA Page Entities
        ├── config/                # Redisson & Redis Configurations
        └── security/              # Ownership & Provenance Startup Validator
```

---

## ⚡ REST API Reference

### 1. Seed New URL Target
Queues a target URL into the distributed crawler queue.

- **URL**: `/seed`
- **Method**: `GET`
- **Query Parameters**:
  - `url` (string, required): Full target URL (e.g. `https://react.dev`)

#### Example Request:
```bash
curl -X GET "http://localhost:8081/seed?url=https://react.dev"
```

#### Response:
```json
"Seed URL queued successfully: https://react.dev"
```

---

### 2. Search Index
Executes a full-text boolean query against indexed web pages.

- **URL**: `/search`
- **Method**: `GET`
- **Query Parameters**:
  - `q` (string, required): Search query string (e.g. `react state hooks`)

#### Example Request:
```bash
curl -X GET "http://localhost:8081/search?q=react"
```

#### Response:
```json
[
  {
    "id": 1,
    "url": "https://react.dev/learn",
    "title": "Quick Start – React",
    "content": "Welcome to the React documentation! This page will give you an introduction...",
    "crawledAt": "2026-04-27T16:15:00"
  }
]
```

---

## 🛠️ Quick Start & Deployment

### Option A: Launch Full Container Stack (Docker Compose)
Build and start all services (MySQL 8.0, Redis 7, Kafka KRaft, `search-service`, `crawler-service`, Prometheus, and Grafana):

```bash
docker compose up -d --build
```

To run three crawler worker containers (matching the three partitions on each URL topic):

```bash
docker compose up -d --build --scale crawler-service=3
```

Each worker uses the same Kafka consumer group; Kafka assigns partitions among the active consumers. A throughput comparison still requires a controlled before/after benchmark on the same machine and workload.

Verify service status:
```bash
docker compose ps
```

### Option B: Local Maven Execution
1. **Start Infrastructure Services**:
   ```bash
   docker compose up -d mysql redis kafka
   ```

2. **Compile & Validate License Headers**:
   ```bash
   mvn clean install
   ```

3. **Launch Microservices**:
   ```bash
   # Terminal 1: Search API Service
   mvn -pl search-service spring-boot:run

   # Terminal 2: Crawler Worker Service
   mvn -pl crawler-service spring-boot:run
   ```

---

## 🛡️ License & Code Ownership Protection

This project includes an automated code protection framework:
- **Build Enforcement**: `com.mycila:license-maven-plugin` enforces proprietary headers across all source files during Maven `validate`/`compile` phases.
- **Runtime Validation**: `OwnershipValidator.java` logs startup provenance verifying **Pranjal Kumar Shukla** as original author.

Copyright &copy; 2025-2026 **Pranjal Kumar Shukla** ([@shukla-pranjal](https://github.com/shukla-pranjal)). All rights reserved.
