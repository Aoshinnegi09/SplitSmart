# Redis and database authority

```mermaid
flowchart LR
  Membership --> Snapshot[PostgreSQL snapshot and event count]
  Snapshot --> Key[Group UUID plus version]
  Key -->|hit| Report
  Key -->|miss or error| Aggregate[SQL sum of active expenses]
  Aggregate --> Report
  Aggregate -->|best effort| Redis
  Write --> Commit --> NextVersion
```

Reports.report first obtains the authenticated member's groups. Within REPEATABLE READ it reads the authorized IDs and append-only event counts in one query, then reads the versioned keys with a single Redis MGET. The key uses spending:: followed by UUID and count. New events produce a new key, including revisions and reversals. Old keys expire after smart.cache-minutes (default five). One SQL GROUP BY query aggregates every missing team and a pipeline writes the results with TTL. The report needs one database query on a full cache hit and two on misses, independent of the number of groups.

The report catches Redis data-access failures and allows PostgreSQL reads. Hit and miss counters use Micrometer. Redis connects and commands time out at 750 ms. An outage can delay responses, and overall Actuator health may report DOWN. Auth counters use a per-address fixed minute with Redis expiry and a bounded in-memory fallback. One server maintains at most 10,000 distinct address windows per minute. Do not assume a distributed limit when Redis fails.

The dedicated Compose test checked two versioned keys, a cache hit and an unchanged balance after the cache stopped. It recorded another expense without Redis and verified the total changed from 1,001 to 2,002 minor units. After Redis recovered, the report repopulated. Restarting the database and the JVM retained the expected 900-unit receivable. Only PostgreSQL determines eligibility for confirmation.