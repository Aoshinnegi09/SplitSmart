# Troubleshooting on Windows

Run commands in PowerShell from the FeatureFlow directory. Keep generated credentials and raw logs private.

| Symptom | Check | Recovery |
|---|---|---|
| Docker CLI installed but no engine | docker version | Start Docker Desktop in Linux-container mode if memory permits. Recheck before running Testcontainers. |
| Port in use | .\scripts\resource-check.ps1 | Identify the owner. Stop only your own FeatureFlow services using their original method. Leave unrelated applications running. |
| Low memory | Check available memory after each build | Start with the offline preview and pure tests. Defer running a second JVM and browser together. |
| Flyway cannot connect | Check PostgreSQL health and port 55432 | Use the original FLOW_DB_PASSWORD for the existing volume. The app and tests set UTC. Never delete a database to repair a password mismatch. |
| Compose cannot interpret !override | docker compose version | The isolated test needs support for replacing the volume list. Run native integration tests until a supported version is available. |
| Vite shows API unavailable | Invoke-RestMethod http://127.0.0.1:8080/actuator/health | Start the API, database and Redis. Reload the page after startup. |
| Sign-in fails | Check Redis availability and 429 responses | Wait for the minute limit to reset. Reusing a consumed refresh token revokes the replacement session. Sign in afresh. |
| Environment missing | Check project archive state and invitation acceptance | Ask an organization owner to check membership. Never edit another tenant's identifiers in the database. |
| Save conflict | Compare History to latest Flag inventory | Reload the snapshot and reconcile the draft before saving again. |
| Production save denied | Open Approvals | Check role and review policy. Submit a draft instead of bypassing review. |
| No graph edges | Inspect the saved requires map | Both keys must exist in the same environment. Invalid variations and cycles are rejected. |
| Plan stalls | Open Safety and inspect sample counts, version and due time | A missing window cannot advance. Send actual measurements or labelled demo failures in an isolated nonproduction environment. |
| Recent changes missing | Open Activity, inspect queued and dead counts | Check Redis and reconnect. Review failed delivery causes before replay. The SSE stream is a bounded view. |
| Conversion missing | Inspect the experiment and assigned variation | Check the metric name, study version, server key, exposure and end time. Individual matches are excluded from experiment denominators. |
| Store gives fallback | Check the environment-scoped key and API origin | Use the same key and visitor until reconnection. Check the typed default if the flag is absent. |
| Webhooks unavailable | Check the operator environment variables | Use LOCAL for an isolated example. Do not relax destination checks or log request headers. |
| Archive creation refuses to overwrite | Confirm the checksum sidecar | Preserve the previous pair under a versioned folder before creating a new one. |

For a minimal native check use the following command.

```powershell
Set-Location backend
.\mvnw.cmd '-Dtest=EngineTest,AllocationTest,GuardrailTest,RiskTest,ExperimentTest,HookTest' test
```

If a release remains scheduled, check UTC time, worker backlog and database health. A schedule cancelled on activation can indicate changed permissions, review policy or newer settings. Reload the flag before planning again. If evaluations work but login fails during a Redis outage, login still depends on Redis throttling. Restore Redis and allow a new cache probe after three seconds.
