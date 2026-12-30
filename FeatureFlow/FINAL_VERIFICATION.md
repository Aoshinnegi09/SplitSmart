# FeatureFlow local verification · 30 December 2026

**Final acceptance is open.** The 148-file distribution is FeatureFlow.zip beside this report. The SHA-256 digest is in FeatureFlow.zip.sha256. The original distribution is preserved outside the new package under checkpoints/136. Packaging compares every decompressed entry with its source file.

## Scope

The React and TypeScript dashboard manages a Java 21 Spring Boot API. PostgreSQL stores tenant membership, flag revisions, release plans, observations, approvals, experiments, audit events and the transactional outbox. Redis provides cache, throttling and publication. Java and JavaScript clients evaluate online. Server-only offline clients support simple typed decisions and weighted allocations.

[Phase history](PROGRESS.md) covers organization setup, authentication, targeting, reusable segment snapshots, simulation, risk scoring, dependency analysis, telemetry, release protection, version restoration, emergency action, experiments, SDKs, notifications, callbacks and developer tools. [Traceability](docs/REQUIREMENTS_TRACEABILITY.md) covers 58 specification sections and 319 selected line items. It is not an exhaustive requirement-by-requirement signoff. See [security](docs/SECURITY.md), [design](docs/SYSTEM_DESIGN.md) and [test instructions](docs/TESTING.md).

## Local runs

| Suite | Passed | Failed | Skipped | Line coverage | Branch coverage |
|---|---:|---:|---:|---:|---:|
| Maven verify, Java 21 | 18 | 0 | 0 | 792/861 (91.99%) | 505/856 (59.00%) |
| Vitest, five files | 22 | 0 | 0 | 477/666 (71.62%) | 375/563 (66.61%) |
| Java client | 2 | 0 | 0 | Unmeasured | Unmeasured |
| Node client | 2 | 0 | 0 | Unmeasured | Unmeasured |

JaCoCo class CSV totals and Vitest coverage summaries are separate. The browser and many concurrent HTTP checks run inside one ApiTest. Optional store and benchmark switches are outside the skipped-test counters. Earlier compilation and test-selector failures were corrected before the passing runs. Production TypeScript and Vite build passed. Vite ignored a React Flow client directive.

- The last backend run used Edge and 1,461,304 KiB available before Maven. The store JVM was omitted by the 1,480,000 KiB memory guard. A separate store-enabled benchmark run passed with 16 backend tests before the final test-only expansion. The final Edge run also passed without the optional store.
- Browser checks include account and project creation, configuration, targeting, scheduling and cancellation, graph and list rendering, simulation, experiment conversion, synthetic failure, automatic rollback, activity and sign-out. The store run included SDK interruption and reconnection. [Screenshots](docs/screenshots) include desktop, laptop, tablet and phone overview views. The script rejects captured page errors, console errors and failed API responses. Full workflow repetition at every viewport remains open. The approval workflow has component and HTTP coverage. A two-browser approval walkthrough is pending.
- Accessibility evidence includes selected axe checks on sign-in, control names, role queries and viewport checks. Full keyboard, contrast and assistive-technology testing remains open.
- ApiTest races workers for launch, healthy advancement, rollback, telemetry duplicates, approvals, emergency changes and event replay. Two competing flag writes produce success and conflict. Transaction rollback was forced during activation, rollback and outbox delivery. Test results establish scoped SQL consistency. Publication can repeat. No process kill during those transactions was performed.
- SDK tests use a shared Unicode vector, transport failure, stale snapshots, recovery and authorization loss. Context-dependent targeting and studies require online evaluation. Offline decisions can stay stale indefinitely.
- Focused checks include membership and role denials, replay, adaptive password digests, rejected public and revoked snapshot keys, selected headers, oversized payloads, CSV escaping and webhook destination policy. npm audit returned zero vulnerabilities. Hosted CI, Trivy, Java and image vulnerability scanning and a professional security assessment remain outstanding. The archive pattern check only covers selected credentials. External delivery was not attempted.

## Docker and performance

Initial resource check found 2,238 MiB free RAM, 82 GiB free disk, Docker 29.10.1 and all four required ports unused. The two updated images built sequentially. Backend UID 10001 and frontend UID 101 were confirmed. The isolated Compose run began with 854 MiB free. UI and backend health passed. PostgreSQL, Redis and backend restarted, health recovered and both data markers were present. Same-container restart tests do not prove volume recreation, backup restore, hard-crash recovery or graceful draining. Scripts parsed in PowerShell. Clean-host setup and hosted Actions execution remain unverified.

[Measurements](docs/BENCHMARKS.md) report sample sizes, percentiles, throughput, CPU and heap. The stopped-Redis three-request median moved from 781.68 to 13.09 ms. P95 was 183.22 ms. Warm p95 moved from 14.56 to 15.33 ms. Thirty recovered reads all hit cache. No production throughput is implied.

## Windows startup

Use Java 21, Node 24 and Docker Desktop with Linux containers. Extract the archive, enter FeatureFlow and supply FLOW_DB_PASSWORD through the current process environment from a secret manager. Keep the value stable for the database volume.

```powershell
.\scripts\resource-check.ps1
.\scripts\setup.ps1
.\scripts\start.ps1
.\scripts\health-check.ps1
```

Open http://127.0.0.1:5173 and check http://127.0.0.1:8080/actuator/health. PostgreSQL uses 55432 and Redis 56379. Run .\scripts\stop.ps1 when finished. Run .\scripts\verify.ps1 -Browser or .\scripts\demo-verify.ps1 separately with adequate memory.

## Remaining acceptance

Scheduled launches use a saved UTC instant, lock one due row per poll, recheck authority and baseline, and start a fresh monitoring window. Multi-host clock drift, crash timing and scheduler backlog remain untested. Required production review blocks new plans. Reviewed rollout plans, the complete seed dataset, richer lifecycle signals, dashboard workflow coverage, all security controls and full requirement mapping remain open. No remote publication occurred.
