# FeatureFlow — Feature flags and progressive delivery

Java 21, Spring Boot, Spring Security, PostgreSQL, Redis, Flyway, React, TypeScript, Vite, Docker, Testcontainers and Playwright.

## Three resume bullets

- Built a multi-tenant feature management application with role checks, deterministic percentage rollouts and dependency validation.
- Implemented telemetry-based release guardrails with minimum sample checks, p95 latency thresholds and versioned rollback.
- Tested tenant isolation, session rotation, Redis invalidation and rollback through HTTP against disposable PostgreSQL and Redis instances.

## Backend alternatives

- Serialized configuration changes by environment and rejected stale revisions using optimistic version checks.
- Designed a PostgreSQL outbox with retry tracking and a Redis cache keyed by configuration generation.

## Full-stack alternatives

- Connected React workspace controls to authenticated organization, project and flag APIs.
- Built a browser rollout preview and an environment-aware simulation endpoint for comparing draft and saved decisions.

## Software engineering alternatives

- Checked Java and TypeScript cohort assignment with a shared Unicode test vector.
- Implemented cycle rejection, prerequisite evaluation and transitive dependency lookup for feature configurations.

## DevOps alternatives

- Configured loopback-only PostgreSQL and Redis services with memory limits and health checks.
- Created a PowerShell preflight for memory, disk, ports, Docker and Java tooling.

## Interview evidence

- Verified an automated rollback with synthetic unhealthy traffic through a browser, Spring Boot, PostgreSQL and Redis.
- Measured loopback evaluation latency across cold, warm, concurrent, batch and Redis outage scenarios. See BENCHMARKS.md for sample sizes and constraints.

## Verified hardening examples

- Added scheduled launches with transactional row locking and tested concurrent activation, rollback and outbox replay against PostgreSQL.
- Reduced the median of three local stopped-Redis evaluation requests from 781.68 ms to 13.09 ms using bounded timeouts and a circuit breaker. This is an isolated failure demonstration.
- Built Java 21 and Node offline SDKs for simple versioned flag decisions. Verified a shared UTF-8 allocation boundary and recovery after HTTP 503 responses.
