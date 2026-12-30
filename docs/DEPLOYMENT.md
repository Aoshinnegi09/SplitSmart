# Windows, Compose and CI

Use the README instructions for a persistent local deployment with stable secrets. Docker Desktop must be running with Linux containers. Ports default to 8181 and 5175 and can be changed through API_PORT and WEB_PORT. The verification scripts use the defaults.

The default Dockerfiles build from source in stages. The locally exercised memory-saving variant uses Dockerfile.local and already built production assets. From the project root after packaging and providing DB_PASSWORD and JWT_KEY in the environment:

```powershell
docker compose -f compose.yaml -f compose.local.yaml build backend
docker compose -f compose.yaml -f compose.local.yaml build frontend
docker compose -f compose.yaml -f compose.local.yaml up -d --no-build
docker compose ps
Invoke-RestMethod http://127.0.0.1:8181/actuator/health
docker compose -f compose.yaml -f compose.local.yaml stop
```

The isolated verification script uses its own project name. Never reuse its random database settings for a persistent deployment. PostgreSQL initializes credentials once per volume. Back up and restore-test independently before migration. Local mode permits HTTP refresh cookies on loopback. Require HTTPS, secure cookies, a non-superuser runtime role and private Redis before production use. Resolve the dependency findings first.

```mermaid
flowchart LR
 Checkout --> Java21 --> MavenVerify --> Coverage --> Node24 --> ClientChecks --> Compose --> Reliability --> EdgeOrChromium
 Checkout --> Gitleaks
 MavenVerify --> Trivy
```

The workflow builds, tests and scans. It does not publish images or deploy. Hosted execution was not performed. See [production ingress](PRODUCTION.md) and the final verification report for the configurations actually tested. Both the default multi-stage path and the lower-memory Compose override ran locally. The verifier waits for all four container health checks.