# FeatureFlow interview guide

## 30 seconds

FeatureFlow separates shipping software from deciding who gets it. A stable visitor bucket lets a team expand exposure gradually. The backend stores revisions and can restore an earlier configuration when telemetry breaches a guardrail.

## One minute

Start with the introduction. Add the example of a checkout feature in staging. A developer simulates a visitor and checks the selected variation. A release manager sets minimum evidence and error limits. Each release step writes a version and an outbox event. A later investigation can reconstruct what changed.

## Three-minute architecture and whiteboard walkthrough

Spend a minute drawing the React workspace, Spring Security, membership checks and PostgreSQL. Trace a save through an environment lock, a version check, dependency validation, a revision and an outbox insert. Explain why a failed transaction leaves none of those changes visible.

For the next minute draw the evaluator. Label project and environment IDs, draw the Redis generation key and show PostgreSQL fallback. Walk through emergency override, disabled flag, prerequisites, individual matches, ordered conditions, allocation and default. Use a 1,000 bucket threshold to illustrate a 10 percent rollout.

Finish with a release timeline. Draw window boundaries and mark samples, failures and p95. Compare insufficient and unhealthy observations. Trace a rollback to a new revision and explain how version checks stop outdated work.

## Five-minute demonstration plan

1. Open the preview and change the rollout while keeping the visitor constant.
2. Create a workspace and project. Select Development.
3. Save a boolean flag and compare saved and draft evaluations.
4. Inspect history and launch a staged rollout. Discuss the minimum sample requirement.
5. Show the automated rollback assertions in ApiTest and the current verification report. Distinguish test data from live traffic.

## Five-day study plan

1. Read the product and allocation sections. Reproduce a bucket.
2. Trace identity, tenancy, SQL and HTTP tests.
3. Draw the dependency graph and cache invalidation paths.
4. Review guardrails, experiments, networking and failure cases.
5. Rehearse the demo and answer the cross-questions without notes.


## Product basics

1. **What is a feature flag?** A named decision that changes application behavior at runtime.
2. **How does deployment differ from release?** Deployment installs code. Release exposes behavior to users.
3. **Why stage exposure?** A small cohort limits harm while measurements accumulate.
4. **What does an environment own?** Its active configuration and revision history within a project.
5. **Why separate staging from production?** Staging edits should never change production assignments.
6. **Who uses the control plane?** Operators creating and approving configuration.
7. **What does the data plane do?** It answers evaluation requests for applications.
8. **What is a variation?** A named value such as a color or boolean.
9. **What is a kill switch?** A high priority override selecting the off variation.
10. **Why remove obsolete flags?** Every branch increases test combinations and maintenance cost.

## Deterministic assignment

11. **Why avoid per-request randomness?** Visitors could switch behavior between clicks.
12. **Which fields define a cohort?** Project, environment, key, salt and visitor in Allocation.java.
13. **Why length-prefix fields?** It separates ambiguous adjacent values like ab plus c and a plus bc.
14. **Why use UTF-8?** Both languages must hash identical bytes for Unicode text.
15. **Which byte order is used?** Big endian for field lengths and the digest prefix.
16. **Why unsigned integers?** Signed conversion would disagree with JavaScript for high bit values.
17. **Why 10,000 buckets?** Each increment represents one basis point.
18. **Does 10% guarantee exactly ten of 100 people?** No. Assignment is deterministic but sample counts vary.
19. **How does expansion preserve members?** An increasing cutoff still includes every smaller bucket.
20. **What changes after salt rotation?** Visitors receive new assignments, which can disrupt an experiment.

## Targeting and algorithms

21. **What wins over individual targeting?** Overrides, disabled status and failed prerequisites.
22. **What happens when an attribute is missing?** Engine conditions return false even for negative comparisons.
23. **How are rules ordered?** The first matching rule selects the variation.
24. **How does an AND group work?** Every condition must match.
25. **Why parse version components?** Lexical comparison incorrectly ranks 1.10.0 below 1.9.0.
26. **How does the engine reject cycles?** Depth-first traversal rejects a node already on the active path.
27. **Why memoize decisions?** Shared prerequisites need only one evaluation per request.
28. **How do you find downstream impact?** Walk from a key to flags that depend on it.
29. **How could impact traversal improve?** Build reverse adjacency lists once to avoid repeated full scans.
30. **What bounds recursion?** Engine rejects dependency paths beyond 32 nodes.

## Java

31. **Why records for snapshots?** They group named data and generate accessors and equality.
32. **Are records deeply immutable?** No. Nested collections can still be modified.
33. **Why use BigDecimal for comparisons?** It preserves decimal values supplied as text.
34. **Why use System.nanoTime?** It measures elapsed intervals independently of wall clock changes.
35. **What does try-with-resources do?** It closes clients and containers on exit, including exceptions.
36. **Why reuse HttpClient?** Reuse allows connection pooling between evaluations.
37. **What does volatile provide?** Readers observe updated flags across threads, but compound changes still need coordination.
38. **Why synchronize the SDK cache?** Eviction and insertion must run together.
39. **How should an interruption be handled?** Restore the interrupt flag and stop retrying.
40. **Why inject dependencies through constructors?** Required collaborators are explicit and easy to substitute.

## Spring

41. **What starts FeatureFlow?** SpringApplication.run creates the application context and embedded server.
42. **What does RestController provide?** HTTP route handling and response serialization.
43. **What does RequestBody do?** It deserializes an HTTP body into the declared type.
44. **Where is authentication enforced?** The SecurityFilterChain validates bearer tokens before protected controllers.
45. **Why permit error dispatch?** Otherwise security may replace a useful error status with a second denial.
46. **What does Transactional provide?** Database work shares a commit or rollback boundary.
47. **What is the self-invocation trap?** Calls inside an object can bypass Spring proxy advice.
48. **What does Scheduled fixedDelay mean?** The next delay begins after the previous invocation finishes.
49. **Why use JdbcTemplate?** It supports parameterized SQL and PostgreSQL locking directly.
50. **What does Actuator health report?** Aggregate service availability including configured dependency checks.

## PostgreSQL

51. **What is a primary key?** A unique non-null identity for each row.
52. **How does a foreign key help?** It prevents references to nonexistent parent records.
53. **Why use JSONB?** Variable flag structures can share a column with database JSON operators.
54. **Why keep revision rows?** An operator can inspect previous settings and restore a known baseline.
55. **How is the latest version found?** DISTINCT ON groups by flag with versions ordered descending.
56. **What prevents duplicate membership?** A composite organization and account primary key.
57. **What is optimistic concurrency?** A submitted revision must match the latest stored revision.
58. **Why lock the environment too?** Concurrent edits could jointly introduce a dependency cycle.
59. **What is the downside of that lock?** Unrelated writes within an environment serialize.
60. **Why use migrations?** Versioned SQL makes schema changes repeatable across machines.

## Caching and events

61. **What is cache aside?** Read Redis, then load and cache a database snapshot on a miss.
62. **How does generation invalidation work?** A write changes the UUID included in subsequent read keys.
63. **Why retain a TTL?** Superseded keys must eventually release memory.
64. **Can an old reader poison the current cache?** Its write targets its earlier generation key.
65. **What if Redis reads fail?** Delivery falls back to PostgreSQL. A connection failure opens CacheGate for three seconds. One probe then checks recovery.
66. **Why still read PostgreSQL on a hit?** Visibility and generation checks require authoritative state.
67. **What is an outbox?** A database table of side effects committed with business changes.
68. **What does SKIP LOCKED achieve?** Workers bypass rows another transaction has claimed.
69. **Can messages repeat?** A crash after publication and before commit can cause redelivery.
70. **How are duplicate notifications controlled?** The event ID is the notification primary key.

## Release scenarios

71. **What starts a rollout?** Immediate launch publishes the first stage when policy permits. Reviewed drafts require a separate reviewer and an explicit schedule action. The worker checks authority and version again before publishing.
72. **Why require increasing stages?** A release should expand deliberately and use rollback for recovery.
73. **What happens if no samples arrive?** The window is insufficient and advancement is withheld.
74. **How is p95 defined?** It is the interpolated 95th percentile of observed latency.
75. **Why check consecutive breaches?** A brief spike may resolve without intervention.
76. **When does a threshold match count as healthy?** When both error rate and latency are at or below their configured limits.
77. **How do pause and rollback differ?** Pause freezes advancement. Rollback publishes the saved baseline.
78. **What happens to duplicate measurement IDs?** The database ignores repeats within a release.
79. **What if someone edits a flag during rollout?** The scheduler detects a version mismatch and cancels stale work.
80. **Why preserve the failed version?** Engineers need it for diagnosis and audit.

## Experimentation

81. **What is a hypothesis?** A testable prediction connecting a change to an outcome.
82. **What is an exposure?** An assigned visitor encountering the feature under study.
83. **Why separate conversions?** The action may occur after exposure or never occur.
84. **How is conversion rate calculated?** Divide unique converting visitors by unique exposed visitors.
85. **Why show null when nobody was exposed?** There is no denominator for estimating a rate.
86. **What is absolute lift?** Treatment rate minus control rate.
87. **What is relative lift?** Divide the absolute difference by the control rate when nonzero.
88. **What does a Wilson interval describe?** Uncertainty in a single binomial proportion.
89. **What is sample ratio mismatch?** Assignment counts differ unexpectedly from planned weights.
90. **Why avoid repeated significance checks?** Repeated opportunities to stop can inflate false positives.

## Security

91. **Why hash passwords adaptively?** Increase the cost of testing guesses as hardware improves.
92. **Why use a session lookup with JWT?** Logout can revoke a signed access token before expiration.
93. **What does refresh rotation do?** Consume the old credential and issue a new pair.
94. **What stops parallel refresh reuse?** A transaction consumes the active credential once. Detected replay revokes its family, so racing refresh calls can force another sign-in.
95. **Why hash SDK keys?** Stored digests support lookup without retaining plaintext credentials.
96. **Can a browser hide a server key?** No. A browser user can inspect downloaded code and requests.
97. **Why enforce tenant scope server side?** A caller can bypass UI restrictions and change IDs.
98. **Why use account IDs for invitations?** They bind acceptance to an existing authenticated account.
99. **What protects against SQL injection here?** Bind request data as query parameters.
100. **Why avoid logging request bodies?** They can contain credentials and visitor attributes.

## Networks and operating systems

101. **Why bind to loopback?** It limits dev services to local connections.
102. **Why map PostgreSQL to 55432?** The default host port was already occupied.
103. **What does the Vite proxy do?** It forwards relative API paths to the local Spring process.
104. **Why require HTTPS remotely?** Traffic needs confidentiality and integrity across networks.
105. **What does a timeout bound?** How long the client waits for a particular operation.
106. **Why use exponential backoff?** Immediate retries can amplify load during outages.
107. **Can timeout prove a write failed?** No. The response may have been lost after commit.
108. **What is a process?** An isolated running program with its own address space.
109. **Why can RAM exceed the JVM heap?** Threads, class metadata and native buffers use memory too.
110. **Why run heavy tests sequentially?** It reduces overlapping memory and CPU demand.

## DevOps and testing

111. **What does Maven Wrapper pin?** The Maven distribution used to build the project.
112. **Why commit the npm lockfile?** It records the dependency resolution for reproducible installs.
113. **Why use Testcontainers?** Tests exercise real database and Redis behavior in disposable services.
114. **What does an empty second migration prove?** The installed schema required no additional steps.
115. **Why use UTC?** It avoids deployment-specific time zone aliases and simplifies comparisons.
116. **What should a CI pipeline verify?** Build both applications, run tests and inspect release artifacts.
117. **Why keep secrets outside images?** Layers and registries can retain old values.
118. **Why distinguish readiness from liveness?** A dependency outage may stop traffic without requiring a restart.
119. **What makes a benchmark credible?** Document workload, hardware, duration and latency distribution.
120. **How should screenshots be verified?** Capture the running app and inspect each viewport for clipping.

## System design

121. **How would you scale reads?** Cache validated environment snapshots and measure lookup costs.
122. **How would you partition data?** Start with organization or project boundaries and monitor skew.
123. **How could you reduce polling?** Stream authenticated changes. After a disconnect, reload current state to cover missed updates.
124. **How would you handle slow consumers?** Bound queues and allow resynchronization from a snapshot.
125. **What makes an event idempotent?** Reapplying its identity produces no additional effect.
126. **What is a dead letter?** An event that exhausted its retry budget and needs review.
127. **How would you protect database fallback?** Limit concurrent loads and combine identical requests.
128. **What is a cache stampede?** Many readers reload the same expired data simultaneously.
129. **How would you enforce approval separation?** Require a different authorized reviewer for an immutable proposed version.
130. **Why start with a modular monolith?** Transactions stay local while domain responsibilities can evolve.

## Cross-questioning

131. **Can deterministic rollout guarantee fair groups?** Stable hashing alone cannot fix biased visitor identifiers.
132. **Can a cache guarantee fresh reads during outages?** Only within its consistency policy and available authority.
133. **Can a kill switch undo completed actions?** No. It changes future decisions.
134. **Does successful evaluation prove exposure?** No. The caller may never render or use the result.
135. **Does rollback restore the database schema?** FeatureFlow restores configuration only.
136. **Are all version strings supported?** Engine accepts numeric triplets and excludes prerelease suffixes.
137. **Does one interval prove a treatment wins?** No. Ended studies check sample sizes and allocation before a pooled two-proportion test with a correction for multiple comparisons.
138. **Why can a healthy average hide problems?** Rare slow requests may dominate user complaints.
139. **Why might a public evaluation be unsafe for authorization?** Clients can spoof attributes and bypass local decisions.
140. **What remains after a passing integration test?** Uncovered failure modes and production conditions still require verification.

## Presentation and HR

141. **How do you introduce this project?** Explain how a team can expose a change gradually and stop it safely.
142. **What problem did the UTC fix solve?** The database rejected a platform-specific time zone alias.
143. **How do you explain a trade-off?** State the constraint, the chosen design and its measurable downside.
144. **How would you demonstrate tenant isolation?** Sign in as an outsider and show the denied project request.
145. **What makes a useful demo failure?** Trigger a controlled threshold breach and inspect the recorded rollback.
146. **How do you discuss incomplete work?** Separate verified behavior from planned functionality.
147. **What would you improve first for production?** Review authentication, tenant isolation and operational recovery.
148. **How would you work with a designer?** Agree on accessible states for loading, empty data and failures.
149. **How would you answer a performance question?** Show reproducible measurements or explain what still needs measurement.
150. **What lesson does this project teach?** A release decision depends on reliable inputs, clear rules and recoverable history.

## Follow-up exercises

151. **Why use a circuit breaker?** A slow dependency can occupy every request thread. CacheGate skips Redis temporarily while PostgreSQL supplies decisions.
152. **How do two launch workers cooperate?** Each locks a due database row. SKIP LOCKED lets the other worker move on. The new version and state commit together.
153. **What happens after a missed launch time?** A later poll still sees the overdue plan. The worker checks the creator's authority, approval policy and saved version before activation.
154. **How does offline allocation work?** A trusted server receives rules and variations. Each SDK checks prerequisites, individual overrides, ordered rules and weighted allocation. Both hash the same length-prefixed fields. Missing or expired snapshots use the caller's default.
155. **Can a disconnected SDK respect a new kill switch immediately?** No. Use online evaluation for decisions that need fresh revocation.
156. **Does a rolled-back outbox transaction undo a sent message?** No. A receiver can see the event twice. Deduplicate using its stable ID.
157. **Why is the three-request outage median easy to misread?** Two fast database fallbacks can hide the first timeout. Report the tail and sample size too.
