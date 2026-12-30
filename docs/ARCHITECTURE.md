# Architecture

SplitSmart is a Java 21 modular monolith. Spring MVC binds JSON records. Auth and Account own session and profile changes. Groups manages membership. Ledger coordinates financial writes, while Money and Optimizer contain deterministic calculations. Personal uses a JPA repository for reads. Reports isolates the Redis-backed aggregate. SQL handles operations that need precise locking or PostgreSQL features.

```mermaid
flowchart LR
  Browser[React + TypeScript] --> Proxy[Vite or Nginx]
  Proxy --> Security[Spring Security]
  Security --> MVC[Spring MVC]
  MVC --> Ledger --> Money
  Ledger --> Optimizer
  MVC --> Reports --> Redis
  MVC --> Personal --> JPA --> PostgreSQL
  Ledger --> JDBC --> PostgreSQL
```

The browser holds a short-lived access token in memory. TanStack Query refreshes server state after writes. A dashboard filter scopes spending only. The outstanding balance always uses all current ledger entries in the selected group. The group comparison includes all dates.

RequestContext assigns a correlation ID and rejects cross-site writes. Auth consumes refresh sessions and records used digests in spent_refresh. Groups.preview shares the split engine with Ledger. V5 enforces append-only history. A private write locks the account, evaluates the monthly budget and emits a threshold notice in the same transaction. React computes selected-period comparisons in report.ts. A team uses INR, EUR or USD for its lifetime. Private records use INR.

Boot 4.2.1 manages Framework 7, Security 7, Jackson 3 and Reactor 3.9. History.page provides deterministic filtered pages for lists. Summary and export views still use full authenticated snapshots. Reports.report uses bulk Redis reads and one grouped SQL query for misses. Ledger batches posting and transfer inserts. RequestContext stores sanitized security metadata outside the business transaction.

```mermaid
sequenceDiagram
  Browser->>Account: Request reset
  Account->>PostgreSQL: Store digest and 15-minute deadline
  Account->>Mailpit: Local SMTP message
  Browser->>Account: Submit code and new password
  Account->>PostgreSQL: Consume code and replace hash
  Account->>PostgreSQL: Revoke sessions before commit
  Account-->>Browser: Reset complete
```