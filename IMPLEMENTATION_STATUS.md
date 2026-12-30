# Implementation status • 29 December 2026

The existing light dashboard, Java API, React client, financial event model and PostgreSQL migrations remain in place. V6 is additive. Back up the database and test migrations against a private copy before upgrading an existing installation.

|Area|Current behavior|Evidence|
|---|---|---|
|Runtime|Boot 4.2.1 dependency management and mapped loader tools|docs/SECURITY_REVIEW.md|
|Money|Exact minor-unit allocation, transaction replay, reversals, recipient decisions and locking|ApplicationTest and reliability.mjs|
|Identity|Session rotation, reset via SMTP, immutable security outcomes with request IDs|Mailpit and production-profile tests|
|Data|Bounded history endpoints, grouped SQL, batched Redis reads and writes, batched ledger changes|History, Reports, Ledger and docs/DATABASE.md|
|Personal|Private category creation, renaming, archive and restore|ApplicationTest and smoke.mjs|
|Reporting|Previous equal-length period, exports, interactive graph and totals|report tests and browser checks|
|Delivery|Non-root images, local proxy, TLS overlay and workflow|FINAL_VERIFICATION.md|

## Open acceptance items

The full original specification remains partially verified. Some views still need complete snapshots. History endpoints page results, while reconciliation scans financial history. Activity ranking, direct inbox destination links, a standalone DTO mapper layer, comprehensive field-specific errors and app-wide error boundaries remain gaps. Group type presets and the optional outbox lack dedicated implementations. See REQUIREMENTS_TRACEABILITY.md for row-level qualifications.

Public operations still require external SMTP and TLS validation, restricted database permissions, monitoring, backup restoration exercises and representative load tests. Manual screen-reader testing, exhaustive control review and hosted CI remain open.