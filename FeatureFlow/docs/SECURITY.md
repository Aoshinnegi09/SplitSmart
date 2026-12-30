# Security scope

Development only. The application binds to loopback. Keep PostgreSQL and Redis loopback-bound. Use TLS before sending credentials over a network. Treat database backups, test reports and browser traces as private. Never commit credentials, environment files or SDK key material.

Passwords use BCrypt with cost 12. Registration and login accept 12 to 72 characters capped at 72 UTF-8 bytes. Access tokens expire after five minutes with the decoder's clock tolerance. Signing keys are ephemeral per JVM, so restart invalidates access tokens. Refresh tokens are random, stored as SHA-256 digests, consumed atomically and constrained to the original 24-hour expiry. A logout deletes the session. The frontend holds both values in memory. Refreshing the page clears the browser's copy. A stolen token may remain useful until invalidation. This design does not support independent signing instances.

The API accepts explicit credentials in headers or JSON. No authentication cookies are used. API CSRF checks are excluded under this assumption. No cross-origin allowlist is enabled. The Vite proxy is for local development. IP throttling uses Redis and can group all proxied clients into one bucket. When Redis is unavailable login and refresh may fail. Concurrent refresh can invalidate an earlier token. Browser script compromise can expose in-memory credentials.

Owners invite by account UUID and can assign roles other than owner. Owners and administrators create projects and issue SDK keys. Viewers can read environment settings. Developers cannot write production settings. The release manager can change flag settings in any environment. An optional production policy requires a second reviewer for configuration publication and requires reviewed plans for progressive delivery. Owner changes to the policy are not independently reviewed.

SDK credentials are random and stored by digest. Rotate by creating a replacement with the old ID in the same transaction. Browser keys only return evaluated values. They allow untrusted callers to choose input attributes and inspect values across their environment. Never use flags as access control or to distribute secrets. Public allowlisting per flag is still needed. Server keys can record experiment exposures and conversions. Revocation blocks new requests. Cached fallback values may persist for up to one minute during transport failures.

## Checks still required before public use

Review request-body limits, XSS and CSP, registration abuse, sensitive error handling, refresh family revocation, issuer key rotation, telemetry quotas, data retention and dependency advisories. Validate all roles across all endpoints. Exercise Redis outages, concurrent writes and retries. Test cleanup and restore. Keep public deployment disabled until reviewed.


## Session and delivery boundaries

V10 tracks refresh families. Reusing a consumed refresh credential revokes the replacement family. An issued access token can still work until expiry. Request controls include a 256 KiB body limit and restrictions on chunked and multipart input. Review proxy enforcement before deployment.

Keep callbacks OFF or LOCAL during development. HTTPS requires operator configuration with FLOW_HOOK_ENVIRONMENT, FLOW_HOOK_URL and FLOW_HOOK_SECRET. Use a dedicated secret of at least 32 characters. The restricted receiver uses a public IPv4 literal, standard HTTPS and no redirects. Verify X-Flow-Signature against HMAC-SHA256 over X-Flow-Timestamp, a dot and the exact UTF-8 body. Reject stale timestamps and deduplicate event IDs. No external receiver was contacted. Contextual snapshots require a server key and the opt-in header. The endpoint also rejects requests with Origin or Sec-Fetch-Site. These headers are a browser safeguard. Authorization depends on the key. Treat every server key as permission to read targeting rules and individual IDs.

## Hardening review and regression scope

| Area | Evidence | Residual work |
|---|---|---|
| Authentication and JWT | Identity.java and FeatureFlow.java, ApiTest registration, digest storage, logout and replay | Clock-bound expiry and signing-key rollover across instances |
| Roles and tenant boundaries | Flags.scope checks membership, ApiTest viewer and self-review denials, concurrent decisions | Exhaustive endpoint by role and object matrix |
| SDK keys | Sdk.java stores digests, validates server role, rejects revoked and public snapshot calls | SDK decisions may remain stale until configured expiry. Copies held outside the SDK cannot be revoked. |
| Abuse controls | Identity uses Redis throttles. Hardening rejects large API bodies. ApiTest submits an oversized synthetic body | Verify limits behind reverse proxies, including forwarded address policy |
| Browser | Header credentials, restricted origins, frame policy, React escaping and spreadsheet export tests | CSP on static assets, browser extension risk, comprehensive accessibility and injection review |
| Persistence | JDBC bound values, version checks and transaction tests | Independent review of all SQL and restore procedures |
| Hooks | HookTest exercises destination policy. Operator-defined addresses only | Verify all special-use address ranges, restricted egress and receiver replay handling before enabling HTTPS |
| Sensitive data | No secret values in snapshot fixtures. Server keys stay out of browser integration code | Review log retention, diagnostics and shared CI artifacts before publication |
| Containers and dependencies | Runtime UID inspection, npm audit and workflow configuration | Hosted Trivy, Java advisory and full image scan outstanding |

Do not use disconnected snapshots for mandatory emergency overrides. Keep browser and server clients separate. A compromised trusted server can read all simple flag values in its key's scope.

## Signing key rollover

The operator can provision FLOW_HOOK_PREVIOUS_SECRET alongside a new FLOW_HOOK_SECRET before a restart. The receiver should temporarily accept either key. X-Flow-Signature uses the current key. X-Flow-Previous-Signature uses the previous key over the identical timestamp and body. Remove the previous value after all receivers validate the new signature. Both must stay out of client code and reports. Dual signing is opt-in and does not send keys over the network. No external callback was used for verification.
