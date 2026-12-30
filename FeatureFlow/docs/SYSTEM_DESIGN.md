# System design

A flag is a named, versioned choice. Operators change the choice through the management API. Applications ask for a value through the SDK API. They share one database so a committed change can be read immediately without waiting for notification delivery.

## Architecture

```mermaid
flowchart LR
    Operator --> UI[React console]
    UI --> Proxy[Vite or nginx]
    Proxy --> Auth[Spring Security]
    Auth --> Control[Tenants, Flags, Reviews, Releases]
    Store[Store example] --> SDK[Java or JS client]
    SDK --> Access[Sdk credential check]
    Access --> Engine[Engine and Allocation]
    Control --> Engine
    Control --> DB[(PostgreSQL)]
    Engine --> Cache[Delivery]
    Cache --> Redis[(Redis)]
    Cache --> DB
    DB --> Workers[Scheduled workers]
    Workers --> Feed[Durable notification feed]
    Feed --> Updates[SSE]
    Updates --> UI
    Workers --> Hooks[Local verifier or operator HTTPS endpoint]
```

The diagram shows logical responsibilities. In code, Flags and Sdk fetch snapshots before constructing Engine. Engine itself performs no network I/O. A database lookup remains necessary to verify scope and cache generation.

## Change propagation

```mermaid
sequenceDiagram
    actor User
    participant UI
    participant Flags
    participant SQL
    participant Delivery
    participant Redis
    participant Updates
    User->>UI: Save draft based on v3
    UI->>Flags: Expected version 3 and configuration
    Flags->>SQL: Check membership and lock environment
    alt Current version differs
        Flags-->>UI: 409 conflict
    else Review required
        Flags-->>UI: Direct save denied
    else Valid dependency graph and permissions
        Flags->>SQL: Revision 4, generation, activity and outbox
        SQL-->>Flags: Commit
        Flags-->>UI: Revision 4
        Delivery->>SQL: Claim due rows
        Delivery->>Redis: Publish event ID
        Delivery->>SQL: Insert notification and mark processed
        Updates->>SQL: Recheck authorization and fetch feed
        Updates-->>UI: Change event without configuration
    end
```

The UI keeps the user's draft. Refresh inventory and compare versions before resubmitting a conflict. A cache read that began earlier can still finish against the older generation. Notification delay and client fallback windows affect user-visible propagation.

## Evaluation flow

```mermaid
flowchart TD
    A[Authenticate and resolve environment] --> B{Valid flag and context?}
    B -- No --> X[SDK default]
    B -- Yes --> C{Killed, archived or disabled?}
    C -- Yes --> O[Off variation]
    C -- No --> D{Prerequisites satisfied?}
    D -- No --> O
    D -- Yes --> E{Individual override?}
    E -- Yes --> T[Target variation]
    E -- No --> F{First matching rule?}
    F -- Yes --> T
    F -- No --> G{Bucket in an interval?}
    G -- Yes --> W[Allocated variation]
    G -- No --> H[Default variation]
```

## Release control

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: Launch first percentage
    ACTIVE --> ACTIVE: Healthy advancement or more evidence needed
    ACTIVE --> PAUSED: Manual pause, lost authority or guardrail
    PAUSED --> ACTIVE: Resume with a fresh window
    ACTIVE --> COMPLETED: Last stage healthy
    ACTIVE --> ROLLED_BACK: Restore baseline
    PAUSED --> ROLLED_BACK: Manual restore
    ACTIVE --> CANCELLED: Cancel or superseded configuration
    PAUSED --> CANCELLED: Cancel
```

The scheduler locks one due plan at a time. Stage changes create new flag versions. Two workers cannot claim the same locked row. A process exit before commit releases the lock and leaves the previous database state. Actual crash recovery still requires fault-injection tests.

## Capacity and trade-offs

The native database pool allows four connections. Grouped hourly counts reduce stored data but introduce writes to the evaluation path, including contention on popular counters. Each SSE connection polls the latest durable changes every three seconds. With multiple instances, apply limits per instance, share signing trust before routing bearer requests across instances, and remeasure database load. Do not extrapolate capacity from laptop measurements. See ARCHITECTURE.md for window semantics and BENCHMARKS.md for measurement limitations.

## Launch and outage behavior

```mermaid
sequenceDiagram
    participant UI
    participant API
    participant DB as PostgreSQL
    participant Worker
    UI->>API: Submit version, stages and UTC start
    API->>DB: Lock environment and store SCHEDULED
    Worker->>DB: Claim earliest due row FOR UPDATE SKIP LOCKED
    Worker->>DB: Check role, policy and version
    alt valid
        Worker->>DB: Publish stage one and reset monitoring window atomically
    else invalid
        Worker->>DB: Cancel and record transition
    end
```

Releases.startDue polls every two seconds and picks one due plan per invocation. Overdue work survives an ordinary shutdown. Backlogs and scheduler contention can delay activation. Monitoring starts when the plan actually launches. PostgreSQL supplies window timestamps. Application clocks determine eligibility, so synchronize hosts.

Delivery.cached checks a database generation and a JVM-local CacheGate. A failed Redis read or write opens a three-second cooldown measured by monotonic time. New evaluations use PostgreSQL. After the cooldown one caller probes Redis. Authentication throttling and outbox delivery use separate paths. Under sustained failure the database must absorb extra reads. Watch flow.cache.bypass alongside read.failure and hit.

## Rollout review state

```mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> PENDING: Submit
  PENDING --> REJECTED: Separate reviewer
  PENDING --> APPROVED: Separate reviewer
  APPROVED --> DRAFT: Edit
  REJECTED --> DRAFT: Edit
  APPROVED --> SCHEDULED: Requester schedules
  SCHEDULED --> CANCELLED: Cancel or failed precondition
  SCHEDULED --> ACTIVE: Lock, revalidate, publish
  ACTIVE --> PAUSED: Pause
  PAUSED --> ACTIVE: Resume
  ACTIVE --> ROLLED_BACK: Breach or operator
  ACTIVE --> COMPLETED: Healthy final window
```

Releases.review locks the release and environment, compares the opaque token, validates the transition and changes the token. Approval alone publishes nothing. Scheduling requires a still-current flag revision and a future launch time. An expired schedule needs a replacement draft and fresh approval. Audit rows record transitions, while the release row holds only the latest comment.
