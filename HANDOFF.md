# SplitSmart handoff • 29 December 2026

Read FINAL_VERIFICATION.md for the local results, IMPLEMENTATION_STATUS.md for outstanding acceptance items and docs/SECURITY_REVIEW.md for dependency decisions. The project remains local. No push, public deployment or hosted workflow was initiated.

Use Java 21 and PowerShell. Follow docs/TESTING.md for the counted suites before running verify-compose.ps1. The default path copies the packaged JAR and built frontend. Use -Standard to rebuild from source. Run one stack at a time. The verifier uses unique sscheck project names, ephemeral configuration and synthetic data. It stops its containers and retains volumes. Preserve existing user volumes and keep credentials out of source and logs.

Flyway V6 adds security events and private categories. Back up any existing database before migration. Validate recovery from backup, role permissions, HTTPS and SMTP in the intended environment. See docs/PRODUCTION.md. Review unresolved matrix rows before asserting full compliance. Obtain approval before publishing or starting hosted workflows.

The source release is SplitSmart.zip beside this file in the working directory. Compare Get-FileHash .\SplitSmart.zip -Algorithm SHA256 with the separately reported digest. Build outputs, caches, live configuration and the archive itself are excluded.
## Native Windows dashboard

From the extracted project with built JAR and frontend/dist, run .\verify.ps1 -Dashboard directly in PowerShell. Keep the console open and close Edge to stop. This mode uses sample data in a new database on every run. It omits negative API cases, duplicate/reversal exercises and browser regression navigation. Use -Demo for the original API exercises and headed dashboard, or no switches for the headless suite. Headed modes serve built assets with Vite preview, check the proxy and submit the validated form via requestSubmit. Rebuild after source edits. Inspect the latest .cache/pg*-logs directory for process logs. See FINAL_VERIFICATION.md for the original failure evidence.

## FeatureFlow checkpoint
Separate project in FeatureFlow/. See FeatureFlow/HANDOFF.md and FeatureFlow/PROGRESS.md. SplitSmart application files unchanged.
