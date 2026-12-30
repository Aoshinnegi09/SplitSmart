# HTTP API

Swagger UI runs at http://127.0.0.1:8181/swagger-ui/index.html. Requests use JSON except multipart receipt upload. Prefix every route below with /api. Authenticated requests use Bearer access tokens. Keep the refresh cookie in the same browser origin. Financial POSTs require an Idempotency-Key UUID.

|Method|Path|Purpose|
|---|---|---|
|POST|/auth/register, /auth/login|Name, email, password and confirm on signup. Login needs email and password|
|POST|/auth/refresh, /auth/logout|Send X-Smart equal to 1 with same-origin cookie|
|GET|/auth/recovery|Whether SMTP recovery is configured|
|POST|/auth/forgot, /auth/reset|Request by email, redeem token with new password|
|POST|/profile, /password, /revoke|Update name and notifications, change password or revoke sessions|
|GET, POST|/groups|List memberships and alerts or create with name, optional currency, description and icon|
|POST|/groups/{id}/{action}|invite, rename, promote and remove take a value query parameter. Other actions are accept, decline, leave and archive|
|GET|/groups/{id}?exact=true|Members, activity, balances and settlement plan|
|POST|/groups/{id}/entries|Create financial event|
|POST, GET|/groups/{id}/receipts/{event}|Attach a JPEG file or read it as a group member|
|GET, POST|/personal|List private records or add SPEND or BUDGET|
|GET|/spending|All-date group totals|
|POST|/alerts/read|Mark current user's alerts read|

An EXPENSE uses title, category, date (ISO), amount (integer minor units), payer UUID, mode and weights keyed by participating UUIDs. Add source to replace an existing expense. VOID references source alone. REQUEST requires payer, receiver, amount, title (payment method) and optional notes. CONFIRM, REJECT and CANCEL reference the pending source UUID. See frontend/smoke.mjs for executable examples.

Invalid input generally yields 400. Expired credentials yield 401, forbidden administrative actions 403 and unavailable memberships or consumed requests 404. A reused key with a different body currently yields 404.

POST /api/groups/{id}/preview accepts amount, mode and weights. It requires membership and checks every participant. POST /api/alerts/{id}/read changes one alert belonging to the caller. The collection read action marks all read. Group creation accepts currency INR, EUR or USD with INR as default. Report rows include team currency. All four CSV exports are local downloads based on authenticated API results.

Validation responses include status, code, message, timestamp and correlationId for handled MVC errors. The X-Request-ID response header is assigned before authentication. Some filter-level errors have empty bodies.

## History and private categories

GET /api/history/expenses, /api/history/activity, /api/history/private and /api/history/alerts return rows, total and page. Use team for both team routes. Optional parameters are zero-based page, size (1–100), q, category, start, end and sort (Newest, Oldest or Largest). Date endpoints are inclusive. Text filters search titles. Sort keys are selected from fixed SQL expressions with UUID tie breaks. The browser uses 15-row pages. GET /api/groups?compact=true returns an unread count without fetching all alerts.

GET /api/categories returns only the current account's labels. POST /api/categories creates a name. POST /api/categories/{id} accepts name and archived for rename, archive or restore. Personal entries can include categoryId and a category label. The server resolves ownership and label at write time. The compatibility routes for full reports remain available.