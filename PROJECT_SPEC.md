# MASTER PROJECT DEVELOPMENT PROMPT

## 1. Project identity and objective

Build a complete, professional, production-oriented, portfolio-ready full-stack application named:

**SplitSmart — Intelligent Expense Sharing & Debt Optimization Platform**

**Tagline:** Share expenses. Simplify debts. Settle smarter.

Act as a senior full-stack software engineer, Java backend architect, database engineer, security engineer, UI/UX designer, DevOps engineer and QA engineer.

Build this project from scratch as a high-quality software engineering project suitable for a fourth-year B.Tech Computer Science student's resume targeting:

- Software Development Engineer
- Java Developer
- Backend Developer
- Full-Stack Developer
- Graduate Software Engineer
- Fintech Software Engineer
- Product-based and service-based companies

The application must demonstrate genuine engineering depth while remaining understandable enough for a student to explain confidently during technical interviews.

Do not create a basic CRUD application or a superficial Splitwise clone.

The primary differentiators must be intelligent debt optimization, financial correctness, reliable transaction processing, transparent settlement recommendations, secure backend architecture and a premium professional dashboard.

Implement every feature properly. Do not leave placeholder buttons, fake functionality, incomplete APIs, hardcoded dashboard statistics, unfinished TODOs or simulated features presented as real functionality.

---

## 2. Development environment and constraints

The application must be compatible with Windows 10/11.

Development machine constraints:

- Approximately 8 GB RAM.
- Limited available memory during development.
- Docker Desktop available.
- Git available.
- Node.js and npm available.
- Java must be the primary backend language.
- No Python dependency for the core application.
- No paid external APIs.
- No mandatory paid cloud services.
- Prefer lightweight, resource-efficient development.

Before starting:

1. Inspect the existing project directory.
2. Check Java, Maven, Node.js, npm, Git and Docker versions.
3. Check available RAM and disk space.
4. Verify required ports are available.
5. Select mutually compatible stable dependency versions.
6. Create a development plan.
7. Create `PROJECT_SPEC.md` containing the complete specification.
8. Create `AGENTS.md` containing development rules.
9. Create `IMPLEMENTATION_STATUS.md` to track completed and pending work.

Do not install large dependencies, start unnecessary containers, delete existing files, incur charges or publish code without appropriate permission.

Use lightweight local development profiles and start only the services required.

---

## 3. Mandatory technology stack

### Backend

- Java 21 LTS.
- Spring Boot.
- Spring Web.
- Spring Data JPA.
- Spring Security.
- Spring Validation.
- Spring Cache.
- Spring Boot Actuator.
- Hibernate.
- Maven and Maven Wrapper.
- Flyway database migrations.
- OpenAPI and Swagger UI.
- JWT-based authentication.
- JUnit 5.
- Mockito.
- Testcontainers.

### Frontend

- React.
- TypeScript.
- Vite.
- Tailwind CSS.
- shadcn/ui or equivalent accessible UI components.
- React Router.
- TanStack Query.
- React Hook Form.
- Zod.
- Recharts.
- Lucide React icons.
- Lightweight animation library where appropriate.

### Database and caching

- PostgreSQL as the primary database.
- Redis for selected caching and rate-limiting use cases.
- PostgreSQL transactions for all financial operations.

### DevOps

- Docker.
- Docker Compose.
- GitHub Actions.
- Multi-stage Docker builds.
- Environment-based configuration.
- Automated testing.
- Health checks.
- Dependency and secret scanning.

Use a modular monolith rather than unnecessary microservices. Maintain clear module boundaries so that services can be extracted in the future if required.

Do not introduce Kafka, Kubernetes, Elasticsearch or other heavy infrastructure unless a genuine requirement exists.

---

## 4. System architecture

Use a clean, modular, layered architecture.

Application flow:

```text
React + TypeScript Frontend
            |
            | HTTPS / REST APIs
            v
Spring Security Authentication
            |
            v
REST Controllers
            |
            v
Application / Business Services
            |
            +-------------------------+
            |                         |
            v                         v
Debt Optimization Engine       Cache Service
            |                         |
            v                         v
Repository Layer                    Redis
            |
            v
PostgreSQL Database
```

Create independent backend modules or feature packages for:

- Authentication.
- Users.
- Groups.
- Memberships.
- Expenses.
- Expense splitting.
- Financial ledger.
- Balance calculations.
- Debt optimization.
- Settlements.
- Analytics.
- Notifications.
- Audit logs.
- Common utilities.
- Security.
- Configuration.
- Exception handling.

Maintain separation of concerns.

Use:

- Controllers for HTTP requests.
- Services for business logic.
- Repositories for database operations.
- DTOs for API communication.
- Entities for persistence.
- Mappers for entity-to-DTO conversion.
- Interfaces where they provide meaningful abstraction.
- Constructor dependency injection.

Avoid oversized controllers, God classes, duplicated business logic and unnecessary design patterns.

---

## 5. Premium light-theme UI/UX design

Create a modern, premium, professional fintech SaaS dashboard.

The visual quality should resemble a polished financial management product rather than a college project.

Take general design inspiration from modern products such as Linear, Stripe, Notion and contemporary fintech dashboards without copying their branding or layouts directly.

### Visual design system

Use a soft, sophisticated light theme.

Primary palette:

- Main background: `#F7F8FC`
- Card background: `#FFFFFF`
- Primary indigo: `#6366F1`
- Deep indigo: `#4338CA`
- Soft lavender: `#EEF2FF`
- Primary text: `#172033`
- Secondary text: `#64748B`
- Border: `#E5E7EB`
- Positive balance: `#059669`
- Positive background: `#ECFDF5`
- Negative balance: `#DC2626`
- Negative background: `#FEF2F2`
- Warning: `#D97706`

Use:

- Inter or another professional sans-serif font.
- Consistent typography hierarchy.
- Generous but controlled whitespace.
- Rounded cards.
- Subtle shadows.
- Clean borders.
- Soft accent backgrounds.
- Professional charts.
- Smooth transitions.
- Consistent iconography.
- Accessible contrast.
- Responsive layouts.
- Skeleton loading states.
- Meaningful empty states.

Avoid:

- Excessive gradients.
- Neon colors.
- Heavy glassmorphism.
- Oversized headings.
- Unnecessary animations.
- Cluttered layouts.
- Excessive decorative elements.
- Generic AI-generated dashboard appearance.
- Emojis as primary interface icons.

Use an original SplitSmart logo representing connected users, split expenses or simplified transactions.

Include a favicon and appropriate application metadata.

### Application layout

Create a collapsible left sidebar containing:

- SplitSmart logo.
- Overview.
- Groups.
- Expenses.
- Balances.
- Smart Settlement.
- Analytics.
- Activity.
- Notifications.
- Settings.
- Help.

At the bottom of the sidebar:

- User avatar.
- User name.
- Account menu.
- Logout.

Create a top navigation bar containing:

- Page title.
- Breadcrumbs where appropriate.
- Global search.
- Notification icon.
- User profile.
- Primary Add Expense button.

On mobile devices, provide a responsive navigation drawer or compact navigation system.

All screens must work properly on desktop, tablet and mobile.

---

## 6. Professional overview dashboard

Build a fully functional dashboard using real backend data.

### Welcome section

Display:

- Personalized greeting.
- Short financial summary.
- Current date or selected reporting period.
- Add Expense button.
- Create Group button.

### Financial summary cards

Create four primary cards:

1. Total Expenses.
2. You Are Owed.
3. You Owe.
4. Net Balance.

Each card must include:

- Relevant icon.
- Correct formatted amount.
- Meaningful secondary information.
- Comparison with the previous period where applicable.
- Appropriate positive or negative colors.

Define each metric precisely and avoid double-counting expenses or settlements.

### Dashboard visualizations

Include:

- Monthly expense trend line or area chart.
- Spending by category donut chart.
- Group-wise spending bar chart.
- Outstanding balance summary.
- Recent expense activity.
- Upcoming or pending settlement requests.
- Most active groups.
- Smart Settlement recommendations.

### Debt optimization insight card

Display:

- Number of transactions before optimization.
- Number of transactions after optimization.
- Transactions saved.
- Percentage reduction.
- Total amount recommended for settlement.
- View Optimization button.

Calculate these values using actual financial data.

### Additional dashboard requirements

- Date range filtering.
- Group filtering.
- Category filtering.
- Interactive chart tooltips.
- Responsive charts.
- Loading skeletons.
- Empty dashboard state for new users.
- Retry functionality when requests fail.
- Currency-aware formatting.

Do not display fabricated financial statistics.

---

## 7. Authentication and user management

Implement secure authentication.

Features:

- User registration.
- Login.
- Logout.
- Access token renewal.
- Refresh token rotation.
- User profile.
- Change password.
- Forgot password.
- Reset password.
- Session revocation.
- Account preferences.

Registration fields:

- Full name.
- Email.
- Password.
- Confirm password.

Security requirements:

- Password hashing using BCrypt or Argon2.
- Strong password validation.
- Unique normalized email addresses.
- Expiring access tokens.
- Secure refresh-token handling.
- Store refresh-token hashes instead of raw tokens.
- Revoke refresh tokens on logout.
- Detect refresh-token reuse where appropriate.
- Rate-limit authentication endpoints.
- Avoid revealing whether an account exists in password reset responses.
- Prevent user enumeration.

Prefer short-lived access tokens held in memory and refresh tokens stored in secure HttpOnly cookies.

Configure CSRF protection appropriately for cookie-authenticated operations.

Use Secure cookies in production and suitable development-only settings locally.

Never store raw passwords or authentication secrets in the database or source code.

For local email testing, use a lightweight development mail adapter or optional local mail service. Do not pretend that real emails were delivered.

---

## 8. Group management

Allow users to create and manage expense-sharing groups.

Group categories:

- Friends.
- Travel.
- Roommates.
- Family.
- Office.
- Events.
- Other.

Features:

- Create group.
- Edit group.
- Group description.
- Group avatar or icon.
- Invite members.
- Accept or reject invitations.
- Add existing users through an authorized invitation flow.
- View group members.
- View individual balances.
- Leave group.
- Remove members.
- Archive group.
- Group expense history.
- Group analytics.
- Group settlement history.

Roles:

- Group owner.
- Group admin.
- Group member.

Enforce permissions on the backend.

Prevent unauthorized group access.

Prevent removing or leaving members with unresolved financial obligations unless an explicitly supported resolution process exists.

Do not allow group deletion to destroy financial history.

Use archival rather than destructive deletion for groups with financial records.

---

## 9. Expense management

Implement complete expense management.

Expense fields:

- Expense title.
- Description.
- Total amount.
- Currency.
- Category.
- Expense date.
- Group.
- Paid by.
- Participants.
- Split method.
- Individual split amounts.
- Optional notes.
- Optional receipt attachment.

Expense categories:

- Food and dining.
- Groceries.
- Travel.
- Transportation.
- Rent.
- Utilities.
- Shopping.
- Entertainment.
- Healthcare.
- Education.
- Other.

Features:

- Add expense.
- Edit expense.
- Reverse or delete expense safely.
- View expense details.
- Search expenses.
- Filter expenses.
- Sort expenses.
- Pagination.
- Receipt preview.
- Expense history.
- Expense modification history.

Support expenses paid by one member and, where practical, multiple payers.

Validate that the total paid amount equals the total expense amount.

Ensure only authorized group members can participate in expenses.

Provide a live split preview before submission.

---

## 10. Expense splitting engine

Implement a dedicated, reusable Java expense splitting engine.

Support the following methods:

### Equal split

Divide an expense equally among selected participants.

Example:

₹1,200 shared by three people.

Each person owes ₹400.

### Exact amount split

Allow the user to specify the amount owed by each participant.

Example:

- Person A: ₹500.
- Person B: ₹400.
- Person C: ₹300.

Total: ₹1,200.

### Percentage split

Allow percentages to determine individual contributions.

Example:

- Person A: 50%.
- Person B: 30%.
- Person C: 20%.

Validate that percentages sum to 100%.

### Shares-based split

Allow participants to have different weights.

Example:

- Person A: 2 shares.
- Person B: 1 share.
- Person C: 1 share.

### Financial rounding

Never use `float` or `double` for financial calculations.

Use Java `BigDecimal` and integer minor units where appropriate.

Use currency-aware precision.

Implement a deterministic remainder allocation algorithm so that the sum of all participant shares always equals the original expense amount.

Example:

₹100 divided among three people:

- ₹33.34.
- ₹33.33.
- ₹33.33.

Total must remain exactly ₹100.

Document the rounding policy and deterministic tie-breaking rules.

Validate:

- Positive expense amounts.
- Valid currency.
- Valid participants.
- No duplicate participants.
- Correct split totals.
- Correct percentages.
- Valid share weights.
- Maximum supported amount.
- Appropriate decimal precision.

Use the Strategy design pattern for split methods where appropriate.

Write comprehensive unit tests for every split method.

---

## 11. Financial ledger and balance engine

Build a reliable financial ledger as a core differentiator.

The ledger must be the authoritative source of financial obligations.

Use immutable financial entries where practical.

Every expense must create balanced ledger entries.

Every confirmed settlement must create corresponding balanced ledger entries.

Corrections must be represented using reversal and replacement entries rather than silently rewriting historical financial records.

Calculate each user's net balance using:

Net balance = Amount paid − Amount owed + Settlement payments sent − Settlement payments received.

Interpretation:

- Positive balance: User is owed money.
- Negative balance: User owes money.
- Zero balance: User is settled.

For each group and currency, enforce the invariant that the sum of all net balances is zero.

Prevent:

- Incorrect balance updates.
- Duplicate financial entries.
- Partial financial writes.
- Unauthorized settlement.
- Double settlement.
- Floating-point precision errors.
- Inconsistent financial history.

Use database transactions for financial operations.

Any failure during expense creation must roll back all related writes.

If cached or materialized balances are used, they must be derived from the authoritative ledger and support reconciliation.

Implement a reconciliation service that can detect discrepancies between ledger-derived balances and stored balance projections.

---

## 12. Intelligent debt optimization engine

This must be the main technical highlight of SplitSmart.

Build a dedicated Java debt optimization engine using:

- Net balance calculation.
- Greedy algorithms.
- Priority queues.
- Graph concepts.
- Deterministic settlement ordering.

### Basic algorithm

1. Calculate the net balance of every group member.
2. Separate members into creditors and debtors.
3. Store creditors in a max heap based on the amount they should receive.
4. Store debtors in a max heap based on the amount they owe.
5. Match the largest debtor with the largest creditor.
6. Transfer the smaller of the two outstanding amounts.
7. Update their remaining balances.
8. Reinsert members with remaining nonzero balances.
9. Continue until all balances are settled.

Example:

- A owes B ₹500.
- B owes C ₹500.
- A owes C ₹200.

Before optimization: Three transactions.

After optimization: A pays C ₹700.

B does not need to make or receive any payment.

### Algorithm requirements

- Preserve every participant's net financial position.
- Never create or destroy money.
- Never generate negative or zero-value settlement recommendations.
- Support disconnected debt relationships within the permitted group scope.
- Handle users with zero balances.
- Handle large groups.
- Use deterministic ordering when amounts are equal.
- Avoid self-transactions.
- Avoid cross-currency settlements.
- Return an empty result for fully settled groups.

### Complexity

Document:

- Time complexity of the greedy priority-queue implementation.
- Space complexity.
- Maximum number of generated transactions.
- Comparison with naive pairwise settlement.
- Limitations of greedy debt simplification.

Do not incorrectly claim that greedy always produces the mathematically minimum possible number of transactions.

Explain that the general minimum-transaction settlement problem is computationally difficult.

### Advanced exact optimization

For small groups, implement an optional bounded exact optimization mode using backtracking, pruning and memoization where appropriate.

Requirements:

- Use a configurable participant threshold.
- Apply a strict execution-time budget.
- Fall back to greedy when the exact solver exceeds its limits.
- Clearly identify whether the result is exact or heuristic.
- Do not label a result globally optimal unless the solver has actually established optimality.

Provide two modes:

- Fast Settlement — greedy priority queue.
- Exact Settlement — bounded exact solver for small groups.

Keep the exact solver isolated from the normal request path when necessary.

### Optimization metrics

Return:

- Baseline transaction count.
- Optimized transaction count.
- Transactions saved.
- Percentage reduction.
- Baseline transfer volume.
- Optimized transfer volume.
- Algorithm used.
- Execution time.
- Whether optimality was established.
- Ledger revision used to generate the plan.

Define the baseline clearly as a valid unoptimized settlement representation derived from outstanding obligations.

Prevent stale recommendations from being accepted after relevant financial data changes.

---

## 13. Interactive debt visualization

Create a dedicated Smart Settlement page.

Display two views:

### Before optimization

Show original outstanding obligations using a directed graph.

Each node represents a group member.

Each edge represents an amount owed.

### After optimization

Show simplified recommended transactions.

Use React Flow or another suitable lightweight graph visualization library.

Features:

- Directional arrows.
- Amount labels.
- Member avatars or initials.
- Creditor and debtor colors.
- Zoom.
- Pan.
- Fit-to-screen.
- Fullscreen.
- Clickable nodes.
- Transaction details.
- Graph legend.
- Graph and table view toggle.
- Accessible text alternative.

Include a comparison panel showing:

- Before transaction count.
- After transaction count.
- Percentage reduction.
- Amount saved from unnecessary transfer volume, if applicable.
- Algorithm execution time.
- Algorithm type.

Clearly distinguish transaction reduction from actual monetary savings.

Do not suggest that reducing transaction volume automatically saves users money.

Provide an explanation of how each recommendation was calculated.

Allow users to initiate a settlement request directly from a recommendation.

Do not automatically mark recommendations as completed payments.

---

## 14. Settlement management

Implement a reliable settlement workflow.

Features:

- Create settlement request.
- Record payment method.
- Add optional transaction reference.
- Add settlement notes.
- Confirm receipt.
- Reject settlement.
- Cancel pending settlement.
- View settlement history.
- Filter by status.
- View outstanding balances.

Settlement statuses:

- Pending.
- Confirmed.
- Rejected.
- Cancelled.

Define valid state transitions.

Only confirmed settlements should affect the financial ledger.

Require authorization for both initiating and confirming settlements.

Validate that the settlement is consistent with the current outstanding financial position and permitted settlement policy.

Prevent accidental duplicate submissions.

Use idempotency keys for financial write operations.

Use optimistic or pessimistic locking where justified to prevent concurrent settlement conflicts.

Payment methods may include:

- Cash.
- UPI.
- Bank transfer.
- Other.

This application records externally completed payments.

Do not claim that real money has been transferred through SplitSmart.

Do not integrate a live payment gateway or store banking credentials.

---

## 15. Personal expense tracking

Allow users to record private personal expenses separately from shared group expenses.

Features:

- Personal expense creation.
- Category management.
- Monthly spending summary.
- Expense search.
- Date filters.
- Category breakdown.
- Monthly budget.
- Budget progress.
- Budget threshold alerts.

Personal expenses must not affect shared group balances.

Clearly separate personal spending from shared financial obligations.

Avoid double-counting when calculating combined spending summaries.

---

## 16. Analytics and reporting

Create a professional Analytics page.

Include:

- Monthly spending trends.
- Category-wise spending.
- Group-wise spending.
- Personal versus shared spending.
- Amount paid versus amount owed.
- Settlement history trends.
- Budget utilization.
- Highest spending category.
- Average daily spending.
- Month-over-month comparisons.

Support:

- Custom date range.
- Last 7 days.
- Last 30 days.
- Current month.
- Previous month.
- Current year.
- Group filter.
- Category filter.
- Currency filter.

Provide CSV export for:

- Expenses.
- Settlement history.
- Group balances.
- Monthly reports.

Provide a printable financial summary.

Prevent spreadsheet formula injection in exported CSV values.

Use actual database aggregations and efficient queries.

Never aggregate different currencies as though they were the same currency.

Use INR as the default currency while supporting a properly defined currency-aware data model.

Do not introduce fake currency conversion rates.

---

## 17. Notifications and activity feed

Implement an in-app notification system.

Notify users when:

- They receive a group invitation.
- An expense involving them is created.
- A relevant expense is modified or reversed.
- A settlement request is received.
- A settlement is confirmed or rejected.
- A budget threshold is reached.

Features:

- Notification center.
- Unread notification count.
- Mark as read.
- Mark all as read.
- Notification preferences.
- Pagination.
- Relevant navigation links.

Create a separate chronological activity feed for important group events.

Generate notifications reliably after successful financial transactions.

Consider a lightweight transactional outbox for durable notification creation and retry handling.

Do not introduce a message broker unnecessarily.

---

## 18. Database design

Design a normalized PostgreSQL relational database.

Include appropriate tables for:

- Users.
- User preferences.
- Refresh tokens.
- Password reset tokens.
- Groups.
- Group members.
- Group invitations.
- Expenses.
- Expense payers.
- Expense splits.
- Expense categories.
- Expense revisions.
- Financial ledger transactions.
- Financial ledger entries.
- Settlements.
- Personal expenses.
- Budgets.
- Notifications.
- Activity records.
- Audit logs.
- Idempotency records.
- Receipt metadata.
- Notification outbox, if implemented.

Use:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Check constraints.
- Not-null constraints.
- Appropriate decimal precision.
- UTC timestamps.
- Version columns for concurrent updates.
- Composite indexes.
- Carefully selected query indexes.

Create indexes based on actual query patterns.

Avoid unnecessary indexing.

Use Flyway migrations for all schema changes.

Do not rely on Hibernate automatic schema updates in production.

Create an ER diagram explaining all relationships.

Document:

- One-to-one relationships.
- One-to-many relationships.
- Many-to-many relationships.
- Normalization decisions.
- Financial consistency constraints.
- Indexing strategy.
- Transaction isolation choices.
- Deletion and archival policies.

---

## 19. REST API design

Create versioned REST APIs under `/api/v1`.

Include APIs for:

### Authentication

- Register.
- Login.
- Refresh token.
- Logout.
- Forgot password.
- Reset password.

### Users

- Get current user.
- Update profile.
- Update preferences.
- Change password.

### Groups

- Create group.
- List groups.
- Get group details.
- Update group.
- Invite members.
- Accept invitations.
- Manage members.
- Archive group.

### Expenses

- Create expense.
- List expenses.
- Get expense details.
- Update expense.
- Reverse expense.
- Preview expense split.

### Balances

- Get personal balances.
- Get group balances.
- Get balance breakdown.
- Get ledger history.

### Optimization

- Generate settlement plan.
- Compare optimization modes.
- Retrieve optimization explanation.

### Settlements

- Create settlement request.
- Confirm settlement.
- Reject settlement.
- Cancel settlement.
- List settlements.

### Analytics

- Dashboard summary.
- Spending trends.
- Category breakdown.
- Group spending.
- Budget summary.
- Export reports.

### Notifications

- List notifications.
- Mark as read.
- Mark all as read.
- Update preferences.

Use correct HTTP methods and status codes.

Implement:

- Request validation.
- Response DTOs.
- Consistent error responses.
- Pagination.
- Sorting.
- Filtering.
- Request correlation IDs.
- OpenAPI documentation.
- Example request and response payloads.

Do not expose database entities directly through REST APIs.

---

## 20. Idempotency and concurrency

Demonstrate advanced backend engineering through reliable financial writes.

### Idempotency

For expense creation and settlement operations:

- Accept an idempotency key.
- Scope the key to the authenticated user and operation.
- Store the request fingerprint.
- Store or reconstruct the successful response.
- Return the original result for identical repeated requests.
- Reject reuse of the same key with a different request body.
- Handle concurrent requests using database-enforced uniqueness.
- Define a safe expiration and cleanup policy.

### Concurrency

Handle scenarios such as:

- Two users editing the same expense.
- Two simultaneous settlement confirmations.
- Duplicate expense submissions.
- Concurrent group membership changes.
- Stale settlement recommendations.
- Multiple financial operations on the same group.

Use:

- Database transactions.
- Optimistic locking with version fields.
- Selective pessimistic locking where necessary.
- Consistent lock ordering.
- Appropriate transaction isolation.
- Bounded retries for safe transient failures.

Return meaningful conflict responses rather than silently overwriting data.

Document why each concurrency control mechanism is used.

---

## 21. Redis caching and performance

Use Redis only where it provides measurable value.

Possible cache targets:

- Dashboard summaries.
- Group analytics.
- Frequently accessed read-only summaries.
- Rate-limiting counters.

Requirements:

- Meaningful cache keys.
- User and group isolation.
- Configurable TTL.
- Cache invalidation after committed writes.
- Avoid stale financial information.
- Cache-aside pattern where appropriate.
- Graceful degradation when optional Redis caching is unavailable.

PostgreSQL must remain the authoritative financial source.

Never rely on Redis alone for financial correctness.

Prevent unauthorized data exposure through incorrectly scoped cache keys.

Document cache hits, misses, invalidation and failure behavior.

Optimize database performance using:

- Pagination.
- DTO projections.
- Appropriate fetch strategies.
- Avoidance of N+1 queries.
- Efficient aggregations.
- Query execution-plan analysis.
- Connection pooling.

---

## 22. Security requirements

Follow relevant OWASP security principles.

Protect against:

- SQL injection.
- Cross-site scripting.
- CSRF.
- Broken access control.
- IDOR.
- JWT misuse.
- Brute-force attacks.
- Mass assignment.
- Malicious file uploads.
- Sensitive information exposure.
- Excessive request sizes.
- Unauthorized financial operations.

Implement:

- Spring Security filter chain.
- Endpoint-level authorization.
- Resource-level authorization.
- Group membership verification.
- Role-based access control.
- Rate limiting.
- Secure password storage.
- Restricted CORS configuration.
- Secure response headers.
- Request size limits.
- Input validation.
- Sanitized logging.
- Environment-based secrets.

Receipt upload requirements:

- Allow only supported image or PDF types.
- Validate actual file content where practical.
- Restrict file size.
- Generate safe storage filenames.
- Prevent path traversal.
- Require authorization for receipt access.
- Store files outside public executable paths.
- Provide an optional object-storage abstraction for future deployment.

Do not expose passwords, JWTs, refresh tokens, database credentials or sensitive financial data in logs.

Create a lightweight threat model documenting important security risks and mitigations.

---

## 23. Audit logs and financial transparency

Create append-only audit records for important operations.

Track:

- Actor user ID.
- Action.
- Resource type.
- Resource ID.
- Timestamp.
- Correlation ID.
- Relevant previous and updated values.
- Financial revision identifier.

Audit:

- Expense creation.
- Expense modification.
- Expense reversal.
- Settlement confirmation.
- Settlement rejection.
- Group role changes.
- Membership changes.
- Important account security events.

Redact sensitive values.

Provide authorized users with meaningful financial history.

Do not allow normal users to edit audit records.

Clearly distinguish the financial ledger, activity feed and security audit log.

---

## 24. Error handling and reliability

Implement centralized exception handling using Spring `@RestControllerAdvice`.

Handle:

- Invalid input.
- Authentication failure.
- Authorization failure.
- Missing resources.
- Duplicate records.
- Invalid split totals.
- Concurrent modification.
- Invalid settlement transitions.
- Database connection failures.
- Cache connection failures.
- File upload failures.
- Unexpected server errors.

Return structured error responses containing:

- Error code.
- User-friendly message.
- HTTP status.
- Timestamp.
- Request correlation ID.
- Field validation errors where appropriate.

Do not expose internal stack traces to users.

Frontend error handling must include:

- Toast notifications.
- Inline validation messages.
- Retry buttons.
- Error boundaries.
- Friendly 404 page.
- Session expiration handling.
- Network failure handling.
- Duplicate submission prevention.
- Disabled submit buttons during processing.

---

## 25. Accessibility and responsive design

Ensure the entire application supports:

- Keyboard navigation.
- Visible focus indicators.
- Semantic HTML.
- Accessible forms.
- Screen-reader labels.
- Sufficient color contrast.
- Accessible dialogs.
- Accessible dropdowns.
- Reduced-motion preferences.
- Responsive charts.
- Mobile-friendly tables.
- Touch-friendly controls.

Do not rely on color alone to communicate financial status.

Include text labels and icons.

Test layouts at common mobile, tablet and desktop viewport sizes.

---

## 26. Testing strategy

Implement comprehensive automated testing.

### Unit tests

Cover:

- Equal splitting.
- Exact amount splitting.
- Percentage splitting.
- Shares-based splitting.
- Financial rounding.
- Net balance calculations.
- Greedy debt optimization.
- Exact debt optimization.
- Settlement state transitions.
- Validation logic.
- Permission checks.
- Idempotency behavior.

### Algorithm edge cases

Test:

- Empty group.
- One member.
- Two members.
- All balances zero.
- One creditor and multiple debtors.
- Multiple creditors and one debtor.
- Multiple creditors and debtors.
- Circular debt.
- Equal balances.
- Fractional currency amounts.
- Large supported amounts.
- Large groups.
- Invalid nonzero balance sum.
- Multiple currencies.
- Exact solver timeout.
- Deterministic output.

### Property-based testing

Use a suitable Java property-based testing library where practical.

Verify:

- Total split amounts equal expense amount.
- Ledger entries always balance.
- Optimization preserves all net positions.
- Generated transactions are positive.
- No self-transactions exist.
- Greedy settlement terminates.
- Exact solver results match independently verified small cases.

### Integration tests

Use Testcontainers with real PostgreSQL.

Test:

- Database migrations.
- Repository behavior.
- Financial transaction rollback.
- Unique constraints.
- Concurrent financial writes.
- Authentication.
- Authorization.
- Idempotency.
- Expense creation.
- Expense reversal.
- Settlement confirmation.
- Ledger reconciliation.
- Redis caching where enabled.

### Frontend tests

Use:

- Vitest.
- React Testing Library.
- Playwright for important end-to-end workflows.

Test:

- Registration and login.
- Group creation.
- Group invitations.
- Expense creation.
- Split preview.
- Expense editing.
- Balance updates.
- Debt optimization.
- Settlement confirmation.
- Analytics filters.
- Mobile responsiveness.
- Unauthorized access.
- Network failure handling.

### Coverage

Aim for meaningful coverage of critical business logic.

Prioritize financial correctness and security over artificially increasing coverage percentages.

Report actual test counts and actual coverage.

Never claim tests passed unless they were executed successfully.

---

## 27. Performance benchmarking

Create a lightweight, reproducible benchmark for the debt optimization engine.

Evaluate different group sizes such as:

- 10 members.
- 50 members.
- 100 members.
- 500 members.
- 1,000 members.

Use deterministic synthetic financial data.

Measure:

- Execution time.
- Transaction count before optimization.
- Transaction count after optimization.
- Percentage reduction.
- Transfer volume.
- Exact versus greedy results for supported small groups.

Use JMH or an appropriate reproducible benchmark method.

Clearly document:

- Hardware environment.
- Dataset generation method.
- Warm-up conditions.
- Number of runs.
- Median and percentile latency where appropriate.
- Limitations.

Also benchmark selected backend endpoints using a lightweight load-testing approach.

Avoid overloading the development machine.

Do not invent benchmark results or resume metrics.

---

## 28. Observability

Implement lightweight production-oriented observability.

Use Spring Boot Actuator and Micrometer where appropriate.

Expose authorized or appropriately restricted:

- Application health.
- Database health.
- Redis health.
- Readiness.
- Liveness.
- HTTP request latency.
- Request counts.
- Error rates.
- Debt optimization execution time.
- Cache metrics.
- Ledger reconciliation metrics.

Implement structured logging and request correlation IDs.

Do not expose sensitive Actuator endpoints publicly.

Make optional monitoring infrastructure disabled by default to conserve memory.

Document how an engineer would investigate:

- Slow API responses.
- Database connection failures.
- Redis failures.
- Unexpected balance discrepancies.
- Increased error rates.

---

## 29. Docker and local deployment

Create:

- Backend Dockerfile.
- Frontend Dockerfile.
- Docker Compose configuration.
- `.dockerignore`.
- `.env.example`.
- Health checks.
- Persistent database volume.
- Appropriate container networks.
- Configurable ports.

Use multi-stage builds.

Run containers as non-root users where practical.

Do not embed credentials in images.

Support development modes:

1. Native frontend and backend with PostgreSQL.
2. Native application with PostgreSQL and optional Redis containers.
3. Fully containerized application.

Ensure Docker Compose service dependencies and readiness are handled correctly.

Provide Windows PowerShell setup instructions.

Include:

- Prerequisites.
- Environment setup.
- Database initialization.
- Backend startup.
- Frontend startup.
- Test execution.
- Demo data loading.
- Shutdown.
- Troubleshooting.

Avoid unnecessary services running continuously.

---

## 30. CI/CD pipeline

Create GitHub Actions workflows.

Backend pipeline:

- Checkout.
- Configure Java.
- Cache Maven dependencies.
- Compile.
- Run unit tests.
- Run integration tests.
- Generate coverage report.
- Build application.

Frontend pipeline:

- Configure Node.js.
- Install locked dependencies.
- Run linting.
- Run type checking.
- Run frontend tests.
- Build production assets.

Additional verification:

- Docker image builds.
- Secret scanning.
- Dependency vulnerability checks.
- Database migration verification.
- End-to-end smoke tests where practical.

Include Linux CI and appropriate Windows compatibility verification.

Use least-privilege workflow permissions.

Do not automatically deploy or publish artifacts without authorization.

Do not push to GitHub without explicit permission.

---

## 31. Demo mode and sample data

Provide a professional demonstration environment.

Create realistic synthetic demo users and groups.

Example groups:

- Goa Trip.
- Apartment Expenses.
- Weekend Friends.
- College Project Team.

Include realistic sample expenses:

- Hotel booking.
- Restaurant bill.
- Groceries.
- Cab fare.
- Electricity bill.
- Movie tickets.

Include:

- Different expense categories.
- Different split methods.
- Multiple group members.
- Outstanding balances.
- Circular debt relationships.
- Completed settlements.
- Pending settlements.
- Monthly spending history.
- Budget examples.

Ensure all demo financial records are mathematically consistent.

Demo data must be generated through valid application logic or a carefully verified seed process.

Use a development-only demo profile.

Do not create publicly usable default credentials in production.

Make the demo easy to reset locally.

---

## 32. Documentation

Create a professional `README.md` containing:

- Project name.
- Project description.
- Problem statement.
- Solution overview.
- Key differentiators.
- Technology stack.
- Features.
- Architecture.
- Dashboard screenshots.
- Database diagram.
- Debt optimization explanation.
- API documentation.
- Local setup.
- Docker setup.
- Testing instructions.
- Benchmark results.
- Security considerations.
- Known limitations.
- Future improvements.

Create a `docs` directory containing:

- `ARCHITECTURE.md`
- `DATABASE.md`
- `API.md`
- `DEBT_OPTIMIZATION.md`
- `FINANCIAL_LEDGER.md`
- `SECURITY.md`
- `CONCURRENCY.md`
- `IDEMPOTENCY.md`
- `CACHING.md`
- `TESTING.md`
- `BENCHMARKS.md`
- `DEPLOYMENT.md`
- `TROUBLESHOOTING.md`
- `INTERVIEW_GUIDE.md`
- `DESIGN_DECISIONS.md`
- `DEMO_GUIDE.md`

Include Mermaid diagrams for:

- System architecture.
- Entity relationship diagram.
- Expense creation sequence.
- Authentication flow.
- Expense splitting workflow.
- Ledger update workflow.
- Debt optimization workflow.
- Settlement confirmation workflow.
- Cache invalidation workflow.
- CI/CD pipeline.

Create screenshots from the actual running application.

Do not use fabricated screenshots.

---

## 33. Interview preparation documentation

Create a comprehensive `INTERVIEW_GUIDE.md` explaining the project from basic to advanced level in very easy language.

Assume the student knows basic Java, DSA and DBMS but needs to understand every internal implementation.

Cover:

### Project fundamentals

- What is SplitSmart?
- What problem does it solve?
- Why did you build it?
- How is it different from a basic Splitwise clone?
- How does the entire application work?
- What are the most important technical features?

### Java and OOPs

- Encapsulation.
- Abstraction.
- Polymorphism.
- Interfaces.
- Collections.
- Priority queues.
- BigDecimal.
- Exception handling.
- Dependency injection.
- Design patterns used in the actual project.

### DSA

- Greedy algorithms.
- Graph representation.
- Heaps.
- Priority queues.
- HashMaps.
- Backtracking.
- Memoization.
- Time complexity.
- Space complexity.
- Greedy limitations.
- Exact versus heuristic optimization.

### DBMS

- Normalization.
- Primary and foreign keys.
- Indexes.
- ACID properties.
- Transactions.
- Isolation levels.
- Deadlocks.
- Optimistic locking.
- Pessimistic locking.
- Database constraints.
- Financial ledger.
- Database migrations.

### Backend development

- REST APIs.
- HTTP methods.
- Spring Boot.
- Spring MVC.
- Spring Security.
- JWT.
- DTOs.
- JPA.
- Hibernate.
- Exception handling.
- Idempotency.
- Validation.
- Pagination.

### System design

- Modular monolith versus microservices.
- Redis.
- Cache invalidation.
- Horizontal scaling.
- Stateless authentication.
- Connection pooling.
- Financial consistency.
- Rate limiting.
- Failure recovery.
- Observability.
- Transactional outbox if implemented.

### Frontend

- React components.
- State management.
- Server state.
- API integration.
- Form validation.
- Responsive design.
- Charts.
- Interactive graph visualization.
- Loading and error states.

### DevOps

- Docker.
- Docker Compose.
- GitHub Actions.
- CI/CD.
- Testcontainers.
- Environment variables.
- Health checks.
- Automated testing.

### Scenario-based questions

Include detailed answers for scenarios such as:

- What happens when two users settle the same debt simultaneously?
- What happens if the database crashes during expense creation?
- What happens if Redis becomes unavailable?
- What happens when the user clicks Add Expense twice?
- What happens if an expense is divided into recurring decimals?
- What happens if a user edits an already settled expense?
- How do you prevent unauthorized group access?
- How do you guarantee financial correctness?
- Does the greedy algorithm always produce the minimum transactions?
- How would you support one million users?
- How would you introduce actual payment processing in the future?
- How would you support multiple currencies?
- How would you detect and repair balance inconsistencies?

Provide at least 100 meaningful project-specific interview questions and answers, including follow-up cross-questions.

Explain actual implementation decisions rather than generic textbook definitions.

Include relevant code snippets from the completed project.

Create:

- 30-second project introduction.
- 1-minute project explanation.
- 2-minute technical explanation.
- 5-minute architecture explanation.
- HR-friendly explanation.
- Technical interview explanation.
- Project demonstration script.

Clearly identify any features that were not implemented.

---

## 34. Resume preparation

Create `RESUME_GUIDE.md`.

Provide concise, ATS-friendly resume bullets based only on verified implementation.

Suggested project positioning:

**SplitSmart — Intelligent Expense Sharing & Debt Optimization Platform**

Java, Spring Boot, React, TypeScript, PostgreSQL, Redis, Docker

Potential resume bullets:

- Developed a full-stack expense-sharing platform with secure authentication, flexible expense splitting and interactive financial dashboards.
- Implemented a priority-queue-based debt optimization engine and bounded exact solver to simplify group settlements while preserving financial balances.
- Designed a transactional financial ledger with idempotent APIs, concurrency control, audit trails and automated reconciliation to maintain financial consistency.
- Established automated testing and CI pipelines using JUnit, Mockito, Testcontainers, Docker and GitHub Actions.

Replace general statements with measured metrics only when supported by actual benchmark or test results.

Never fabricate performance improvements, user counts, accuracy or transaction reduction percentages.

Provide separate resume versions for:

- SDE roles.
- Java backend roles.
- Full-stack roles.
- Fintech engineering roles.

---

## 35. Professional repository structure

Use a clean structure similar to:

```text
SplitSmart/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── features/
│   │   ├── pages/
│   │   ├── hooks/
│   │   ├── services/
│   │   ├── layouts/
│   │   ├── types/
│   │   └── utils/
│   ├── public/
│   ├── package.json
│   └── Dockerfile
├── docs/
├── scripts/
├── benchmarks/
├── .github/
│   └── workflows/
├── docker-compose.yml
├── .env.example
├── .gitignore
├── AGENTS.md
├── PROJECT_SPEC.md
├── IMPLEMENTATION_STATUS.md
├── RESUME_GUIDE.md
├── README.md
└── LICENSE
```

Adjust the structure when justified by maintainability.

Use consistent naming conventions and formatting.

---

## 36. Development execution plan

Implement the project in controlled phases.

### Phase 1 — Foundation

- Environment verification.
- Project specification.
- Architecture.
- Repository setup.
- Backend and frontend initialization.
- Database migrations.
- Base configuration.

### Phase 2 — Authentication and groups

- User management.
- Authentication.
- Authorization.
- Group management.
- Memberships.
- Invitations.

### Phase 3 — Financial core

- Expense splitting engine.
- Expense management.
- Financial ledger.
- Balance calculation.
- Financial invariants.
- Transaction management.

### Phase 4 — Debt optimization

- Greedy priority-queue algorithm.
- Bounded exact solver.
- Optimization comparison.
- Settlement recommendations.
- Algorithm testing.

### Phase 5 — Reliability

- Settlement workflow.
- Idempotency.
- Concurrency control.
- Ledger reconciliation.
- Audit logs.
- Notification reliability.

### Phase 6 — Professional frontend

- Light-theme design system.
- Dashboard.
- Authentication screens.
- Group pages.
- Expense pages.
- Smart Settlement page.
- Interactive debt graph.
- Analytics.
- Settings.
- Mobile responsiveness.

### Phase 7 — Additional features

- Personal expense tracking.
- Budgets.
- Notifications.
- Receipt attachments.
- CSV exports.
- Activity feed.

### Phase 8 — Performance and security

- Redis caching.
- Database optimization.
- Security review.
- Rate limiting.
- Observability.
- Benchmarks.

### Phase 9 — Testing and deployment

- Unit tests.
- Integration tests.
- Frontend tests.
- End-to-end tests.
- Docker builds.
- CI workflows.
- Windows compatibility verification.

### Phase 10 — Final portfolio preparation

- README.
- Architecture diagrams.
- ER diagrams.
- Actual application screenshots.
- Demo data.
- Interview guide.
- Resume guide.
- Final verification.
- Release packaging.

After each phase:

1. Run relevant tests.
2. Fix discovered issues.
3. Update implementation status.
4. Record architectural decisions.
5. Verify completed features.
6. Continue to the next phase unless blocked.

Do not stop after generating the plan.

Continue implementing the actual project files.

If execution limits prevent completion in one session, leave a precise checkpoint with completed work, remaining work, commands and the next implementation step.

---

## 37. Final quality verification

Before declaring the project complete, verify:

- All implemented pages work.
- All buttons perform their intended actions.
- All forms validate correctly.
- All financial calculations are correct.
- Expense split totals always match original amounts.
- Ledger entries remain balanced.
- Debt optimization preserves net balances.
- Settlement recommendations are valid.
- Confirmed settlements update balances correctly.
- Concurrent writes are handled safely.
- Duplicate requests do not duplicate financial records.
- Unauthorized users cannot access protected data.
- Dashboard metrics match actual database data.
- Analytics filters work.
- Notifications work.
- CSV exports work.
- Mobile layout works.
- Loading and empty states work.
- Error handling works.
- Database migrations work.
- Docker builds work.
- Automated tests pass.
- No credentials are committed.
- No unfinished TODOs exist in required features.
- No fake functionality exists.
- Documentation matches implementation.

Create `FINAL_VERIFICATION.md` containing a verification table with:

- Feature.
- Implementation status.
- Verification method.
- Actual result.
- Known limitations.

Clearly distinguish passed, failed, not executed and partially implemented checks.

Do not describe unverified functionality as verified.

---

## 38. Final deliverables

Deliver the complete runnable SplitSmart project containing:

1. Java Spring Boot backend.
2. React TypeScript frontend.
3. Professional premium light-theme dashboard.
4. PostgreSQL database migrations.
5. Redis caching configuration.
6. Secure authentication.
7. Group management.
8. Expense splitting engine.
9. Financial ledger.
10. Greedy debt optimization engine.
11. Bounded exact optimization engine.
12. Interactive debt visualization.
13. Settlement workflow.
14. Analytics and reporting.
15. Personal expense tracking.
16. Budget management.
17. Notifications.
18. Audit logs.
19. Idempotency and concurrency controls.
20. Automated tests.
21. Docker configuration.
22. GitHub Actions workflows.
23. Actual benchmark results.
24. Complete documentation.
25. Actual application screenshots.
26. Interview preparation guide.
27. Resume preparation guide.
28. Windows setup instructions.
29. Final verification report.
30. `SplitSmart.zip` release archive.

Exclude:

- Secrets.
- Real personal financial data.
- `node_modules`.
- Maven build output.
- Temporary files.
- Database volumes.
- Unnecessary binary dependencies.

The final archive must contain everything required to rebuild and run the application using the documented prerequisites.

---

## 39. Non-negotiable engineering rules

- Financial correctness is more important than visual effects.
- Security is more important than convenience.
- Use Java as the core backend language.
- Keep the architecture understandable.
- Avoid unnecessary infrastructure.
- Avoid overengineering simple features.
- Implement real business logic.
- Use meaningful automated tests.
- Never fabricate metrics.
- Never fabricate test results.
- Never expose credentials.
- Never silently discard financial history.
- Never claim greedy optimization is always globally optimal.
- Never claim external payments were processed when they were only recorded.
- Never push code publicly without permission.
- Never introduce paid services without permission.
- Never declare incomplete work complete.

The finished project should demonstrate the engineering maturity of a strong graduate software engineer while remaining explainable by a fourth-year Computer Science student.

Start by inspecting the environment and creating the project specification. Then proceed with actual implementation, testing, debugging, documentation and final packaging.

Build SplitSmart as a complete, polished, reliable and technically defensible software engineering project — not merely a visual prototype.

## Release hardening addendum • 29 December 2026

Preserve the initial requirements and benchmark series above. After the implementation phases, review the eleven original Maven findings, retest with PostgreSQL, Redis and local SMTP, measure business logic coverage against an 80% target, and inspect history query plans. Exercise private categories, reporting comparisons, accessible navigation, both image build paths and production settings locally. Record actual outcomes, skipped work and residual gaps. Prepare a source archive without credentials. Publishing, paid infrastructure and hosted workflows require separate authorization.
