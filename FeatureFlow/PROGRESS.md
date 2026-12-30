# FeatureFlow progress

The 108-file package is preserved in checkpoints/108. These entries describe the expanded local implementation. See docs/REQUIREMENTS_TRACEABILITY.md for open acceptance criteria.

| Phase | Work and evidence |
|---|---|
| 0 | Checked host memory, disk, ports and Docker. Kept heavy jobs sequential. |
| 1 | Java 21 service, React console, PostgreSQL migrations through V10 and Redis integration. MigrationTest passed. |
| 2 | Rotation families, membership controls and request limits. ApiTest exercises authorization and replay. |
| 3 | Deterministic engine, target editor, segment snapshots, cycle checks and revisions. EngineTest and live targeting passed. |
| 4 | Versioned snapshot cache, events, retry handling and notifications. Redis failure measured locally. |
| 5 | Progressive steps, production review, emergency action, risk, simulation and dependency navigation. RiskTest and browser checks passed. |
| 6 | Synthetic telemetry triggered rollback. Live checks cover restored settings and activity. GuardrailTest passed. |
| 7 | Study assignment, conversion and statistical checks. Lifecycle indicators include edit age and expiry. |
| 8 | Both SDK suites passed. Store interruption exercises cached and default values. |
| 9 | Responsive pastel console, lazy React Flow graph, overview and safety screenshots. TypeScript build and Vitest passed. |
| 10 | Local HTTP measurements, coverage and Compose restart checks. See FINAL_VERIFICATION.md for boundaries. |
| 11 | Guides, screenshots, 150 numbered questions and verified packaging workflow. Final acceptance remains open. |

## Hardening from the 136-file archive

- Phase 0. Validated the prior digest and preserved the complete archive under checkpoints/136. Host had 2,238 MiB RAM and 82 GiB disk free. Docker was available. All four required ports were clear.
- Phases 1–3. V11 database migration, unauthorized snapshot denials, role and renewal UI tests, typed targeting boundaries and API request-size regression coverage.
- Phase 4. Added Redis timeouts and a three-second cache circuit breaker. Exercised pause, recovery, stop, outbox failure, rollback and concurrent replay.
- Phases 5–7. Added scheduled launches, cancellation, stale checks, concurrent workers, transaction interruption tests and idempotent emergency overrides. Tested study cancellation and review decisions.
- Phase 8. Java and Node trusted offline evaluation for simple decisions. Shared vector, service interruption, stale revision, recovery and revocation tested.
- Phase 9. Added local time-zone scheduling, input validation and browser automation. Expanded frontend tests for accessibility, audit, workspace, graph, SSE and approval actions.
- Phase 10. Rebuilt images sequentially, passed Compose health and restart checks. Local npm audit reported zero vulnerabilities. Hosted CI remains unrun.
- Phase 11. Updated benchmark tables, architecture notes, requirements evidence and study guide. Acceptance remains open.
