# Concurrency

A financial writer locks one team row with SELECT FOR UPDATE, checks current membership, then reserves the idempotency key. The default PostgreSQL READ COMMITTED level lets a waiting writer observe the preceding commit. Confirmation rechecks the debt and credit under this lock. The resolution primary key prevents two successful outcomes for a single request. Read-only ledger views use REPEATABLE READ.

```mermaid
sequenceDiagram
 participant UI
 participant Ledger
 participant PostgreSQL
 UI->>Ledger: Expense and UUID
 Ledger->>PostgreSQL: Lock team and check role
 Ledger->>PostgreSQL: Reserve key
 Ledger->>Ledger: Validate participants and split
 Ledger->>PostgreSQL: Event, transfers, postings and alerts
 PostgreSQL-->>Ledger: Commit after balance check
 Ledger-->>UI: Event UUID
```

Different groups can write independently. Hot groups serialize. A future multi-group operation should lock groups in sorted UUID order.