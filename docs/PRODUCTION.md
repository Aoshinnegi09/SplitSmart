# Private HTTPS deployment example

This is a local reference, with no domain purchase or public listener. Run in PowerShell with Docker Compose supporting !reset and !override. The multi-stage build is the default. The low-memory variant uses the existing packaged outputs. Keep secrets and certificate files outside the checkout.

1. Supply DB_PASSWORD and JWT_KEY through a protected process environment. JWT_KEY is Base64 with at least 32 random bytes before encoding. Keep the same values when restarting the same database. The example Postgres role owns the schema. Before real deployment separate the migration owner from an application role with the minimum DML grants. Do not use the initialization superuser in a shared environment.
2. Point TLS_DIR at a directory with fullchain.pem and privkey.pem readable by the non-root Nginx user. The certificate needs the actual service hostname in its subject alternative names. Restrict private-key read access to the service account. Use a trusted certificate authority and a renewal procedure. The container mounts the directory read-only.
3. Inspect the merged configuration using the quiet validation command below. Avoid printing expanded settings containing credentials. Use an isolated project name and retain backups before migrations.

```powershell
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml config --quiet
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml build backend
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml build frontend
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml up -d --no-build
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml ps
docker compose -p splitsmartsecure -f compose.yaml -f compose.prod.yaml stop
```

The TLS proxy binds the host loopback interface at 8443 and forwards /api/ to the private backend. For example, an internal test certificate valid for localhost can serve https://localhost:8443. The production override removes the direct backend port and enables the prod Spring profile. Forwarded headers are overwritten by Nginx. Only trust these headers with isolated ingress. Restrict internal service network membership. The local container health probe checks the TLS listener without certificate validation. Browser clients must validate the certificate chain and hostname.

Production mode disables Swagger and the API document, exposes only health and denies other Actuator paths. Refresh cookies use Secure, HttpOnly and SameSite Strict. Nginx enforces TLS 1.2 and 1.3, HSTS, a same-origin content policy, frame denial, MIME protections and no referrer. The inline styles exception is required for the chart components. The request log is disabled to avoid query-string PII. Collect service health and correlation IDs via a sanitized observability system.

For real SMTP, configure SPRING_MAIL_HOST, SPRING_MAIL_PORT, MAIL_FROM, authentication and enforced STARTTLS in secret-managed backend settings. No SMTP relay is configured by default. The test suite starts a disposable Mailpit inbox with no external recipients. Do not use it to send real mail. Renew keys only through a planned process that accounts for active sessions. No public deployment has been performed.