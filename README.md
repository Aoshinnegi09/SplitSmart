# SplitSmart

**Share expenses. Simplify debts. Settle smarter.**

A group trip can leave everyone with receipts and a long list of repayments. SplitSmart allocates each expense to the smallest supported currency unit, keeps a history of corrections and suggests transfers that preserve each member's balance. The recipient must confirm a payment recorded outside the app.

![Dashboard showing synthetic trip expenses](docs/dashboard.png)

[Settlement graph](docs/settlement.png) · [Mobile dashboard](docs/mobile.png) · [Verification and limitations](FINAL_VERIFICATION.md)

## Run a Windows demo

Use PowerShell, Java 21, Node 24, PostgreSQL 16 installed under Program Files and Microsoft Edge. Unzip to a short writable path. From the project root run the following commands.

```powershell
Set-Location backend
.\mvnw.cmd package
Set-Location ../frontend
npm.cmd ci
npm.cmd test
npm.cmd run build
Set-Location ..
.\verify.ps1 -Demo
```

For everyday use after building, run `.\verify.ps1 -Dashboard` directly in PowerShell. It checks PostgreSQL, Spring health, the built React page and the API proxy, creates sample data and opens the signed-in dashboard. Keep PowerShell open. Close the Edge window to stop. Each launch uses a fresh sample database. Changes do not carry over. Rebuild the frontend after editing its source.

The demo starts a fresh local database on 5544, Spring on 8181 and Vite on 5175. It opens a synthetic account in Edge. Close the demo window to stop. Running the script without switches performs headless integration checks and refreshes the screenshots. All modes disable Redis for the isolated local run. Do not use this configuration for real financial data.

## Persistent local deployment

With Docker Desktop running, inject DB_PASSWORD and JWT_KEY from a secret manager into the PowerShell process. Use a stable database password and a Base64-encoded random key of at least 32 bytes. Run `docker compose up --build -d`, wait for http://127.0.0.1:8181/actuator/health and open http://127.0.0.1:5175. Register separate accounts before inviting members by email. Run `docker compose down` to stop while retaining the database volume. The [low-memory Compose variant](docs/DEPLOYMENT.md) passed local deployment, Redis failure and recovery, and restart checks. The standard multi-stage stack also passed the HTTP, recovery and browser suites locally. Hosted CI has not run. For a private TLS example see [production configuration](docs/PRODUCTION.md).

For manual development, create a PostgreSQL database named smart owned by smart on 5544. Start Redis on 6381. Set DB_PASSWORD, JWT_KEY and APP_MODE=local in the backend terminal. Run `.\mvnw.cmd spring-boot:run` under backend and `npm.cmd run dev` under frontend. Recovery requires SMTP configuration described in [Security](docs/SECURITY.md).

## How it works

- React 19, TypeScript, Vite, Tailwind, React Router, React Hook Form, Zod, TanStack Query and Recharts provide the client.
- Spring Boot 4.2.1, Spring Security, JDBC, JPA, Flyway and PostgreSQL implement the API. Redis supports reporting and authentication throttling.
- Groups support invitations, roles, expenses, corrections, JPEG receipts, alerts and archival. Private spending and monthly budgets are separate.
- Equal, exact, percentage and weighted splits use integer minor units in INR, EUR or USD. The ledger checks each group against its posting history.
- Two priority queues compute a fast settlement. Bounded backtracking can prove a minimum for small groups. At 10,000 participants the original local greedy planning benchmark recorded a median of 25.578 ms with coverage instrumentation. See [method and limits](docs/BENCHMARKS.md).

## Reference

[Architecture](docs/ARCHITECTURE.md) · [Database diagram](docs/DATABASE.md) · [API](docs/API.md) · [Algorithms](docs/DEBT_OPTIMIZATION.md) · [Ledger](docs/FINANCIAL_LEDGER.md) · [Testing](docs/TESTING.md) · [Deployment](docs/DEPLOYMENT.md) · [Troubleshooting](docs/TROUBLESHOOTING.md) · [Interview guide](docs/INTERVIEW_GUIDE.md) · [Resume guide](RESUME_GUIDE.md)

## Verification status

[Requirements matrix](REQUIREMENTS_TRACEABILITY.md) · [Security review and dependency remediation](docs/SECURITY_REVIEW.md) · [Handoff](HANDOFF.md)

Run `.\verify-compose.ps1` after building both applications for the isolated Docker test, or see [the test instructions](docs/TESTING.md). The application-level tests use disposable PostgreSQL, Redis and Mailpit. Use `npm.cmd run coverage` for frontend coverage. See [verification](FINAL_VERIFICATION.md) for measured results and remaining operational limits.

[Analytics](docs/analytics.png) · [Groups](docs/groups.png) · [Expenses](docs/expenses.png) · [Personal](docs/personal.png) · [Notifications](docs/notifications.png) · [Settings](docs/settings.png) · [Mobile settlement](docs/mobile-settlement.png)
