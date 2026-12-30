# Local API

Start with the README. The API is served on loopback port 8080. Requests with bodies use JSON. Supply a bearer access token for management calls after authentication. Replace brace expressions with IDs from the workspace. No real credentials appear in these examples.

| Method | Route | Body or result |
|---|---|---|
| POST | /api/auth/register or /api/auth/login | email and password return access and refresh |
| POST | /api/auth/refresh | refresh returns a replacement pair |
| POST | /api/auth/logout | Revokes current session |
| GET | /api/workspace | Account ID, membership rows and pending invitations |
| POST | /api/organizations | name returns id |
| POST | /api/organizations/{org}/projects | name creates three environments |
| DELETE | /api/organizations/{org}/projects/{project} | Archive |
| POST | /api/organizations/{org}/invite | account UUID and role |
| POST | /api/organizations/{org}/accept | Accept own invitation |
| PUT | /api/organizations/{org}/members | account and role |

All routes below start with `/api/environments/{environmentId}`.

| Method | Route | Body or result |
|---|---|---|
| GET | /flags | Current snapshots by key |
| POST | /flags/{key} | version and config. Use version zero on creation. Optional Idempotency-Key UUID |
| GET | /flags/{key}/history | Latest 100 revisions |
| POST | /flags/{key}/evaluate | id and attributes |
| POST | /flags/{key}/simulate | proposed config and sample array of up to 500 visitor contexts |
| GET | /flags/changes | Latest 50 delivered notifications |
| POST | /releases | key, version and plan |
| GET | /releases | Recent plans and states |
| POST | /releases/{id}/{command} | PAUSE, RESUME, ADVANCE, ROLLBACK or CANCEL |
| POST | /releases/{id}/events | id UUID, version, failed boolean and latencyMs integer |
| GET | /releases/{id}/history | Recent observation windows |
| POST | /experiments | key, version, name, hypothesis, metric, minimum and hours |
| GET | /experiments | Studies |
| GET | /experiments/{id} | Ordered arms and intervals |
| POST | /experiments/{id}/cancel | Stop collection |
| POST | /keys | kind SERVER or PUBLIC, optional replace UUID |
| GET | /keys | Active key metadata |
| POST | /keys/{id}/revoke | Disable key |

## Configuration for the advanced editor

```json
{
  "name":"Checkout","type":"BOOLEAN","enabled":true,"killed":false,
  "salt":"checkout-v1","variations":{"off":false,"on":true},
  "off":"off","fallback":"off","requires":{},"individuals":{"blocked-test":"off"},
  "rules":[{"id":"eligible","any":false,"variation":"on","conditions":[
    {"field":"country","op":"IN","values":["IN","GB"]},
    {"field":"version","op":"VERSION_GTE","values":["1.10.0"]}
  ]}],
  "weights":[{"variation":"on","points":1000}],"experiment":false
}
```

For dependencies use a map from flag key to required variation. Use an empty list of values for EXISTS. For an experiment configure at least two weights totaling 10,000 and set experiment true.

An example release plan is `{"stages":[500,2500,10000],"seconds":60,"minimum":100,"errorLimit":0.05,"latencyLimit":500,"consecutive":2,"action":"ROLLBACK","automatic":true}`. Each input event represents one request. Never substitute test traffic for measured production behavior.

## Data plane

Use the X-FeatureFlow-Key header instead of bearer authorization. POST /api/sdk/batch accepts keys, subject with id and string attributes, and expose. It returns values and versions only. Set expose false for public keys. POST /api/sdk/convert accepts key, version, visitor and metric for a previously exposed visitor. Only a server credential may send conversions.

The Java SDK uses synchronous HttpClient and Jackson 3. Batch requests are independent and the bounded fallback map is synchronized. Close after outstanding calls finish. The JavaScript module uses fetch and structuredClone. Each client makes up to three attempts with 100 and 200 ms backoff and a 1.5 second request timeout. Treat fallback values as potentially stale. A 4xx clears cached responses. Do not use the fallback for permissions.

Additional environment routes use the same prefix and bearer authorization.

- GET /reviews returns policy and history. POST /reviews accepts key, version, config and rationale. POST /reviews/{id}/decision accepts approve and comment. POST /reviews/policy takes required. POST /reviews/emergency accepts keys and reason.
- POST /segments stores name, any and conditions. GET /segments lists stored templates.
- GET /lifecycle returns per-flag review signals. Optional configuration metadata accepts description, tags, expires as an ISO date, ticket and archived.

GET /api/environments/{env}/updates accepts the management bearer token and returns text/event-stream. Flag event data includes event_id, flag_key and version. Use fetch with a streaming decoder to avoid query-string credentials. A connection is limited to 65 seconds and the browser reconnects. Each app instance accepts 32 concurrent streams. The server polls the latest 50 durable notifications every three seconds with a membership, archive, session and token expiry check. The UI deduplicates recent IDs. This is a bounded view, not a guaranteed replay mechanism. Reload current snapshots after a gap. No per-connection thread or credential in the URL is required.

Management and authentication mappings also expose versioned /api/v1 routes. Existing unversioned clients remain supported. Use X-Request-ID to correlate responses. For callback configuration and signature checks see SECURITY.md. For client usage see SDK.md.

## Future launches

POST /api/environments/{env}/releases accepts an optional startAt ISO instant, for example 2099-08-10T12:00:00Z. Omit it for immediate launch. A past instant is invalid. Scheduled releases accept only CANCEL. Read the due field as the planned start while SCHEDULED and the next check while ACTIVE. A duplicate open plan returns 409. Required production review blocks direct launches. Use a reviewed draft instead. A changed baseline, lost authority or newly enforced review cancels pending work when due. Use the same environment scope for listing and control.

POST /api/sdk/snapshot accepts the server key header and no payload. See SDK.md for schema and limitations.

## Reviewed rollout contract

Send a Launch body including startAt to POST /api/environments/{env}/releases/drafts. GET the release list and use its review_token as token in POST /api/environments/{env}/releases/{id}/review/{action}. Read a fresh token after every change. The requester can SUBMIT, EDIT, SCHEDULE or CANCEL. Supply a complete replacement launch for EDIT. Replacement invalidates the previous decision. APPROVE and REJECT require a separate authorized reviewer and a nonblank comment. An owner or admin may also cancel a pending plan. A stale token returns 409. After scheduling use the ordinary control endpoint for pause, resume, cancellation and rollback. The worker checks the baseline revision, original actor and reviewer at activation. Server policies still reject direct launches where approval is required.

## Activity, measurements and callbacks

GET /api/environments/{env}/feed returns a bounded list of recent flag changes and activity. Negative IDs identify audit activity. Positive IDs identify outbox notifications. Treat IDs as opaque. The event stream uses the same query and sends flag or activity events. Clients display new events without overwriting an unsaved draft. On reconnection the console reconciles the recent feed. A long disconnect may require a full flag reload.

The release events endpoint accepts optional booleans converted and sdkHealthy in addition to id, version, failed and latencyMs. A missing indicator contributes nothing to that metric's denominator. Window history reports conversion_rate and sdk_error_rate. Error and latency limits still drive the safety decision.

POST to the environment hooks endpoint accepts mode plus a nonempty array named topics. Supported categories are CONFIGURATION, ROLLOUTS, REVIEWS, EXPERIMENTS and SAFETY. Omitting topics selects all. Changing selection cancels queued deliveries excluded by the new settings.
