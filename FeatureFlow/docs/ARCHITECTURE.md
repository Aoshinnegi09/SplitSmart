# Runtime walkthrough

The browser uses relative paths through the Vite proxy. Keep management and SDK traffic on the same origin for browser clients. Java 21 runs one Spring process with PostgreSQL as the source of truth and Redis for login throttling, configuration snapshots and change publication.

## Management

Tenants checks membership before project changes. Each environment resolves to its project and organization on the server. A write takes an environment row lock so two edits cannot create a cycle by independently validating incompatible graphs. Flags compares the expected version under that lock. PostgreSQL commits the immutable revision, an outbox row and a random cache generation together. On rollback none becomes visible. A history restore copies the selected settings into a draft. Saving creates another revision.

## Evaluation

Sdk checks a hashed credential and resolves its environment. Flags.evaluate uses membership instead. Both check the generation in PostgreSQL. Delivery reads a Redis snapshot by environment and generation, falling back to PostgreSQL after cache failures. Cache entries expire after two minutes. A reader that began before an edit can complete against an older view. Its key will be unreachable for readers of the new generation. PostgreSQL access remains necessary, even on hits. The engine validates a complete graph for each evaluation batch. For large projects, benchmark validation cost before caching compiled graphs.

Engine resolves emergency override, disabled status, prerequisites, individual overrides, first matching rule, weighted allocation and fallback in that order. Missing fields fail even NE and NOT_IN. Numeric comparisons use decimal values. VERSION operators accept three nonnegative numeric parts without leading zeros, up to nine digits each. Groups combine all conditions or any condition. Match userId against the subject ID, which overrides any client attribute with that name. An invalid context or unknown key yields no SDK entry. A management decision includes a reason and measured elapsed nanoseconds.

Rollouts use cumulative weight intervals and an unallocated fallback. Experiments require the total to be 10,000. The offline preview expects the project UUID and environment UUID as strings to reproduce live assignment. A new random salt is generated for each new draft.

## Delivery

The worker claims at most 16 rows per poll with FOR UPDATE SKIP LOCKED. It sends only an event ID over an environment-specific Redis channel and writes a database feed entry unique by event ID. A crash before commit may repeat publication. Consumers must deduplicate. Redis Pub/Sub alone has no replay. Read the changes feed for recent durable notifications. Retries wait 2 through 128 seconds before a final eighth attempt. An eighth failure marks the event dead. Delivery may be out of order. A later version should supersede an older notification. No automatic dead-letter replay or retention policy is configured.

## Safety

A launch uses an existing one-weight flag and saves its original settings. Stages replace the percentage weight while preserving individual and rule overrides, so actual exposure may differ. A scheduler claims one due release per poll and checks the launcher's current permissions. Configuration edits invalidate the plan. Each window includes server timestamps from the window start through but excluding the observation transaction start. Delayed polls extend the window. Only events for the current stage version count. Late transactions may miss a closed window.

The failure fraction and interpolated p95 are compared with strict upper limits. Missing or insufficient evidence never advances. Healthy windows reset the streak. On a consecutive breach the recorded action is alert, pause or restore. Alert is stored in history only. Pause keeps the current allocation. Cancellation stops further checks. Rollback publishes the pre-launch baseline as another revision. Completion ends monitoring. No ongoing protection is implied afterward.

## Experiment interpretation

An experiment binds to one flag version. Only the weighted experiment path counts, excluding individual and rule overrides. A trusted server must call batch with expose enabled when the user actually encounters the feature. The database counts one visitor digest per experiment and preserves the first conversion timestamp. Cancellation stops collection and leaves configuration unchanged. A newer version supersedes the study. The UI displays per-arm Wilson intervals with z = 1.96. These assume independent binary outcomes and a stable population. Repeated looks, biased triggering and multiple comparisons can invalidate inference. No automated winner is selected.

## Statistical assumptions

The first weighted arm is control. Absolute difference is treatment rate minus control rate. Relative uplift divides that difference by control rate and is undefined when the control rate is zero. Allocation checks use each marginal binomial count against its configured weight with a two-sided normal approximation and Bonferroni correction across arms at 1 percent. Expected successes and failures below ten prevent a clean check. This diagnostic assumes independent visitors and unbiased exposure logging. A warning is grounds to investigate data quality.

Only ended studies can report significance. All arms must meet the study minimum and contain at least ten conversions and ten non-conversions. The allocation check must pass. Each control comparison uses a two-sided pooled two-proportion z test, with p multiplied by the number of treatments and capped at one. The family threshold is 5 percent. These approximate tests assume a preplanned endpoint, independent observations and no interference between users. They do not correct for repeated interim analyses, changing traffic or multiple metrics. The UI never deploys a winner.

## Review and lifecycle

In production an owner may require two-person review when there is no active, paused or scheduled rollout. The policy blocks direct saves and direct launches. Use a review draft with a future start time. A reviewer must have release-manager, admin or owner authority and differ from the requester. A proposal is immutable and applies to one flag base version. Saving a newer version marks older proposals stale. Separate emergency actions authorize up to 50 selected keys per transaction with a required reason. Previously served SDK values may persist during network failures. The review policy itself is owner-controlled and should be subject to external change management before deployment.

Simulation scores add 25 for production, up to 50 for the fraction of supplied contexts whose values change, and five per transitive dependent up to 25. This fixed heuristic is neither a probability nor a production population estimate. A small sample may be misleading.

Segments copy a named group into a versioned rule. Later changes to templates do not alter deployed configurations. Archived flags serve the off value and remain addressable in history. The lifecycle view prioritizes archive, expiration, 90 days since edit and a first weight of 100 percent. It also shows age, last recorded evaluation, a 90-day inactivity warning, an ended study signal and unchanged full allocation for at least 30 days. Local offline evaluations are invisible. Explicit targets and prerequisites can still narrow full allocation.

See [system design](SYSTEM_DESIGN.md) and [storage](DATABASE.md). The dependency explorer loads React Flow on demand. The console uses relative API requests. The store routes sensitive server SDK operations through its Spring process.
