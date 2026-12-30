# Security model

```mermaid
sequenceDiagram
 Browser->>Auth: Email and password over HTTPS
 Auth->>PostgreSQL: Verify BCrypt hash and create session
 Auth-->>Browser: JWT and HttpOnly cookie
 Browser->>API: Bearer token
 API->>PostgreSQL: Check session and membership
 Browser->>Auth: Refresh cookie and X-Smart header
 Auth->>PostgreSQL: Consume digest and issue new session
```

BCrypt cost is 12. A signed access token lasts 15 minutes. A refresh cookie lasts seven days, is HttpOnly, Strict and Secure outside local mode. Only its digest is stored. Logout deletes that session. Password changes and global revocation delete all sessions. Old refresh values fail after rotation. Retrying a consumed refresh value revokes its session family. Concurrent refreshes in separate tabs can trigger the same protection.

Set JWT_KEY from at least 32 random bytes encoded in Base64. Inject DB_PASSWORD through the environment. Never log auth headers, reset codes, database credentials, request bodies or invitation query strings. Enable recovery with SPRING_MAIL_HOST, MAIL_FROM and the SMTP transport's TLS and authentication settings. Codes expire after 15 minutes. Generic responses limit disclosure, although SMTP timing can differ.

Require TLS, a restricted database role, protected Redis, trusted proxy configuration, per-user rate limits, backups and a security review before public use. The local Compose configuration assumes loopback. No real money changes hands. JPEG uploads are limited to one per expense, 1 MiB before and after re-encoding, and 6 million pixels. Only the creator uploads and authorized group members read.

See [the security review](SECURITY_REVIEW.md) before running outside a development environment.
V6 protects security_events against edits and deletions. RequestContext correlates outcomes with a UUID. Anonymous failures can lack a user ID. The audit sink is best effort. See SECURITY_REVIEW.md for dependency paths and PRODUCTION.md for the TLS example.
