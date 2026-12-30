# Test map

Use a PowerShell prompt from FeatureFlow. Run scripts/resource-check.ps1 before builds. Run one step at a time. Never pass real user data to the test tools.

| Command | Coverage |
|---|---|
| From frontend, npm.cmd ci then npm.cmd run build | Lockfile install, strict TypeScript and Vite bundle |
| From frontend, npm.cmd test -- --maxWorkers=1 | Allocation boundaries, Unicode vector, statistical checks |
| From frontend, node smoke.mjs | Offline registration UI toggle, preview slider, responsive checks and screenshots |
| From backend, .\mvnw.cmd test | Domain tests and real container integration |
| From backend, .\mvnw.cmd '-Dflow.browser=true' test | Adds signed-in browser and live JS SDK exercise using the built frontend |
| From backend, .\mvnw.cmd '-Dtest=EngineTest,GuardrailTest,ExperimentTest,RiskTest,AllocationTest' test | Container-free domain suite |
| From backend, .\mvnw.cmd -f ../sdk/java/pom.xml test | Java client against a temporary loopback HTTP server |
| From FeatureFlow, node --test sdk/javascript/client.test.mjs | JavaScript SDK against stubbed fetch |
| From FeatureFlow, .\scripts\benchmark.ps1 | Timed local allocation path. Replaces the local benchmark report |
| From FeatureFlow, .\scripts\package.ps1 | Create a fresh source archive and verify each entry digest. Refuses to replace an existing archive |

For a disposable full-stack smoke test, use a recent Docker Compose with !override support. The following commands build sequentially. The test script creates a unique project, starts services one by one and removes its temporary containers and network in a finally block. Its PostgreSQL data lives on a temporary memory filesystem. No persistent database volume is used.

```powershell
docker build --tag featureflow-backend:local backend
docker build --tag featureflow-frontend:local frontend
.\scripts\compose-smoke.ps1
```

Edge is the default browser. For Chrome set BROWSER_CHANNEL to chrome only in the current process. The live browser harness routes built index.html and local assets through Playwright and sends API requests over HTTP to the running application. It exercises the backend independently of Vite proxy or nginx configuration.

A single ApiTest method contains multiple operations and assertions. Count it once. No coverage percentage or production capacity claim is inferred from test counts. For investigation, inspect the test summary files under target/surefire-reports locally. Do not share raw environment dumps or test reports without reviewing them for secrets.

Run scripts/demo-verify.ps1 after frontend dependency installation to include the store and local HTTP measurements. The store requires an additional JVM. The test runner counts the browser checks inside ApiTest. Use npm.cmd run coverage in frontend for Vitest coverage separately. Browser interaction is outside those counters.

The hardening run uses Docker pause and unpause only on an isolated Redis test container. It checks blocked reads, bypass and recovery, then stops the container for the historical benchmark. A Java CyclicBarrier releases two callers together. TransactionTemplate rolls back simulated interruptions before commit. These tests do not inject OS crashes. Verify Java 21 and a Docker engine supporting pause before running. The Node local benchmark is node sdk/javascript/benchmark.mjs.

## Separate worker JVMs

Set -Dflow.crash=true on Maven verify. Only run this switch with the isolated integration test database. ApiTest starts flow.CrashWorker with a 72 MiB heap and a private pipe carrying temporary connection details. Each worker executes the same scheduler or delivery code in an explicit database transaction, checks its uncommitted state, signals the parent, then exits with code 73 without committing. The parent runs a competing service call while the row is locked, then checks state and retries after exit. Only the disposable worker halts. These tests do not terminate Docker Desktop or other Java processes. Redis publication may repeat. The unique notification event ID prevents a second stored row. This is a process-boundary test of the worker code, not a full multi-host deployment.
