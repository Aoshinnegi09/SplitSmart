# PostgreSQL schema

Apply Flyway V1 through V6 in order. V1 creates identities, teams and the audit stream. V2 adds transfers, a deferred constraint trigger and open requests. V3 isolates private expenses and budgets. V4 adds recovery, receipts, notification preferences and the initial INR constraint. V5 introduces three allowed team currencies, team metadata, mutation guards, budget alert uniqueness and session family tracking.

```mermaid
erDiagram
 ACCOUNT ||--o{ SESSIONS : owns
 ACCOUNT ||--o| RECOVERY : requests
 ACCOUNT ||--o{ MEMBERS : joins
 TEAMS ||--o{ MEMBERS : contains
 TEAMS ||--o{ EVENTS : records
 ACCOUNT ||--o{ EVENTS : creates
 EVENTS ||--o{ TRANSFERS : produces
 EVENTS ||--o{ POSTINGS : balances
 EVENTS ||--o| RECEIPTS : documents
 EVENTS ||--o| RESOLUTIONS : supersedes
 PERSONAL ||--o{ BUDGET_ALERTS : crosses
 ACCOUNT ||--o{ PERSONAL : owns
 ACCOUNT ||--o{ SECURITY_EVENTS : performs
 ACCOUNT ||--o{ PRIVATE_CATEGORIES : owns
 PRIVATE_CATEGORIES o|--o{ PERSONAL : labels
 ACCOUNT ||--o{ ALERTS : receives
 ACCOUNT ||--o{ REQUESTS : retries
```

The membership key is (team, person). The posting key is (event, person). Timeline and inbox indexes lead with the foreign key used for filtering. JSONB preserves the submitted split and shares. FK-backed transfer rows allow reconciliation without deserializing the request. No API deletes group financial history. Restrict direct database access because the application role can still modify tables.

spent_refresh stores a used digest, family and expiry independently of the deleted session. The immutability triggers block UPDATE, DELETE and TRUNCATE on five history tables. They do not protect against a privileged owner disabling triggers.

V6 adds an append-only security_events table and owner-scoped private_categories. The composite foreign key prevents attaching a private category to another account's record. Rename changes the displayed label on linked history. Archived categories cannot be used by ID for new entries. The original label remains in personal. Indexes support per-user dates, team activity chronology and expense dates.
## Small-fixture plan review

The low-memory regression ran EXPLAIN ANALYZE with buffers through frontend/reliability.mjs. The ledger hash join returned two grouped rows in 0.252 ms with six shared hits. A sequential scan on the tiny join input was reasonable. History returned 12 rows in 0.135 ms via timeline_paging and a sort. Spending used expense_period and a resolutions_pkey index-only lookup in a nested loop, returning one aggregate in 0.189 ms. The inbox used alerts_paging then sorted 14 rows in 0.339 ms. These cached fixture results support retaining the indexes. Check sort memory and deep offsets against representative data before capacity planning. Reports groups totals in SQL and batches Redis operations across teams. Full reconciliation and snapshot views can still grow with account history.
