# Security review · 29 December 2026

## Dependency investigation

We compared the original Maven runtime tree with the upgraded executable archive. The old package used Spring Boot 3.5.16, Framework 6.2.19, Security 6.5.11 and Reactor Core 3.7.19. It matched 11 unique OSV advisory identifiers in eight artifacts. An affected version indicates a potential exposure. The application-specific notes below come from reviewing the actual controllers and configuration. They do not claim exploit testing.

We migrated the parent and Maven plugin together to Boot 4.2.1, using its dependency management for Framework 7.1.1, Security 7.2.1, Reactor Core 3.9.1, Jackson 3 and Tomcat 11. We replaced old version pins, moved to the MVC, Flyway and security resource-server starters and updated Springdoc to 3.3.1 and the Testcontainers module. See the [Boot migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide). Java remains 21. Maven resolves these versions in backend/pom.xml. Reproduce with `.\mvnw.cmd dependency:tree`.

|Path|Original dependency path|
|---|---|
|B|starter-mail → starter → spring-boot-autoconfigure and starter-actuator → spring-boot-actuator-autoconfigure|
|W|starter-web → spring-web and spring-webmvc|
|D|starter-mail → spring-context-support → spring-beans|
|S|starter-security → spring-security-web and starter-oauth2-resource-server → spring-security-core|
|R|starter-data-redis → lettuce-core → reactor-core|

The table lists the affected branch present at the checkpoint, inclusive endpoints, and a fixed successor branch from the advisory. Linked records give the other affected ranges. Each listed match cleared in the upgraded OSV query.

|OSV record|Severity|Path and affected versions|Fixed successor|Checkpoint applicability and control|
|---|---|---|---|---|
|[GHSA-qrf8-rpgm-gx6r](https://osv.dev/vulnerability/GHSA-qrf8-rpgm-gx6r)|Critical|B 3.5.0–3.5.16|4.1.3|Path normalization in Boot security matchers could affect authorization. We use explicit routes, deny other Actuator endpoints and check group membership in SQL. Treat matcher changes as security-sensitive.|
|[GHSA-53cv-4frm-9p27](https://osv.dev/vulnerability/GHSA-53cv-4frm-9p27)|High|W web 6.2.0–6.2.19|7.0.9|The affected Jetty reactive adapter is absent. Servlet responses on Tomcat set the Strict cookie explicitly.|
|[GHSA-549f-4rpc-3rw9](https://osv.dev/vulnerability/GHSA-549f-4rpc-3rw9)|Moderate|W web 6.2.0–6.2.19|7.0.9|No EscapedErrors HTML view rendering. The UI consumes JSON and renders text.|
|[GHSA-96vf-qc2m-7q49](https://osv.dev/vulnerability/GHSA-96vf-qc2m-7q49)|High|D 6.2.0–6.2.19|7.0.9|Unbounded list data binding can exhaust memory. DTOs use JSON records, multipart accepts one file and the proxy limits request bodies. Avoid binding untrusted form collections.|
|[GHSA-cqhh-73qg-8434](https://osv.dev/vulnerability/GHSA-cqhh-73qg-8434)|Critical|W MVC 6.2.0–6.2.19|7.0.9|No functional MVC server-sent event endpoints. Notifications are ordinary HTTP reads.|
|[GHSA-j9f9-w8pj-32f8](https://osv.dev/vulnerability/GHSA-j9f9-w8pj-32f8)|Critical|W MVC 6.2.0–6.2.19|7.0.9|No server-rendered fragments sent over event streams.|
|[GHSA-pc63-qcmh-9cmg](https://osv.dev/vulnerability/GHSA-pc63-qcmh-9cmg)|Critical|W MVC 6.2.0–6.2.19|7.0.9|No XsltView or transformation stylesheet route.|
|[GHSA-jvvm-h938-83p5](https://osv.dev/vulnerability/GHSA-jvvm-h938-83p5)|Moderate|S web 6.5.0–6.5.11|7.1.3|No ELRequestMatcher. Matchers use literal patterns and no caller-supplied expressions.|
|[GHSA-vj7f-9q44-g5xv](https://osv.dev/vulnerability/GHSA-vj7f-9q44-g5xv)|Moderate|S core and web 6.5.0–6.5.11|7.1.1|The authentication boundary uses Spring Security. Affected comparisons could not be ruled out solely by code review. Upgraded both modules together.|
|[GHSA-5jp2-w3vg-5w3x](https://osv.dev/vulnerability/GHSA-5jp2-w3vg-5w3x)|Moderate|R 3.5.7–3.7.19|3.8.7|No direct fair-backpressure bufferTimeout use. Redis is reached via the blocking template and has timeouts. Transitive exposure was possible.|
|[GHSA-p9xf-3946-vr35](https://osv.dev/vulnerability/GHSA-p9xf-3946-vr35)|Moderate|R 3.5.0–3.7.19|3.8.7|No direct fair-backpressure windowTimeout use. Redis reporting degrades to database reads.|

## Verification and residual risk

The packaging plugin embeds org.springframework.boot:spring-boot-jarmode-tools. Its version comes from the nested JAR name. audit.ps1 maps this coordinate even when it is absent from the ordinary local artifact folder. The first upgraded scan mapped all 127 BOOT-INF/lib JARs with zero OSV matches. The audit sends only Maven coordinates and versions. No ignore list or suppression is used. A point-in-time advisory check does not prove the absence of vulnerabilities.

- ApplicationTest runs the prod profile against fresh PostgreSQL, Redis and a disposable Mailpit server. Recovery sends a one-use token to a synthetic address. Password replacement revokes sessions. A repeated token fails. No SMTP relay or real recipient is used.
- Security events record action, status, timestamp, request UUID and available authenticated actor. The request filter does not store submitted body, query string, credentials, token or email. Refresh replay has a distinct action. Failed login may have no actor. Audit persistence failures are counted and logged with a correlation ID. This best-effort log cannot guarantee delivery during database failure.
- JWT expiration, family rotation, receiver-only settlement, cross-account access, rollback, duplicate submission and invalid image handling are checked by integration tests. Servlet CSRF middleware remains disabled for bearer endpoints. Cookie refresh additionally requires a custom header and Strict cookie. Cross-site writes are rejected. The dual local and Redis throttles use the request address. Trust forwarded headers only behind the isolated proxy.
- HTTPS ingress is a deployment example. Supply a restricted database runtime role, monitored backups, certificate rotation, SMTP credentials and validated proxy settings separately. No formal external penetration test was conducted.