# Release verification • 29 December 2026

Local Windows 11 run with Java 21, Maven 3.9.11, Node 24 and Docker Desktop. Builds and runtime tests ran sequentially to limit pressure on an 8 GB machine. No publication, hosted run or production deployment.

## Counted tests

|Suite|Passed|Failed|Skipped|Line coverage|
|---|---:|---:|---:|---:|
|Java with TEST_POSTGRES=true|23|0|0|697/728 · 95.74%|
|Vitest with V8|13|0|0|242/467 · 51.82%|
|Total|36|0|0|Separate instruments|

The Java count includes eight ApplicationTest scenarios. The standard Docker build also repeats Surefire without Docker integration enabled, so that separate build skips nine Docker-dependent cases. All nine ran in the counted suite. Browser flows, seeded iterations, benchmark samples and repeated Docker runs are excluded from the test count.

Weighted JaCoCo coverage of the financial, identity and request-control subset was **609/632 lines (96.36%)**. Sum LINE_COVERED and LINE_MISSED in backend/target/site/jacoco/jacoco.csv for Ledger, Money, Optimizer, Auth, Account, App, Groups, RequestContext, Throttle, Errors and Personal including nested classes. Other classes such as History and Reports remain in overall coverage. The prior overall baseline was 22%. These numbers measure execution and cannot prove correctness.

Frontend instrumentation covers src TS/TSX excluding tests. Statements 257/502, branches 243/479 and functions 85/219. TypeScript and Vite built successfully. The main bundle was 897.70 kB before compression, triggering a size warning.

## Evidence and boundaries

- ApplicationTest used real PostgreSQL 16, Redis 7 and local Mailpit with the production profile. Cases include rollback and replay, settlement transitions, invitations and membership, category privacy, inbox operations, reset mail and token reuse, audit correlation, password changes, session revocation, receipt access and preview. Health was available and authenticated access to Actuator env was denied. Secure cookie attributes were checked.
- Reliability and browser scripts exercised duplicate submission, outsider denial, concurrent confirmation, payment reversal rules, immutable rows, SQL balance checks, JPEG rejection, rate limit, CORS rejection, cache invalidation, Redis interruption and recovery, database restart and retained state. See docs/DATABASE.md for four execution plans on small synthetic data.
- OSV returned no matches for 127 mapped runtime artifacts, zero unmapped. npm audit returned zero findings. The 11 prior IDs, dependency paths and applicability are in docs/SECURITY_REVIEW.md. These are point-in-time package checks. They exclude base-image OS packages.
- Actionlint 1.7.7 passed check.yml locally. Production Compose configuration validated with temporary environment values. The private TLS example needs an actual certificate and browser validation. Hosted Actions, artifact uploads and the hosted Trivy and Gitleaks jobs have not run.
- The latest optimizer median at 10,000 participants was 33.957 ms and p96 was 45.374 ms. The previous median was 25.578 ms. The five-person case required four greedy transfers versus three exact. These are in-memory timings only. See docs/BENCHMARKS.md for full series.

## Docker and dashboard

Both the standard multi-stage and low-memory stacks passed. The final low-memory run also passed all 19 enforced axe checks. Backend UID 10001 and Nginx UID 101 were verified inside containers. PostgreSQL, Redis, backend and frontend reported healthy. The script checks Actuator and the browser asserts framing, content-type and CSP response headers. PostgreSQL state survived a controlled restart. Redis recovery was tested as a cache. The verifier stops isolated services and preserves volumes.

The first browser pass exposed mismatched SVG button names and an unfocusable mobile report table. The buttons now include the visible initials and selection state. The table region has a name and tab stop. A repeated standard Edge run reported zero axe violations in 19 states covering login, registration, eight workspace screens on desktop and mobile and the mobile expense dialog. Ten states had at least one incomplete rule requiring human judgment. The harness now fails on reported violations.

A visual review of the 16 workspace captures checked layout, spacing and chart placement. Desktop navigation and mobile stacking retained the light theme. Long mobile reports require vertical scrolling and the wide table scrolls horizontally. Keyboard checks cover visible focus, Tab and Escape in selected flows. Browser checks covered graph controls, filters, four downloads, category lifecycle, expense entry, receipts, currency isolation and sign-out. A complete keyboard walkthrough, manual contrast checks for all states and assistive technology testing remain open.

## Traceability

The 1,505 original indexed statements include examples and constraints. There are 13 Gap, 12 Code present and 551 Partial rows. The other labels include documentation and scope, so a percentage derived from these counts would misrepresent acceptance. See IMPLEMENTATION_STATUS.md and REQUIREMENTS_TRACEABILITY.md for details. No production readiness claim is made.
## Native Windows launcher check • 29 December 2026

An offline read-only query on a separate copy of the failed demo cluster found five active expenses, exactly one active Beach lunch, three successful registrations, one initial 401 refresh and no login audit event. The server logged a requested fast shutdown. Two instrumented Edge runs including a cold Vite cache reached the original selector in about 2.3 and 1.6 seconds from navigation. The initial refresh rejection is expected for a fresh browser. The original failure did not recur under instrumentation, so the exact browser-side reason for the missing login remains unknown.

With the updated launcher, direct PowerShell runs of verify.ps1 -Demo and verify.ps1 -Dashboard each passed PostgreSQL, API, UI and proxy readiness. Edge received HTTP 200 for login and expense history with five visible-history records. The Beach lunch summary passed within the unchanged 15-second limit. Closing the first window stopped the stack cleanly. A separate attempt to pipe launcher output into an automated window closer stalled at pg_ctl and was stopped. Use the direct command. Memory was limited but the observed successful runs did not require a longer timeout. This check covers the two headed launch modes only.

## FeatureFlow checkpoint
Separate project in FeatureFlow/. See FeatureFlow/FINAL_VERIFICATION.md and FeatureFlow/PROGRESS.md. SplitSmart application files unchanged.
