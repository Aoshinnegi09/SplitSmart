import { execFileSync } from "node:child_process";
import { randomUUID } from "node:crypto";
import assert from "node:assert/strict";
import { setTimeout as wait } from "node:timers/promises";
assert.match(process.env.COMPOSE_PROJECT_NAME || "", /^sscheck[a-f0-9]{8}$/);
function dc(...args) {
  return execFileSync("docker", ["compose", ...args], {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "ignore"],
  }).trim();
}
const sql = (q) =>
  dc("exec", "-T", "database", "psql", "-U", "smart", "-Atc", q);
const redis = (...args) => dc("exec", "-T", "redis", "redis-cli", ...args);
const api = "http://127.0.0.1:8181/api";
async function send(path, token, body, key = randomUUID(), extra = {}) {
  return fetch(api + path, {
    method: body ? "POST" : "GET",
    headers: {
      "Content-Type": "application/json",
      "Idempotency-Key": key,
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...extra,
    },
    body: body && JSON.stringify(body),
  });
}
async function ok(...args) {
  const r = await send(...args);
  assert.equal(r.status, 200, args[0] + " " + r.status);
  const text = await r.text();
  if (text) return JSON.parse(text);
}
async function health() {
  for (let i = 0; i < 80; i++) {
    try {
      if ((await fetch("http://127.0.0.1:8181/actuator/health")).ok) return;
    } catch {}
    await wait(1000);
  }
  throw Error("unhealthy");
}
const password = randomUUID() + "Za8";
const register = (name) =>
  ok("/auth/register", null, {
    name,
    email: name + "@example.test",
    password,
    confirm: password,
  });
const a = await register("DemoA"),
  b = await register("DemoB"),
  c = await register("DemoC");
assert.equal(sql("select bool_and(password like '$2%') from account"), "t");
const team = await ok("/groups", a.token, {
  name: "Verification",
  currency: "EUR",
});
const path = "/groups/" + team,
  entry = path + "/entries";
await ok(path + "/invite?value=demob%40example.test", a.token, {});
await ok(path + "/accept", b.token, {});
assert.equal((await send(path + "/archive", b.token, {})).status, 403);
assert.equal((await send(path, c.token)).status, 404);
assert.equal((await send(entry, c.token, {})).status, 404);
assert.equal(
  (await send(path + "/receipts/" + randomUUID(), c.token)).status,
  404,
);
const get = () => ok(path, a.token);
const total = async () => (await ok("/spending", a.token))[0].total;
const expense = {
  kind: "EXPENSE",
  title: "Breakfast",
  category: "Food",
  date: "2026-01-01",
  amount: 1001,
  payer: a.id,
  mode: "EXACT",
  weights: { [a.id]: 501, [b.id]: 500 },
};
assert.equal(await total(), 0);
const preview = await ok(path + "/preview", a.token, {
  amount: 1001,
  mode: expense.mode,
  weights: expense.weights,
});
assert.equal(preview[b.id], 500);
const id = await ok(entry, a.token, expense);
assert.equal(await total(), 1001);
assert.equal(await total(), 1001);
const keys = () =>
  redis("--scan", "--pattern", "spending::" + team + ":*").split(/\s+/);
assert.equal(keys().length, 2);
assert.match(redis("info", "stats"), /keyspace_hits:[1-9]/);
const fd = new FormData();
fd.set("file", new Blob(["invalid"], { type: "image/jpeg" }), "bad.jpg");
const bad = await fetch(api + path + "/receipts/" + id, {
  method: "POST",
  headers: { Authorization: "Bearer " + a.token },
  body: fd,
});
assert.equal(bad.status, 400);
assert(bad.headers.has("x-request-id"));
assert(!(await bad.text()).includes("javax.imageio"));
assert.equal(sql("select count(*) from receipts"), "0");
assert.equal(
  sql("select count(*) from pg_trigger where tgname='immutable'"),
  "6",
);
let rejected = false;
try {
  dc(
    "exec",
    "-T",
    "database",
    "psql",
    "-U",
    "smart",
    "-v",
    "ON_ERROR_STOP=1",
    "-c",
    "begin; update postings set delta=0; rollback;",
  );
} catch {
  rejected = true;
}
assert(rejected);
console.log(
  "PASS role, outsider, BCrypt, invalid JPEG, immutable rows, aggregate, Redis hit and invalidation",
);
const req = {
  kind: "REQUEST",
  amount: 500,
  payer: b.id,
  receiver: a.id,
  title: "Cash",
};
const pending = await ok(entry, b.token, req);
await ok(entry, a.token, {
  ...expense,
  amount: 200,
  mode: "PERCENT",
  weights: { [a.id]: 5000, [b.id]: 5000 },
  source: id,
});
assert.equal(
  (await send(entry, a.token, { kind: "CONFIRM", source: pending })).status,
  400,
);
await ok(entry, b.token, { kind: "CANCEL", source: pending });
const second = await ok(entry, b.token, { ...req, amount: 100 });
const attempts = await Promise.all(
  [1, 2].map(() => send(entry, a.token, { kind: "CONFIRM", source: second })),
);
assert.deepEqual(attempts.map((r) => r.status).sort(), [200, 404]);
assert.equal((await get()).balances[a.id], 0);
const current = (await get()).events.find(
  (e) => e.kind === "EXPENSE" && !e.outcome,
);
await ok(entry, a.token, { ...expense, source: current.id });
assert.equal((await get()).balances[a.id], 400);
const third = await ok(entry, b.token, { ...req, amount: 400 });
await ok(entry, a.token, { kind: "REJECT", source: third });
const mutable = await get();
assert.equal(
  Object.values(mutable.balances).reduce((x, y) => x + y, 0),
  0,
);
assert.equal(
  sql(
    "select count(*) from (select event from postings group by event having sum(delta)<>0) q",
  ),
  "0",
);
console.log(
  "PASS stale settlement, cancellation, rejection, concurrent confirmation, post-payment revision, zero-sum SQL",
);
for (const [kind, amount] of [
  ["BUDGET", 1000],
  ["SPEND", 801],
  ["SPEND", 199],
  ["SPEND", 5],
]) {
  await ok("/personal", a.token, {
    kind,
    amount,
    category: "Other",
    date: "2026-01-01",
    title: "Private",
  });
}
assert.equal(
  (await ok("/groups", a.token)).alerts.filter((r) =>
    r.message.includes("budget reached"),
  ).length,
  2,
);
assert.equal((await ok("/personal", b.token)).length, 0);
assert.equal(await total(), 1001);
const checks = {
  ledger:
    "select person,sum(delta) from postings join events on event=id where team='" +
    team +
    "' group by person",
  history:
    "select id from events where team='" +
    team +
    "' order by created desc,id desc limit 15",
  spend:
    "select team,sum((body->'entry'->>'amount')::bigint) from events where team='" +
    team +
    "' and kind='EXPENSE' and not exists(select from resolutions where source=events.id) group by team",
  inbox:
    "select id from alerts where person='" +
    a.id +
    "' order by created desc,id desc limit 15",
};
for (const [name, query] of Object.entries(checks)) {
  const result = JSON.parse(
    sql("EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON) " + query),
  )[0];
  function nodes(p) {
    return [
      p["Node Type"] + (p["Index Name"] ? " " + p["Index Name"] : ""),
      ...(p.Plans || []).flatMap(nodes),
    ];
  }
  console.log(
    "PLAN",
    name,
    JSON.stringify({
      ms: result["Execution Time"],
      rows: result.Plan["Actual Rows"],
      hits: result.Plan["Shared Hit Blocks"],
      nodes: nodes(result.Plan),
    }),
  );
}
dc("stop", "redis");
try {
  assert.equal(await total(), 1001);
  await ok(entry, a.token, expense);
  assert.equal(await total(), 2002);
  assert.equal((await get()).balances[a.id], 900);
  assert.equal((await send("/auth/recovery")).status, 200);
} finally {
  dc("start", "redis");
}
await health();
assert.equal(await total(), 2002);
assert(keys().some((k) => k.includes(team)));
dc("restart", "database");
await health();
dc("restart", "backend");
await health();
assert.equal((await get()).balances[a.id], 900);
assert.equal(await total(), 2002);
console.log(
  "PASS budget thresholds, Redis outage write and recovery, PostgreSQL and backend restart",
);
const login = await send("/auth/login", null, {
  email: "demoa@example.test",
  password,
});
const cookie = login.headers.get("set-cookie");
assert(cookie?.includes("HttpOnly") && cookie.includes("SameSite=Strict"));
const first = (await login.json()).token;
const headers = { Cookie: cookie.split(";")[0], "X-Smart": "1" };
assert.notEqual(
  (await send("/auth/refresh", null, {}, undefined, { Cookie: headers.Cookie }))
    .status,
  200,
);
const next = await ok("/auth/refresh", null, {}, undefined, headers);
assert.equal((await send(path, first)).status, 401);
assert.equal((await send(path, next.token)).status, 200);
assert.equal(
  (await send("/auth/refresh", null, {}, undefined, headers)).status,
  401,
);
assert.equal((await send(path, next.token)).status, 401);
const cors = await send("/auth/recovery", null, null, undefined, {
  Origin: "https://example.invalid",
});
assert.equal(cors.headers.get("access-control-allow-origin"), null);
let limited = false;
for (let i = 0; i < 65; i++) {
  if ((await send("/auth/recovery")).status === 429) {
    limited = true;
    break;
  }
}
assert(limited);
console.log("PASS rotation, reuse revocation, header, origin and rate limit");
if (new URL(api).hostname === "127.0.0.1")
  await wait(61000 - (Date.now() % 60000));
