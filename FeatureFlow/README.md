# FeatureFlow

FeatureFlow lets teams release a change to a small group, inspect who receives it and restore the previous configuration if telemetry crosses a safety threshold. Try the [guided local demo](docs/DEMO_GUIDE.md) with synthetic visitors.

[Desktop overview](docs/screenshots/overview-desktop.png) · [Mobile](docs/screenshots/overview-mobile.png) · [Dependency explorer](docs/screenshots/dependencies.png) · [Release safety](docs/screenshots/safety.png)

See [system design](docs/SYSTEM_DESIGN.md), [database](docs/DATABASE.md), [SDKs](docs/SDK.md), [troubleshooting](docs/TROUBLESHOOTING.md) and [remaining requirements](docs/REQUIREMENTS_TRACEABILITY.md). Local development only. Final acceptance is open. See the [scheduled release example](docs/screenshots/scheduled.png), [offline SDK guide](docs/SDK.md) and [latest test report](FINAL_VERIFICATION.md).

## Browser preview

In PowerShell from FeatureFlow, run the following sequentially.

```powershell
.\scripts\resource-check.ps1
Set-Location frontend
npm.cmd ci
npm.cmd test -- --maxWorkers=1
npm.cmd run build
npm.cmd run dev
```

Open http://127.0.0.1:5173. The preview works offline after installation. API status requires the backend. Change the visitor and rollout to inspect the cohort. No settings are published.

Allocation hashes project, environment, flag key, salt and visitor in order. Each UTF-8 field starts with its four-byte big-endian byte length. Read the first four SHA-256 bytes as an unsigned big-endian integer modulo 10,000. Include buckets strictly below the rollout in basis points. Increasing the threshold preserves existing members when inputs stay fixed.

## Backend verification

Use Java 21 and Docker Desktop with Linux containers. Close unused applications first. From FeatureFlow run the following with enough free memory for Maven, its test JVM and a disposable PostgreSQL container.

```powershell
.\scripts\resource-check.ps1
Set-Location backend
$env:MAVEN_OPTS='-Xmx144m -XX:ActiveProcessorCount=2'
.\mvnw.cmd test
```

For unit tests alone use ` .\mvnw.cmd -Dtest=AllocationTest test `. After tests finish, supply FLOW_DB_PASSWORD through the process environment from a secret manager. Reuse the same value for the persistent database volume. From FeatureFlow run

```powershell
docker compose up -d --wait
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Check http://127.0.0.1:8080/actuator/health. Registration and login are available. Management calls require a bearer token. Use Ctrl+C to stop each foreground process and `docker compose stop` in FeatureFlow to stop the services while preserving data.

## Windows workflow

Run commands from FeatureFlow in separate PowerShell sessions as needed. Use Java 21, Node 24, Docker Desktop in Linux mode and Microsoft Edge. Review the preflight output before memory-intensive commands. Use the native instructions above or the full container setup below, one at a time. Supply FLOW_DB_PASSWORD in the same process from a secret manager for all Compose operations.

```powershell
.\scripts\resource-check.ps1
.\scripts\setup.ps1
.\scripts\verify.ps1 -Browser
.\scripts\benchmark.ps1
.\scripts\start.ps1
.\scripts\health-check.ps1
.\scripts\stop.ps1
```

The start script builds images sequentially. Stop keeps the database volume. The verification script performs a clean npm dependency install and executes tests sequentially. The browser option requires Edge and enough memory for an ephemeral Spring process, Edge, PostgreSQL and Redis. To run just the preview with installed dependencies use npm.cmd run dev from frontend. Use http://127.0.0.1:5173 and http://127.0.0.1:8080/actuator/health. PostgreSQL uses loopback port 55432 and Redis uses 56379.

## Guides

- [Demo and troubleshooting](docs/DEMO_GUIDE.md)
- [Architecture](docs/ARCHITECTURE.md), [API](docs/API.md) and [security](docs/SECURITY.md)
- [Measurements](docs/BENCHMARKS.md) and [verification](FINAL_VERIFICATION.md)
- [Interview questions](docs/INTERVIEW_GUIDE.md) and [resume bullets](docs/RESUME_POINTS.md)
- [Desktop flag editor](docs/screenshots/flags-desktop.png) and [mobile flag editor](docs/screenshots/flags-mobile.png)

The GitHub Actions definition assumes FeatureFlow is the repository root. It is dormant in the nested workspace. No remote publication has been performed.
