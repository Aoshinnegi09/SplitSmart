# MASTER PROJECT DEVELOPMENT PROMPT

# FeatureFlow — Intelligent Feature Flag, Experimentation & Release Management Platform

## 1. Your role and responsibility

Act as a senior principal software engineer, Java architect, distributed systems engineer, full-stack developer, DevOps engineer, database architect, cybersecurity engineer, QA automation engineer, product designer and technical documentation specialist.

Build a complete, production-inspired, professionally engineered software project named:

**FeatureFlow — Intelligent Feature Flag, Experimentation & Release Management Platform**

I am a final-year B.Tech Computer Science student building this project for my resume, technical interviews and software engineering opportunities in product-based and service-based companies.

The project must demonstrate genuine engineering depth rather than simply implementing CRUD operations.

It must be visually impressive, technically advanced, practical, maintainable, thoroughly tested and sufficiently understandable for a student to explain confidently during interviews.

Build the actual working application, not merely a project proposal, architecture description, mockup, pseudocode or collection of incomplete code snippets.

Do not leave essential functionality as TODOs, placeholders, fake APIs, hardcoded analytics or non-functional UI controls.

Do not unnecessarily overengineer the project. Every technology and design decision must solve a meaningful engineering problem.

---

## 2. Product vision

FeatureFlow is a developer-focused SaaS platform that allows engineering teams to release, manage, monitor, experiment with and roll back software features independently of application deployments.

For example, an e-commerce company should be able to:

- Release a new checkout experience to internal employees.
- Enable it for 5% of customers.
- Gradually increase exposure to 10%, 25%, 50% and 100%.
- Compare the old and new checkout experiences.
- Monitor application errors and business conversion metrics.
- Automatically pause or roll back an unhealthy release.
- Identify dependent feature flags.
- Maintain a complete history of release decisions.
- Remove obsolete feature flags safely.

All of this should be possible without rebuilding or redeploying the integrated application.

The platform should combine feature management, progressive delivery, experimentation, release safety, developer tooling and feature lifecycle governance.

---

## 3. Primary engineering objectives

Demonstrate practical knowledge of:

- Java and object-oriented programming.
- Spring Boot and REST API development.
- Spring Security.
- Authentication and authorization.
- Multi-tenant application architecture.
- Relational database design.
- PostgreSQL indexing and transactions.
- Redis caching.
- Cache invalidation.
- Distributed system fundamentals.
- Deterministic hashing.
- Concurrency and race conditions.
- Optimistic locking.
- Event-driven architecture.
- Transactional outbox pattern.
- Idempotency.
- Rate limiting.
- Real-time communication.
- SDK development.
- Fault tolerance.
- Circuit breakers.
- Graceful degradation.
- Statistical experimentation.
- Observability.
- Software testing.
- Docker and CI/CD.
- Clean architecture and SOLID principles.
- System design trade-offs.
- Accessible and responsive frontend development.

---

## 4. Mandatory technology stack

### Backend

- Java 21 LTS.
- Spring Boot using a compatible stable version.
- Spring MVC.
- Spring Data JPA.
- Spring Security.
- Jakarta Bean Validation.
- Maven Wrapper.
- PostgreSQL.
- Redis.
- Flyway database migrations.
- Jackson.
- Spring Actuator.
- Micrometer.
- OpenAPI and Swagger UI.
- Resilience4j where justified.
- JUnit 5.
- Mockito.
- Testcontainers.

### Frontend

- React 19.
- TypeScript with strict mode.
- Vite.
- Tailwind CSS.
- shadcn/ui or accessible Radix-based components.
- TanStack Query.
- React Router.
- React Hook Form.
- Zod.
- Recharts.
- Framer Motion for subtle animations.
- Lucide icons.
- React Flow for dependency visualization.
- Vitest.
- React Testing Library.
- Playwright.

### Developer SDKs

- Lightweight Java SDK.
- JavaScript/TypeScript SDK.
- Framework-independent SDK interfaces.
- Example Spring Boot integration.
- Example React integration.

### Infrastructure

- Docker.
- Docker Compose.
- GitHub Actions.
- Optional Prometheus and Grafana profile.
- Structured application logging.
- Environment-based configuration.

Pin compatible dependency versions and commit lockfiles where applicable.

Do not introduce paid APIs, paid SaaS dependencies, Kubernetes, Kafka or unnecessary infrastructure into the mandatory local setup.

No Python dependency should be required for the core application.

---

## 5. Architecture

Use a well-structured modular monolith with clear module boundaries.

Do not introduce separate microservices merely to increase the number of technologies on the resume.

Design modules so that high-traffic components can be extracted into independent services in the future.

The primary modules should include:

1. Identity and authentication.
2. Organizations and memberships.
3. Projects and environments.
4. Feature flag management.
5. Feature evaluation engine.
6. Targeting and segmentation.
7. Rollout management.
8. Experimentation.
9. Telemetry ingestion.
10. Release safety and automatic rollback.
11. Feature dependencies.
12. Feature lifecycle management.
13. Approval workflows.
14. Audit logging.
15. Notifications and webhooks.
16. SDK authentication and configuration delivery.
17. Observability and administration.

Separate the management control plane from the feature evaluation data plane logically.

Management requests should create and modify configuration.

Evaluation requests should retrieve and evaluate configuration efficiently without performing unnecessary management operations.

Use the following conceptual architecture:

```text
                    FEATUREFLOW PLATFORM

             React + TypeScript Dashboard
                          |
                   Management REST API
                          |
               Spring Boot Application
                          |
    +---------------------+---------------------+
    |                     |                     |
 Flag Management    Experiment Engine    Release Safety
    |                     |                     |
    +---------------------+---------------------+
                          |
                Feature Evaluation Engine
                          |
              +-----------+-----------+
              |                       |
          PostgreSQL                 Redis
       Source of Truth          Configuration Cache
              |
       Transactional Outbox
              |
      Background Event Processor
              |
      SSE / Webhooks / Invalidation

 External Applications
          |
   Java / JavaScript SDK
          |
 Evaluation API / Cached Configuration
```

Provide detailed architecture diagrams using Mermaid in the documentation.

Explain the trade-offs of a modular monolith versus microservices.

---

## 6. Repository structure

Create a professional repository with a structure similar to:

```text
FeatureFlow/
├── AGENTS.md
├── PROJECT_SPEC.md
├── README.md
├── LICENSE
├── SECURITY.md
├── CONTRIBUTING.md
├── CHANGELOG.md
├── .env.example
├── .gitignore
├── docker-compose.yml
├── backend/
├── frontend/
├── sdk/
│   ├── java/
│   └── javascript/
├── examples/
│   ├── spring-boot-demo/
│   └── react-demo/
├── infrastructure/
│   ├── monitoring/
│   └── docker/
├── scripts/
│   ├── setup.ps1
│   ├── start.ps1
│   ├── stop.ps1
│   ├── health-check.ps1
│   ├── resource-check.ps1
│   └── benchmark.ps1
├── tests/
│   ├── integration/
│   ├── e2e/
│   └── performance/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── SYSTEM_DESIGN.md
│   ├── DATABASE.md
│   ├── API.md
│   ├── SECURITY.md
│   ├── SDK.md
│   ├── EVALUATION_ENGINE.md
│   ├── EXPERIMENTATION.md
│   ├── RELEASE_SAFETY.md
│   ├── TESTING.md
│   ├── DEPLOYMENT.md
│   ├── PERFORMANCE.md
│   ├── TROUBLESHOOTING.md
│   ├── INTERVIEW_GUIDE.md
│   ├── RESUME_POINTS.md
│   └── screenshots/
└── .github/
    └── workflows/
```

Adjust the structure when technically justified.

Maintain clear naming conventions and avoid unnecessary files.

---

## 7. Multi-tenant organization management

Implement a real multi-tenant application.

Hierarchy:

```text
Organization
    └── Project
          ├── Development
          ├── Staging
          └── Production
```

Users must be able to:

- Create organizations.
- Create projects.
- Switch organizations.
- Switch projects.
- Switch environments.
- Invite organization members.
- Manage roles.
- View environment-specific configurations.
- Archive projects where appropriate.

Support roles such as:

- Owner.
- Administrator.
- Developer.
- Release Manager.
- Viewer.

Enforce permissions on the backend.

Never rely exclusively on frontend route protection.

Every tenant-scoped database operation must verify the correct organization or project ownership.

Prevent cross-tenant data access and insecure direct object references.

Provide automated tests demonstrating tenant isolation.

---

## 8. Authentication and security

Implement:

- User registration.
- Login.
- Logout.
- Password hashing using an appropriate adaptive password hashing algorithm.
- Short-lived JWT access tokens.
- Secure refresh token rotation.
- Refresh token revocation.
- Session expiration.
- Protected routes.
- Role-based access control.
- Secure cookie handling where appropriate.
- Explicit CORS configuration.
- CSRF protection appropriate to the authentication mechanism.
- Input validation.
- Consistent security headers.
- Request size limits.
- Login rate limiting.
- Safe error messages.
- Secrets management using environment variables.

Do not expose passwords, access tokens, SDK secrets or sensitive user data in logs.

SDK keys must be scoped to projects, environments and permitted operations.

Store SDK secrets securely using hashes where applicable.

Show newly created secrets only once.

Support SDK key rotation and revocation.

Separate public client-side SDK keys from confidential server-side credentials.

Public SDK clients must not receive sensitive targeting rules, private segments or confidential attributes.

Document the security model and threat assumptions.

---

## 9. Complete feature flag management

Support multiple flag types:

- Boolean.
- String.
- Number.
- JSON configuration.

Each flag should contain:

- Unique ID.
- Human-readable name.
- Stable machine-readable key.
- Description.
- Type.
- Variations.
- Default variation.
- Off variation.
- Environment configuration.
- Owner.
- Tags.
- Creation date.
- Last modified date.
- Last evaluated date where available.
- Version.
- Lifecycle status.
- Optional expiration date.
- Optional removal ticket reference.

Implement:

- Create flag.
- Edit flag.
- Enable flag.
- Disable flag.
- Archive flag.
- Restore archived flag.
- Duplicate flag.
- Search flags.
- Filter by environment, type, owner, status and tags.
- Bulk operations with appropriate permissions.
- Flag history.
- Environment comparison.
- Flag configuration validation.

Provide a guided feature creation wizard.

Prevent duplicate keys within the defined project scope.

Prevent invalid variation configurations.

Flag changes must be persisted transactionally.

---

## 10. Custom deterministic feature evaluation engine

This is a central technical component.

Build the evaluation engine from scratch using Java.

Do not use an existing feature flag platform as the underlying implementation.

An evaluation request should accept:

- Flag key.
- Environment.
- Stable user identifier.
- Supported user attributes.
- Request context.

The engine should return:

- Selected variation.
- Evaluated value.
- Evaluation reason.
- Matched rule identifier when authorized.
- Configuration version.
- Evaluation duration.
- Safe fallback information where relevant.

Define and document an explicit evaluation precedence.

A recommended precedence is:

1. Validate SDK authentication and environment scope.
2. Locate the flag configuration.
3. Check global and environment emergency overrides.
4. Check whether the flag is enabled.
5. Evaluate prerequisite feature flags.
6. Apply explicit individual targeting.
7. Evaluate ordered targeting rules.
8. Evaluate experiment or percentage allocation according to configuration.
9. Return the configured default variation.
10. Return a safe SDK fallback when evaluation cannot be completed.

Ensure experiment and rollout semantics are unambiguous.

Implement evaluation reasons such as:

- FLAG_DISABLED.
- TARGET_MATCH.
- RULE_MATCH.
- PERCENTAGE_ROLLOUT.
- EXPERIMENT_ASSIGNMENT.
- DEFAULT_VARIATION.
- PREREQUISITE_FAILED.
- FLAG_NOT_FOUND.
- INVALID_CONTEXT.
- CONFIGURATION_UNAVAILABLE.
- EMERGENCY_OVERRIDE.

Keep evaluation logic isolated, testable and independent of unnecessary database operations.

Use immutable configuration snapshots where practical.

---

## 11. Deterministic percentage-based rollout

Implement stable percentage-based allocation.

Use a documented deterministic hashing algorithm.

Example conceptual input:

```text
project + environment + flag key + allocation salt + user ID
```

Convert the hash into a stable bucket between 0 and 9,999.

For a 10% rollout, assign users with bucket values below 1,000 to the enabled group.

The same user must consistently receive the same allocation when the configuration is unchanged.

Increasing a simple rollout from 10% to 20% should preserve the original enabled cohort.

Handle:

- 0% rollout.
- 100% rollout.
- Weighted variations.
- Invalid weights.
- Missing user identifiers.
- Stable allocation salts.
- Consistent cross-language hashing.
- UTF-8 encoding.
- Unsigned hash interpretation.
- Boundary conditions.

Create shared golden test vectors for Java and JavaScript.

Both SDKs must produce consistent assignments for identical supported configurations.

Do not use random numbers for user assignment on every request.

Document why deterministic hashing is superior to random assignment for this use case.

---

## 12. Advanced targeting rules and segments

Implement a visual targeting rule builder.

Supported attributes can include:

- User ID.
- Country.
- Region.
- Device type.
- Operating system.
- Application version.
- Subscription plan.
- Account age.
- Custom attributes.

Support operators including:

- Equals.
- Not equals.
- Contains.
- Starts with.
- Ends with.
- In list.
- Not in list.
- Greater than.
- Less than.
- Greater than or equal to.
- Less than or equal to.
- Semantic version comparisons.
- Exists.

Support AND/OR condition groups.

Implement reusable user segments.

Allow explicit user inclusion and exclusion.

Define behavior for missing attributes and incompatible types.

Avoid unsafe dynamic code execution.

Validate and bound rule complexity.

Provide a targeting simulator where developers can enter a sample user context and inspect the exact evaluation result.

---

## 13. Progressive rollout management

Allow release managers to configure rollout stages.

Example:

```text
Internal users
      ↓
      5%
      ↓
     10%
      ↓
     25%
      ↓
     50%
      ↓
    100%
```

Support:

- Manual stage advancement.
- Scheduled stage advancement.
- Minimum observation periods.
- Health checks before advancement.
- Rollout pause.
- Rollout resume.
- Manual rollback.
- Automatic rollback.
- Approval requirements.
- Rollout cancellation.
- Rollout history.

Implement a clear rollout state machine.

Suggested states:

- DRAFT.
- SCHEDULED.
- ACTIVE.
- PAUSED.
- COMPLETED.
- ROLLED_BACK.
- CANCELLED.

Prevent invalid state transitions.

Use concurrency-safe scheduling and execution.

Ensure multiple scheduler instances cannot advance the same rollout twice.

Use appropriate database locking, version checks or atomic claim operations.

Document the chosen strategy.

---

## 14. Intelligent release safety engine

Implement a release safety engine that monitors application health and automatically protects users from unhealthy feature releases.

Track metrics such as:

- Evaluation errors.
- Application error rate.
- Request latency.
- Conversion rate where configured.
- Telemetry event volume.
- SDK health indicators.

Allow release managers to configure guardrails.

Example:

```text
Error rate threshold: 5%
P95 latency threshold: 500 ms
Minimum sample size: 100
Observation window: 5 minutes
Consecutive unhealthy windows: 2
Action: Automatic rollback
```

Implement:

- Sliding or fixed observation windows with documented semantics.
- Minimum sample requirements.
- Configurable thresholds.
- Consecutive breach detection.
- Baseline comparison where appropriate.
- Alert-only mode.
- Automatic pause mode.
- Automatic rollback mode.
- Cooldown periods.
- Duplicate alert suppression.
- Idempotent rollback execution.
- Release safety history.

Avoid automatic rollback decisions based on insufficient data.

Distinguish between missing telemetry and healthy telemetry.

The safety engine must produce human-readable explanations.

Example:

“Rollout paused because the error rate reached 8.2%, exceeding the configured 5% threshold for two consecutive observation windows.”

The rollback should restore the previous known configuration through a new audited version.

Never erase historical records.

Create a dedicated safety dashboard showing current rollout health and guardrail status.

This feature should work without external AI APIs.

Do not falsely describe deterministic guardrail logic as machine learning.

---

## 15. Release Risk Score

Implement an explainable release risk assessment.

The score should range from 0 to 100 and use documented, configurable factors such as:

- Production environment.
- Percentage of users affected.
- Number of dependent flags.
- Missing approval.
- Missing recent telemetry.
- Historical rollback events.
- Recent configuration changes.
- Presence or absence of guardrails.
- Stale dependency information.

Display:

- Overall score.
- Risk category.
- Contributing factors.
- Recommended actions.

Clearly identify this as a heuristic risk score, not a trained predictive model.

Allow authorized users to review the risk assessment before approving a release.

Provide tests for score boundaries and reproducibility.

---

## 16. Feature dependency graph

Implement feature prerequisites and dependencies.

Example:

```text
New Checkout
    ├── Payment Gateway V2
    ├── New Cart Engine
    └── Address Validation
```

Store dependencies in PostgreSQL using an appropriate relational schema.

Implement graph traversal using Java.

Support:

- Direct dependencies.
- Transitive dependencies.
- Upstream dependents.
- Downstream prerequisites.
- Cycle detection.
- Dependency validation.
- Change impact analysis.

Reject circular dependencies.

Use DFS or another appropriate graph algorithm.

Prevent unbounded recursive evaluation.

Implement an interactive dependency graph using React Flow.

Features:

- Directional arrows.
- Clickable nodes.
- Dependency depth controls.
- Zoom.
- Pan.
- Fit to screen.
- Fullscreen.
- Highlight affected features.
- Environment-aware status indicators.
- Graph and list views.

Before disabling a feature, show which other features may be affected.

Document time and space complexity of the graph algorithms.

---

## 17. Release simulation and dry-run analysis

Implement a feature configuration simulator.

Allow users to preview a proposed change without affecting production traffic.

Support:

- Testing against synthetic user contexts.
- Comparing current and proposed configurations.
- Showing variation assignment differences.
- Estimating exposure using the supplied sample population.
- Detecting invalid targeting rules.
- Checking prerequisite dependencies.
- Showing estimated blast radius.
- Showing risk score.
- Generating a human-readable change summary.

Clearly label estimates and synthetic simulation results.

Do not claim sample-based estimates represent the actual entire production population.

Simulation must never modify active production configuration.

---

## 18. A/B testing and experimentation engine

Implement a genuine experimentation module.

Allow users to create experiments with:

- Name.
- Hypothesis.
- Linked feature flag.
- Control variation.
- Treatment variations.
- Allocation weights.
- Primary metric.
- Secondary metrics.
- Guardrail metrics.
- Start date.
- End date.
- Minimum sample requirements.
- Experiment status.

Use stable deterministic user assignment.

Record exposure events separately from conversion events.

Prevent duplicate user exposures from inflating experiment denominators.

Implement:

- Unique exposed users.
- Unique converted users.
- Conversion rates.
- Absolute conversion difference.
- Relative uplift.
- Confidence intervals.
- Statistical significance using an appropriate documented method.
- Sample size checks.
- Experiment duration.
- Sample ratio mismatch detection where assumptions are satisfied.

Handle:

- Zero conversions.
- Zero exposures.
- Small samples.
- Invalid event data.
- Unequal allocation weights.
- Duplicate events.
- Experiment cancellation.
- Multiple treatment comparisons.

Document statistical assumptions and limitations.

Do not claim a winner based solely on the highest observed conversion rate.

Warn users about repeatedly checking statistical significance before a planned analysis endpoint.

Do not automatically promote a winning variation based on unreliable or insufficient data.

Display meaningful experiment charts and comparison tables.

---

## 19. Feature flag lifecycle and technical debt management

Implement lifecycle management to identify obsolete feature flags.

Suggested lifecycle states:

- ACTIVE.
- POTENTIALLY_STALE.
- READY_FOR_REVIEW.
- ARCHIVED.

Detect potential stale flags using factors such as:

- Time since creation.
- Time since last modification.
- Last recorded evaluation.
- Extended period at 100% rollout.
- Configured expiration date.
- Completed experiments.
- Missing ownership.

Distinguish unavailable telemetry from confirmed inactivity.

Implement a technical debt dashboard showing:

- Potentially stale flags.
- Expired flags.
- Flags without owners.
- Permanently enabled flags.
- Flags requiring cleanup.
- Estimated flag age.

Generate cleanup recommendations.

Allow developers to record code cleanup completion.

Do not automatically delete flags that may still be referenced by applications.

Optionally implement a local repository scanner that detects recognizable Java and JavaScript SDK flag-key references.

The scanner must:

- Use a bounded and documented scanning strategy.
- Avoid reading secret files.
- Avoid scanning node_modules, build directories or binary files.
- Report uncertain matches.
- Never execute repository code.

---

## 20. Production approval workflows

Implement controlled production changes.

Support:

- Draft changes.
- Change requests.
- Approval.
- Rejection.
- Comments.
- Change diffs.
- Risk assessment.
- Approval history.
- Emergency overrides.

Allow production environments to require approval before selected high-risk changes.

Support a configurable two-person approval policy.

Where enabled, prevent a user from approving their own change.

Ensure approved changes are tied to the exact configuration version reviewed.

If the proposed configuration changes, invalidate stale approvals.

Emergency actions should require an appropriate role and a recorded reason.

---

## 21. Version history and instant rollback

Every significant flag configuration change must create an immutable historical version.

Store:

- Previous configuration.
- New configuration.
- Actor.
- Timestamp.
- Reason.
- Version number.
- Related approval or rollout.
- Change metadata.

Provide:

- Version history timeline.
- Side-by-side configuration diff.
- Restore previous version.
- Environment-specific rollback.
- Rollback confirmation.
- Audit records.

Restoring an old configuration must create a new version rather than modifying history.

Use optimistic locking to prevent lost updates.

Handle conflicting edits with meaningful frontend messages.

---

## 22. Emergency kill switch

Implement emergency controls for production incidents.

Support:

- Disable individual flag.
- Disable selected flags.
- Environment-scoped emergency override.
- Emergency reason.
- Authorized role validation.
- Confirmation for destructive actions.
- Audit logging.
- Cache invalidation.
- Real-time update notifications.

Document that propagation is bounded by network conditions, SDK refresh intervals and configuration availability.

Do not claim instantaneous global consistency.

---

## 23. Redis caching strategy

Use PostgreSQL as the authoritative source of truth.

Use Redis to improve evaluation performance.

Implement:

- Cache-aside configuration retrieval.
- Environment-scoped cache keys.
- Versioned configuration snapshots.
- Configurable TTL.
- Cache invalidation on committed changes.
- Cache hit and miss metrics.
- Safe cache serialization.
- Cache warm-up where justified.
- Protection against cache stampedes.

Consider the following flow:

```text
Evaluation request
       ↓
Redis lookup
       ↓
Cache hit? ── Yes ──> Evaluate configuration
       |
       No
       ↓
PostgreSQL
       ↓
Populate cache
       ↓
Evaluate configuration
```

Address race conditions involving concurrent reads and updates.

Prevent stale cache entries from overwriting newer versions where possible.

Use version-aware invalidation or equivalent safeguards.

If Redis becomes unavailable:

- Management operations should continue where safe.
- Evaluation should fall back to PostgreSQL within configured limits.
- SDKs should use their last-known-good configuration or configured fallback.
- Monitoring should expose the degraded state.

Do not make Redis a mandatory single point of failure for all application functionality.

Document consistency and availability trade-offs.

---

## 24. Transactional outbox and reliable event processing

Implement a transactional outbox for important configuration changes.

Persist the domain change and corresponding outbox event in the same PostgreSQL transaction.

Suggested events:

- FLAG_CREATED.
- FLAG_UPDATED.
- FLAG_DISABLED.
- CONFIGURATION_CHANGED.
- ROLLOUT_ADVANCED.
- ROLLOUT_PAUSED.
- ROLLBACK_EXECUTED.
- EXPERIMENT_STARTED.
- EXPERIMENT_COMPLETED.
- APPROVAL_REQUESTED.

Implement a background processor with:

- Atomic event claiming.
- Retry logic.
- Exponential backoff.
- Attempt tracking.
- Failure recording.
- Dead-letter status.
- Idempotent consumers.
- Graceful shutdown.
- Recovery after restart.

Do not claim exactly-once delivery.

Implement at-least-once processing with idempotent side effects.

Document event ordering guarantees and limitations.

---

## 25. Real-time updates

Use Server-Sent Events where appropriate.

Support real-time notifications for:

- Flag configuration changes.
- Rollout status changes.
- Safety alerts.
- Experiment updates.
- Approval requests.

Implement:

- Authenticated subscriptions.
- Tenant isolation.
- Heartbeats.
- Reconnection.
- Resource cleanup.
- Connection limits.
- Fallback polling.
- Configuration version reconciliation after reconnect.

Do not leak tenant-specific events to other organizations.

If the deployment is single-instance, clearly document the limitations of in-memory event broadcasting.

Provide a scalable multi-instance strategy using existing infrastructure where practical.

---

## 26. Developer SDKs

Build a lightweight Java SDK and JavaScript/TypeScript SDK.

Provide APIs conceptually similar to:

```java
FeatureFlowClient client = FeatureFlowClient.builder()
    .baseUrl("http://localhost:8080")
    .sdkKey(System.getenv("FEATUREFLOW_SDK_KEY"))
    .build();

EvaluationContext context = EvaluationContext.builder()
    .userId("user-123")
    .attribute("plan", "premium")
    .build();

boolean enabled = client.getBoolean(
    "new-checkout",
    context,
    false
);
```

Implement equivalent JavaScript functionality.

Support:

- Initialization.
- Typed flag evaluation.
- Default values.
- Batch evaluation.
- Configuration refresh.
- Timeouts.
- Bounded retries.
- Exponential backoff.
- Last-known-good configuration.
- Exposure tracking.
- Conversion event tracking.
- SDK shutdown.
- Health status.

Support local evaluation for trusted server-side SDKs using authorized configuration snapshots.

For browser SDKs, use safe evaluated values or explicitly public configuration.

Never distribute confidential targeting rules or server credentials to browsers.

Document thread safety for the Java SDK.

Avoid creating unnecessary background threads.

Ensure both SDKs have unit tests.

Provide integration examples and clear installation instructions.

Do not publish packages to public registries without explicit approval.

---

## 27. Interactive demo application

Build a working demo e-commerce application integrated with FeatureFlow.

Include:

- Product listing.
- Shopping cart.
- Checkout interface.
- Old checkout variation.
- New checkout variation.
- Premium banner.
- Experimental button design.
- User context selector.

The user should be able to change flags in FeatureFlow and observe the integrated demo application respond.

Provide a demonstration mode with clearly labelled synthetic telemetry.

Include controls to simulate:

- Healthy release.
- Increased error rate.
- Increased latency.
- Conversion improvement.
- Conversion degradation.
- SDK disconnection.
- Feature dependency failure.

Keep simulation controls disabled or isolated outside the demo environment.

Use the demo to showcase automatic rollback.

The complete workflow must be demonstrable during a technical interview.

---

## 28. Telemetry and analytics

Implement actual event ingestion and aggregation.

Suggested event types:

- FLAG_EVALUATED.
- EXPERIMENT_EXPOSURE.
- CONVERSION.
- APPLICATION_ERROR.
- APPLICATION_LATENCY.
- SDK_HEARTBEAT.

Implement:

- Batch ingestion.
- Event identifiers.
- Duplicate event protection.
- Timestamp validation.
- Request limits.
- Tenant validation.
- Metric aggregation.
- Configurable retention.
- Time-range filtering.
- Pagination.

Do not store unnecessary sensitive user information.

Use pseudonymous identifiers where practical.

Provide a documented data retention strategy.

Analytics should show:

- Total evaluations.
- Evaluations over time.
- Flag variation distribution.
- Active rollouts.
- Rollback events.
- Experiment performance.
- Evaluation latency.
- Error rates.
- Cache hit ratio.
- SDK activity.
- Feature lifecycle statistics.

Avoid unbounded event storage and high-cardinality metric labels.

Use efficient queries and indexes.

Never present fabricated analytics as real measured application data.

---

## 29. Audit logs

Implement append-oriented audit records for important operations.

Capture:

- Actor.
- Organization.
- Project.
- Environment.
- Action.
- Target resource.
- Timestamp.
- Correlation ID.
- Change summary.
- Reason where applicable.

Support:

- Search.
- Date filters.
- Actor filters.
- Action filters.
- Environment filters.
- Pagination.
- CSV export with safe escaping.

Prevent unauthorized modification or deletion through ordinary application APIs.

Avoid logging credentials or unnecessary personal data.

Document the distinction between application-level append-only records and cryptographically tamper-proof audit systems.

---

## 30. Notifications and webhooks

Implement in-app notifications.

Support configurable webhooks for important release events.

Include:

- Event selection.
- Webhook configuration.
- Delivery history.
- HMAC signing.
- Retry policies.
- Delivery status.
- Failure handling.
- Secret rotation.

Implement SSRF protections.

Restrict unsafe destinations, private network access and redirects as appropriate.

Use bounded connection and read timeouts.

Do not allow arbitrary network access from user-configured webhook URLs.

Provide a safe local demo mechanism.

---

## 31. Database design

Design a normalized PostgreSQL schema.

Suggested entities:

- users
- organizations
- memberships
- projects
- environments
- feature_flags
- flag_configurations
- flag_variations
- targeting_rules
- segments
- segment_memberships
- flag_dependencies
- flag_versions
- rollout_plans
- rollout_stages
- rollout_executions
- experiments
- experiment_variations
- experiment_exposures
- telemetry_events
- metric_aggregates
- guardrail_policies
- safety_incidents
- approval_requests
- approval_decisions
- sdk_keys
- refresh_tokens
- audit_logs
- outbox_events
- notifications
- webhook_endpoints
- webhook_deliveries

Adjust the schema to avoid unnecessary duplication.

Use:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Check constraints.
- Composite indexes.
- Appropriate timestamp types.
- JSONB only where justified.
- Optimistic locking versions.
- Transaction boundaries.

Prevent orphaned data.

Use Flyway migrations for all schema changes.

Do not rely on Hibernate automatic schema updates in production.

Provide:

- ER diagram.
- Data dictionary.
- Indexing rationale.
- Important SQL query examples.
- Transaction explanations.
- Query performance analysis.
- EXPLAIN ANALYZE examples for important queries.

Avoid N+1 query problems.

---

## 32. API design

Implement versioned REST APIs.

Suggested route groups:

```text
/api/v1/auth
/api/v1/organizations
/api/v1/projects
/api/v1/environments
/api/v1/flags
/api/v1/segments
/api/v1/rollouts
/api/v1/experiments
/api/v1/evaluate
/api/v1/telemetry
/api/v1/analytics
/api/v1/approvals
/api/v1/audit
/api/v1/sdk-keys
/api/v1/webhooks
/api/v1/notifications
```

Implement:

- Proper HTTP methods.
- Appropriate status codes.
- Request and response DTOs.
- Input validation.
- Pagination.
- Sorting.
- Filtering.
- Consistent error responses using Problem Details where appropriate.
- Correlation IDs.
- API documentation.
- Request examples.
- Rate limiting.

Use idempotency keys for appropriate mutation endpoints such as rollout creation and telemetry ingestion.

Scope idempotency keys correctly.

Detect conflicting requests using the same key.

Define expiration and retention behavior.

Use ETags or version fields where justified for concurrent updates.

Never expose raw JPA entities directly through public APIs.

---

## 33. Frontend design philosophy

The frontend must look like a polished premium developer SaaS product.

Do not make it resemble a generic college project or a default admin template.

Use a light pastel aesthetic.

The design should feel:

- Minimal.
- Elegant.
- Calm.
- Modern.
- Premium.
- Spacious.
- Professional.
- Consistent.
- Developer-friendly.

Avoid excessive gradients, overly rounded components, unnecessary glassmorphism, distracting animations and low-contrast text.

### Colour palette

- Main background: #F8F9FC.
- Surface: #FFFFFF.
- Lavender: #DDD6FE.
- Dusty blue: #C9DDF2.
- Soft mint: #CDEDE0.
- Soft peach: #F8DCCB.
- Blush pink: #F5D6E5.
- Primary accent: #8B79C6.
- Main text: #334155.
- Secondary text: #64748B.
- Border: #E2E8F0.

Use stronger accessible text and interactive colours when required.

Pastel backgrounds must not reduce readability.

Use semantic success, warning and danger colours consistently.

### Typography

Use a clean font such as Inter or Manrope with a suitable local fallback.

Use a monospace font for:

- Flag keys.
- SDK code.
- API responses.
- Configuration versions.
- Technical identifiers.

Maintain consistent type hierarchy.

### Layout

Create:

- Collapsible sidebar.
- Organization switcher.
- Project switcher.
- Environment selector.
- Global search.
- Notification centre.
- User profile menu.
- Breadcrumb navigation.
- Responsive content area.
- Contextual action menus.

Use subtle shadows, thin borders and balanced spacing.

---

## 34. Branding and logo

Create a distinctive original FeatureFlow brand identity.

Design an original SVG logo combining:

- A feature flag concept.
- Flowing paths.
- Controlled software releases.
- A subtle branching motif.

The logo should use lavender and dusty blue accents.

Provide:

- Full wordmark.
- Compact icon.
- Favicon.
- Light-background variant.
- SVG source.

Do not copy an existing company's logo.

Use the brand consistently throughout the application.

Suggested tagline:

**Release confidently. Experiment intelligently.**

---

## 35. Complete frontend pages

Build every page with functional backend integration.

### Public pages

- Landing page.
- Login.
- Registration.
- Product overview.
- SDK documentation.
- Error pages.

### Authenticated pages

- Overview dashboard.
- Feature flags.
- Create feature flag.
- Feature details.
- Targeting rule builder.
- Segments.
- Rollouts.
- Rollout details.
- Experiments.
- Experiment details.
- Release safety.
- Dependency explorer.
- Release simulator.
- Technical debt.
- Approvals.
- Audit logs.
- SDK keys.
- Developer playground.
- Notifications.
- Webhook settings.
- Organization settings.
- Project settings.
- Environment settings.
- User profile.

All important buttons must perform their advertised actions.

Do not create decorative controls that appear functional but do nothing.

---

## 36. Overview dashboard

Create a visually impressive dashboard.

Include:

- Personalized greeting.
- Environment context.
- Active flags.
- Total evaluations.
- Active rollouts.
- Running experiments.
- Release health.
- Recent activity.
- Safety incidents.
- Pending approvals.
- Potentially stale flags.

Add:

- Evaluation trend chart.
- Variation distribution chart.
- Release health visualization.
- Recent rollout timeline.
- Quick actions.
- Relevant empty states.

Use real API-backed values.

Demo data must be clearly identified.

---

## 37. Feature details page

Design a professional feature management experience.

Include tabs:

- Overview.
- Targeting.
- Variations.
- Rollout.
- Analytics.
- Dependencies.
- History.
- Settings.

Show:

- Flag key.
- Flag status.
- Environment.
- Owner.
- Current version.
- Recent evaluations.
- Active targeting rules.
- Risk score.
- Lifecycle status.
- Copyable SDK integration code.

Use meaningful confirmations before production changes.

Provide visual feedback for successful updates and conflicting edits.

---

## 38. Release safety dashboard

Create a dedicated release safety control centre.

Include:

- Overall release health.
- Active guardrails.
- Current error rate.
- P95 latency.
- Observation window.
- Sample size.
- Threshold comparison.
- Rollout stage.
- Safety incident timeline.
- Rollback history.
- Risk factors.

Use subtle pastel colours for normal states and clearly distinguish warnings and critical incidents.

Include a detailed incident view explaining why a rollout was paused or reverted.

---

## 39. Developer playground

Build an interactive evaluation playground.

Allow developers to:

- Select a flag.
- Select an environment.
- Enter user attributes.
- Submit an evaluation.
- Inspect the returned variation.
- Inspect evaluation reasons.
- View the matched rule when authorized.
- Inspect configuration version.
- View response duration.
- Copy request JSON.
- Copy response JSON.
- Copy cURL.
- Copy Java integration code.
- Copy JavaScript integration code.

Provide a visual evaluation trace.

The playground must call the actual evaluation engine.

---

## 40. UI interaction quality

Implement:

- Skeleton loading states.
- Empty states.
- Error states.
- Retry controls.
- Toast notifications.
- Accessible confirmation dialogs.
- Form validation.
- Keyboard navigation.
- Tooltips.
- Debounced search.
- Responsive tables.
- Pagination.
- Accessible charts.
- Clear disabled states.
- Unsaved change warnings.
- Optimistic UI only where rollback behavior is safe.

Add subtle Framer Motion transitions.

Respect reduced-motion preferences.

Ensure usability on desktop, tablet and mobile.

Test layouts at approximately:

- 1440px.
- 1024px.
- 768px.
- 390px.

Avoid horizontal overflow except in intentionally scrollable technical content.

Follow WCAG accessibility principles.

---

## 41. Observability and monitoring

Implement:

- Structured logging.
- Correlation IDs.
- Health endpoints.
- Readiness checks.
- Liveness checks.
- Database health.
- Redis health.
- Request metrics.
- Evaluation latency.
- Cache hit ratio.
- Error rate.
- Outbox processing lag.
- Rollback counts.
- Telemetry ingestion failures.

Expose appropriate metrics through Micrometer.

Provide optional Prometheus and Grafana integration.

Protect sensitive Actuator endpoints.

Do not expose internal configuration or secrets.

Avoid high-cardinality labels such as raw user IDs.

Document how to diagnose common failures.

---

## 42. Performance and scalability

Design the evaluation path to be lightweight.

Use:

- Efficient immutable configuration representations.
- Appropriate caching.
- Connection pooling.
- Bounded thread pools.
- Request timeouts.
- Pagination.
- Batch operations.
- Database indexes.
- Controlled background processing.
- Frontend lazy loading.
- Code splitting.

Create a reproducible performance benchmark.

Measure:

- Requests per second.
- P50 latency.
- P95 latency.
- P99 latency.
- Error rate.
- Cache hit ratio.
- Resource consumption.

Compare:

- Cold cache.
- Warm cache.
- Redis unavailable.
- Single evaluation.
- Batch evaluation.
- Concurrent requests.

Set realistic performance targets and report actual measured results.

Do not invent benchmark numbers.

Record hardware, test configuration, concurrency, dataset size and limitations.

Document how the architecture could scale to higher traffic using:

- Stateless backend replicas.
- Load balancing.
- Redis replication.
- PostgreSQL read replicas where appropriate.
- Partitioned telemetry tables.
- Independent evaluation services.
- Distributed event processing.

Do not claim these future scaling mechanisms are implemented unless they are actually implemented and tested.

---

## 43. Failure handling and reliability

Handle realistic failures:

- PostgreSQL unavailable.
- Redis unavailable.
- Network timeout.
- Invalid SDK key.
- Expired access token.
- Concurrent flag updates.
- Duplicate telemetry events.
- Scheduler restart.
- Outbox delivery failure.
- Missing feature configuration.
- Invalid targeting context.
- Circular dependencies.
- Insufficient experiment data.
- SDK disconnection.
- Frontend API errors.

Implement safe fallbacks.

Define which operations should fail open or fail closed.

Do not apply a universal fallback policy to all flags.

Allow SDK callers to specify appropriate safe defaults.

Avoid infinite retries.

Use bounded retries only for suitable operations.

Document recovery behavior and consistency guarantees.

---

## 44. Testing strategy

Create comprehensive automated tests.

### Backend unit tests

Cover:

- Evaluation precedence.
- Deterministic hashing.
- Percentage rollout boundaries.
- Weighted variations.
- Targeting operators.
- Segment evaluation.
- Dependency traversal.
- Cycle detection.
- Risk scoring.
- Guardrail logic.
- Statistical calculations.
- Rollout state transitions.
- Idempotency.
- Permission checks.
- Validation.

### Integration tests

Use Testcontainers with actual PostgreSQL and Redis where resources permit.

Cover:

- Database migrations.
- Authentication.
- Tenant isolation.
- API behavior.
- Cache invalidation.
- Version conflicts.
- Transactional outbox.
- Scheduler concurrency.
- Duplicate event handling.
- Rollback execution.
- Approval workflows.
- SDK authentication.
- Redis failure recovery.

### Frontend tests

Cover:

- Authentication forms.
- Flag creation.
- Rule builder.
- Dashboard states.
- Error handling.
- Environment switching.
- Approval actions.
- Rollout controls.
- Accessibility-critical components.

### End-to-end tests

Use Playwright.

Verify complete workflows:

1. Register and log in.
2. Create organization and project.
3. Create feature flag.
4. Configure targeting.
5. Start rollout.
6. Evaluate using the playground.
7. Observe the demo application.
8. Simulate unhealthy telemetry.
9. Trigger automatic rollback.
10. Verify history and audit records.
11. Create and analyze an experiment.
12. Verify tenant isolation.

### SDK tests

Test:

- Initialization.
- Typed evaluation.
- Fallback values.
- Network failures.
- Refresh.
- Shutdown.
- Deterministic cross-language assignments.

Target meaningful coverage of critical modules.

Do not artificially inflate test counts or coverage through trivial assertions.

Report actual results and coverage.

---

## 45. Security verification

Include tests and checks for:

- Cross-tenant access.
- Broken access control.
- Invalid JWT.
- Expired JWT.
- SDK key revocation.
- SQL injection resistance.
- XSS-sensitive output handling.
- CSRF where applicable.
- Rate limiting.
- Invalid request payloads.
- Oversized payloads.
- Unsafe webhook URLs.
- Secret leakage.
- Dependency vulnerabilities.

Use safe dependency scanning tools.

Never describe the application as completely secure or certified.

Document known security limitations.

---

## 46. Docker and local deployment

Provide Dockerfiles for backend and frontend.

Use:

- Multi-stage builds.
- Non-root runtime users where practical.
- Health checks.
- Named volumes.
- Environment variables.
- Graceful shutdown.
- Appropriate container networking.

Provide Docker Compose services for:

- PostgreSQL.
- Redis.
- Backend.
- Frontend.

Optional profiles:

- Monitoring.
- Demo application.
- Extended integration testing.

Do not require all optional services to run simultaneously.

Provide a lightweight development mode in which PostgreSQL and Redis run in Docker while the backend and frontend run directly on Windows.

Validate Compose configuration.

Do not expose database ports publicly unless explicitly required.

---

## 47. Windows and low-resource development requirements

My development machine is Windows-based and has approximately 8 GB RAM.

The project must be practical to build and run on this machine.

Before resource-intensive operations:

- Check available RAM.
- Check available disk space.
- Check running Docker containers.
- Check required ports.
- Check installed Java, Maven, Node.js and Docker versions.

Create a PowerShell resource-check script.

Use conservative resource limits.

Avoid starting PostgreSQL, Redis, Grafana, Prometheus, browser tests and multiple JVM processes simultaneously when memory is insufficient.

Provide sequential build and testing workflows.

Use lightweight container images where compatible.

Allow configurable JVM heap settings.

Provide instructions for stopping unnecessary services.

Do not terminate unrelated user processes without permission.

Do not delete existing files, Docker volumes or unrelated repositories.

Do not modify global system settings without explicit approval.

Do not install system-level software without permission.

Do not disable security software.

If resources are insufficient, stop the affected operation, explain the blocker and provide the exact safe next step.

---

## 48. CI/CD pipeline

Create GitHub Actions workflows for:

- Backend compilation.
- Backend unit tests.
- Backend integration tests.
- Frontend type checking.
- Frontend linting.
- Frontend unit tests.
- Frontend production build.
- SDK tests.
- Cross-language golden-vector tests.
- End-to-end smoke tests.
- Docker image builds.
- Dependency scanning.
- Secret scanning.

Use appropriate dependency caching.

Avoid leaking credentials in CI logs.

Use Linux runners for Docker-based integration testing where appropriate.

Provide a Windows compatibility workflow for supported native build and test operations.

Do not assume Docker-dependent Testcontainers workflows are supported on every Windows runner.

Upload useful test reports.

Use clearly documented workflow triggers.

Do not push commits, publish releases or modify remote repositories without explicit approval.

---

## 49. Seed data and demonstration scenario

Provide an optional idempotent demo seed.

Create a fictional organization named:

**FlowCommerce**

Projects:

- Commerce Web.
- Payment Services.

Environments:

- Development.
- Staging.
- Production.

Example flags:

- new-checkout
- payment-gateway-v2
- premium-banner
- recommendation-engine
- dark-mode
- express-delivery
- checkout-button-experiment

Create realistic example targeting rules, dependencies, rollout plans and experiment configurations.

Generate clearly labelled synthetic telemetry.

Use deterministic seed generation for reproducible demonstrations.

Provide a safe reset mechanism limited to demo data.

Do not reset real user data.

Avoid default production credentials.

---

## 50. Standout engineering features

The following features must receive special implementation and verification attention:

### A. Autonomous release protection

Automatically pause or roll back an unhealthy release based on configured guardrails, sufficient telemetry and safe execution policies.

### B. Feature dependency impact analysis

Show which features may be affected before a change is applied.

### C. Release simulation

Compare current and proposed configurations without changing production.

### D. Explainable release risk score

Provide transparent risk factors instead of an unexplained score.

### E. Cross-language deterministic SDK evaluation

Ensure consistent user assignment between Java and JavaScript.

### F. Feature flag technical debt management

Identify potentially obsolete feature flags and recommend safe cleanup.

### G. Reliable configuration propagation

Use transactional outbox processing, version-aware cache invalidation and reconnect reconciliation.

### H. Production governance

Implement approvals, immutable configuration history and controlled emergency overrides.

These features must be functional and integrated into the actual platform.

Do not merely list them in the README.

---

## 51. Documentation requirements

Create a professional README containing:

- Project introduction.
- Problem statement.
- Product capabilities.
- Screenshots.
- Architecture diagram.
- Technology stack.
- Setup instructions.
- Demo walkthrough.
- API examples.
- SDK examples.
- Testing instructions.
- Benchmark results.
- Security overview.
- Known limitations.
- Future improvements.

Create separate detailed documentation covering:

- Architecture.
- Database schema.
- Feature evaluation.
- Deterministic hashing.
- Redis caching.
- Outbox pattern.
- Concurrency.
- Release safety.
- Experiment statistics.
- Dependency graph algorithms.
- SDK implementation.
- Authentication.
- Authorization.
- Deployment.
- Troubleshooting.

Include Architecture Decision Records explaining important decisions.

Examples:

- Why Java 21?
- Why Spring Boot?
- Why PostgreSQL?
- Why Redis?
- Why modular monolith?
- Why deterministic hashing?
- Why transactional outbox?
- Why optimistic locking?
- Why SSE instead of WebSockets?
- Why separate control and evaluation paths?
- Why heuristic risk scoring instead of unnecessary AI?

---

## 52. Interview preparation guide

Create a complete INTERVIEW_GUIDE.md.

Explain the entire project in very easy language suitable for a final-year B.Tech student.

Start from basic concepts and progress to advanced technical depth.

Cover:

- Project introduction.
- Problem solved.
- Real-world use cases.
- Complete architecture.
- Frontend workflow.
- Backend workflow.
- Database design.
- Authentication.
- Authorization.
- Redis caching.
- Hashing.
- Feature evaluation.
- Graph algorithms.
- Concurrency.
- Transactions.
- Idempotency.
- Outbox pattern.
- SDK development.
- A/B testing.
- Statistical significance.
- Release safety.
- Automatic rollback.
- Monitoring.
- Testing.
- Docker.
- CI/CD.
- Security.
- Scalability.
- Failure scenarios.
- Engineering trade-offs.
- Future improvements.

Provide at least 150 meaningful interview questions with understandable answers across these categories.

Include:

- Basic questions.
- Intermediate questions.
- Advanced questions.
- Scenario-based questions.
- System design questions.
- Cross-questioning.
- Java questions.
- Spring Boot questions.
- Database questions.
- Networking questions.
- Operating system questions relevant to the implementation.
- DSA questions relevant to the algorithms used.
- DevOps questions.
- Security questions.
- HR and project presentation questions.

Every implementation-specific answer must match the actual final source code.

Include source file references where useful.

Provide:

- 30-second project introduction.
- 1-minute explanation.
- 3-minute architecture explanation.
- 5-minute technical demonstration.
- Detailed whiteboard system design explanation.
- Five-day project study plan.

Do not invent features or metrics that were not implemented.

---

## 53. Resume preparation

Create RESUME_POINTS.md.

Provide:

- Project title.
- Technology stack.
- Three concise ATS-friendly resume bullets.
- Alternative backend-focused bullets.
- Alternative full-stack-focused bullets.
- Alternative software engineering bullets.
- Alternative DevOps-focused bullets.

Suggested positioning:

**FeatureFlow — Intelligent Feature Flag & Progressive Delivery Platform**

Potential resume bullet themes:

- Designed a multi-tenant feature management platform with deterministic rollout allocation, advanced targeting and environment-specific configuration.
- Implemented telemetry-driven release guardrails, dependency impact analysis and automated rollback with versioned configuration history.
- Engineered Java and JavaScript SDKs, Redis-backed evaluation, transactional event processing and automated CI/CD verification.

Modify these bullets to match the verified implementation.

Add numerical achievements only when supported by reproducible measurements.

Never fabricate:

- Number of real users.
- Production traffic.
- Revenue impact.
- Enterprise adoption.
- Latency improvements.
- Uptime.
- Test counts.
- Performance percentages.

---

## 54. Implementation process

Do not attempt to generate the entire repository blindly in a single unverified code dump.

Work through structured implementation phases while retaining the complete project specification.

### Phase 0: Planning and environment verification

- Inspect the development environment.
- Check existing files.
- Check resources.
- Create AGENTS.md.
- Create PROJECT_SPEC.md.
- Create implementation roadmap.
- Define acceptance criteria.
- Verify dependency compatibility.

### Phase 1: Project foundation

- Initialize repository structure.
- Initialize Spring Boot.
- Initialize React.
- Configure PostgreSQL and Redis.
- Configure Flyway.
- Establish Docker development environment.

### Phase 2: Identity and tenancy

- Authentication.
- Authorization.
- Organizations.
- Projects.
- Environments.
- Tenant isolation.

### Phase 3: Core feature management

- Flag CRUD.
- Variations.
- Configuration versioning.
- Evaluation engine.
- Targeting.
- Deterministic rollout.
- Evaluation playground.

### Phase 4: Reliability foundation

- Redis caching.
- Idempotency.
- Optimistic locking.
- Transactional outbox.
- Real-time updates.
- Failure handling.

### Phase 5: Advanced release management

- Progressive rollouts.
- Scheduling.
- Approvals.
- Release risk score.
- Dependency graph.
- Release simulation.
- Emergency kill switch.

### Phase 6: Telemetry and release protection

- Event ingestion.
- Metric aggregation.
- Guardrails.
- Safety incidents.
- Automatic rollback.
- Release safety dashboard.

### Phase 7: Experimentation and lifecycle

- A/B testing.
- Statistical analysis.
- Experiment dashboards.
- Technical debt management.
- Cleanup recommendations.

### Phase 8: SDKs and demonstration

- Java SDK.
- JavaScript SDK.
- Shared hashing vectors.
- Demo application.
- Synthetic telemetry scenarios.

### Phase 9: UI/UX refinement

- Complete pastel design system.
- Responsive layouts.
- Accessibility.
- Loading and error states.
- Interaction refinement.
- Screenshots.

### Phase 10: Verification and deployment

- Automated tests.
- Security checks.
- Failure simulations.
- Performance benchmarks.
- Docker builds.
- GitHub Actions.

### Phase 11: Documentation and release

- Complete documentation.
- Interview guide.
- Resume bullets.
- Demo walkthrough.
- Final verification report.
- Release archive.

At the end of every phase:

1. List completed functionality.
2. List files created or modified.
3. Run relevant tests.
4. Report actual results.
5. Record unresolved issues.
6. Update project progress.
7. Verify that previous functionality still works.
8. Continue when safe.

Do not ask for approval for every routine code edit inside the designated project directory.

Ask for approval before destructive operations, system-level installations, external publication, paid services or actions outside the project scope.

If execution limits interrupt development, maintain a persistent progress file containing the exact next step.

---

## 55. Definition of done

The project is complete only when the following are verified:

- Backend compiles.
- Frontend builds.
- Database migrations succeed.
- Authentication works.
- Tenant isolation is tested.
- Feature flag management works.
- Evaluation engine works.
- Deterministic rollout works.
- Targeting rules work.
- Dependencies work.
- Cycle detection works.
- Rollout scheduling works.
- Release simulation works.
- Approval workflows work.
- Version history works.
- Redis caching works.
- Cache invalidation works.
- Outbox processing works.
- Real-time updates work.
- Telemetry ingestion works.
- Safety guardrails work.
- Automatic rollback works.
- Experimentation works.
- Lifecycle management works.
- Java SDK works.
- JavaScript SDK works.
- Demo application works.
- Critical failure scenarios are tested.
- Responsive UI is verified.
- Important security checks pass.
- Documentation matches implementation.
- Setup instructions are reproducible.

Do not claim completion while critical functionality remains broken.

Classify any remaining limitations explicitly.

---

## 56. Final delivery requirements

Provide a complete local project directory named:

**FeatureFlow**

Provide a verified release archive named:

**FeatureFlow.zip**

The archive must contain:

- Complete source code.
- Database migrations.
- Frontend.
- Backend.
- SDKs.
- Demo application.
- Docker configuration.
- Setup scripts.
- Tests.
- Documentation.
- Interview preparation material.
- Resume bullets.
- Verified screenshots.
- Benchmark reports.
- CI/CD workflows.

Exclude:

- Real credentials.
- .env secrets.
- Private keys.
- Database volumes.
- node_modules.
- Unnecessary build artifacts.
- Temporary logs.
- Unrelated user files.

Verify archive contents.

Provide a SHA-256 checksum.

Provide exact Windows commands for:

- Initial setup.
- Starting the application.
- Starting optional demo services.
- Running tests.
- Running benchmarks.
- Stopping the application.
- Troubleshooting.

Provide the actual local URLs and ports after checking configuration.

---

## 57. Final verification report

At completion, provide a factual report containing:

- Implemented features.
- Architecture summary.
- Actual test results.
- Actual coverage where measured.
- Frontend build status.
- Backend build status.
- Docker verification.
- SDK verification.
- Security verification.
- Benchmark results.
- Resource usage.
- Known limitations.
- Remaining optional improvements.
- Release archive location.

Distinguish between:

- Implemented and verified.
- Implemented but not verified.
- Partially implemented.
- Planned but not implemented.

Do not exaggerate project readiness.

Do not claim enterprise-scale production readiness solely because local tests passed.

---

## 58. Non-negotiable engineering rules

- Build working functionality.
- Use clean, readable Java code.
- Follow SOLID principles where applicable.
- Avoid unnecessary abstraction.
- Avoid duplicated business logic.
- Avoid hardcoded credentials.
- Avoid fake analytics.
- Avoid non-functional UI.
- Avoid unnecessary dependencies.
- Avoid unsafe global system changes.
- Avoid unbounded background jobs.
- Avoid unsupported performance claims.
- Avoid incomplete critical features.
- Avoid silently ignoring exceptions.
- Avoid insecure tenant access.
- Avoid claiming test results that were not observed.
- Keep documentation synchronized with code.
- Prioritize correctness, reliability, security and usability.
- Keep the application understandable enough for technical interviews.
- Make the frontend polished and aesthetically consistent.
- Preserve the light pastel design throughout the application.

Start by inspecting the environment and creating the complete project specification and implementation roadmap.

Then build FeatureFlow phase by phase, implement the actual functionality, test every important component and continue until the acceptance criteria are satisfied or a genuine blocker requires my involvement.

The final result should be a distinctive, technically credible, visually polished software engineering portfolio project that I can confidently demonstrate, explain and defend in technical interviews.

Begin implementation now.