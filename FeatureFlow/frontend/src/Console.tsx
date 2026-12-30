import { lazy, Suspense } from "react";
const Network = lazy(() => import("./Network"));
import { useEffect, useRef, useState } from "react";
import {
  Activity,
  ArrowUpRight,
  BookOpen,
  Boxes,
  ChartNoAxesCombined,
  ChevronRight,
  Flag,
  FlaskConical,
  GitBranch,
  History,
  KeyRound,
  LayoutDashboard,
  Radio,
  RefreshCcw,
  Search,
  ShieldCheck,
  SlidersHorizontal,
  Webhook,
  Workflow,
  Zap,
  HeartPulse,
  ClipboardCheck,
} from "lucide-react";
import { FlagPanel, type Run } from "./Flags";
import { Audit, Limits } from "./Audit";
import { Updates } from "./Updates";

type Snapshot = import("./Flags").Snapshot & {
  version: number;
  config: {
    name: string;
    enabled: boolean;
    killed: boolean;
    type: string;
    metadata?: { archived: boolean; tags: string[]; expires?: string };
    requires: Record<string, string>;
  };
};
type WindowRow = {
  observed_at: string;
  result: string;
  error_rate: number | null;
  p95: number | null;
  flag_key: string;
  samples: number;
  synthetic: boolean;
};
type Release = {
  id: string;
  flag_key: string;
  version: number;
  state: string;
  due: string;
  stage: number;
  plan: string;
};
type Overview = {
  flags: Record<string, Snapshot>;
  hours: { bucket: string; sdk: number; playground: number }[];
  activity: {
    event: string;
    subject: string;
    id: number;
    at_time: string;
    actor: string;
  }[];
  summary: {
    studies: number;
    active: number;
    pending: number;
    queued: number;
    dead: number;
  };
  windows: WindowRow[];
  releases: Release[];
  traffic: {
    source: string;
    reason: string;
    flag_key: string;
    total: number;
    last_seen: string;
  }[];
};
const nav = [
  ["Overview", LayoutDashboard],
  ["Feature flags", Flag],
  ["Targeting", SlidersHorizontal],
  ["Dependencies", Workflow],
  ["Simulator", FlaskConical],
  ["Rollouts", GitBranch],
  ["Safety", HeartPulse],
  ["Studies", ChartNoAxesCombined],
  ["Lifecycle", Boxes],
  ["Approvals", ClipboardCheck],
  ["Activity", History],
  ["Notifications", Radio],
  ["Credentials", KeyRound],
  ["Webhooks", Webhook],
  ["SDK guide", BookOpen],
] as const;
type Page = (typeof nav)[number][0];
const sections: Partial<Record<Page, string>> = {
  Targeting: "Targets and reusable",
  Studies: "Experiments",
  Lifecycle: "Lifecycle and ownership",
  Approvals: "Review queue",
  Credentials: "SDK access",
};
const when = (t: string) =>
  new Date(t).toLocaleString(undefined, {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
const status = (f: Snapshot) =>
  f.config.metadata?.archived
    ? "Archived"
    : f.config.killed
      ? "Override"
      : f.config.enabled
        ? "Enabled"
        : "Disabled";

export function downstream(flags: Overview["flags"], key: string) {
  const nodes = new Set<string>(),
    queue = [key];
  while (queue.length) {
    const name = queue.pop()!;
    for (const [k, s] of Object.entries(flags))
      if (
        k !== key &&
        Object.hasOwn(s.config.requires, name) &&
        !nodes.has(k)
      ) {
        nodes.add(k);
        queue.push(k);
      }
  }
  return [...nodes];
}

function Graph({
  flags,
  open,
}: {
  flags: Overview["flags"];
  open: (key: string) => void;
}) {
  const [focus, choose] = useState("");
  const selected = Object.hasOwn(flags, focus) ? focus : Object.keys(flags)[0];
  if (!selected)
    return <article>Create a flag to inspect its prerequisites.</article>;
  const parents = Object.entries(flags[selected].config.requires),
    children = downstream(flags, selected);
  return (
    <article>
      <h2>Dependency explorer</h2>
      <label>
        Inspect flag
        <select value={selected} onChange={(e) => choose(e.target.value)}>
          {Object.keys(flags).map((k) => (
            <option key={k}>{k}</option>
          ))}
        </select>
      </label>
      {typeof ResizeObserver !== "undefined" && (
        <Suspense
          fallback={
            <div className="skeleton" aria-label="Loading dependency graph" />
          }
        >
          <Network selected={selected} choose={choose} flags={flags} />
        </Suspense>
      )}
      <div className="network">
        <div>
          <h3>Requires</h3>
          {parents.length ? (
            parents.map(([k, v]) => (
              <button onClick={() => choose(k)} key={k}>
                {k} = {v}
              </button>
            ))
          ) : (
            <p>No prerequisites</p>
          )}
        </div>
        <ChevronRight />
        <div>
          <h3>Selected</h3>
          <button onClick={() => open(selected)}>{selected} ↗</button>
        </div>
        <ChevronRight />
        <div>
          <h3>Downstream · {children.length}</h3>
          {children.length ? (
            children.map((k) => (
              <button onClick={() => choose(k)} key={k}>
                {k} ·{" "}
                {Object.hasOwn(flags[k].config.requires, selected)
                  ? "direct"
                  : "indirect"}
              </button>
            ))
          ) : (
            <p>No dependents</p>
          )}
        </div>
      </div>
      <p>
        Choose a neighbor to follow its dependencies. Open the selected flag to
        change its rules.
      </p>
    </article>
  );
}

function Chart({ hours }: { hours: Overview["hours"] }) {
  const [series, set] = useState<"sdk" | "playground">("sdk");
  const [hour, pick] = useState(23);
  const peak = Math.max(1, ...hours.map((h) => Number(h[series])));
  return (
    <article className="chart">
      <div className="row">
        <h2>Evaluations</h2>
        <select
          aria-label="Traffic source"
          value={series}
          onChange={(e) => set(e.target.value as typeof series)}
        >
          <option value="sdk">SDK</option>
          <option value="playground">Playground</option>
        </select>
      </div>
      <p>
        24 hourly buckets ·{" "}
        {hours.reduce((s, h) => s + Number(h[series]), 0).toLocaleString()}{" "}
        decisions
      </p>
      <div className="plot">
        {hours.map((h, i) => (
          <button
            key={h.bucket}
            aria-label={when(h.bucket) + " · " + h[series]}
            aria-pressed={hour === i}
            onFocus={() => pick(i)}
            onPointerEnter={() => pick(i)}
            onClick={() => pick(i)}
          >
            <span
              style={{
                height: Math.max(2, (Number(h[series]) / peak) * 100) + "%",
              }}
            />
          </button>
        ))}
      </div>
      {hours[hour] && (
        <div className="row">
          <small>{when(hours[hour].bucket)}</small>
          <strong>{hours[hour][series]} evaluations</strong>
        </div>
      )}
    </article>
  );
}

function Hooks({ env, run }: { env: string; run: Run }) {
  const path = "environments/" + env + "/hooks";
  const [data, set] = useState<{
    mode: string;
    topics?: string;
    configured: boolean;
    editable: boolean;
    deliveries: {
      event_id: number;
      mode: string;
      status: string;
      event: string;
      attempts: number;
    }[];
  }>();
  const load = () => run(path, undefined, set);
  useEffect(() => {
    void load();
  }, [env]);
  const [mode, choose] = useState("");
  const [topics, selectTopics] = useState<string[]>();
  const all = ["CONFIGURATION", "SAFETY", "REVIEWS", "ROLLOUTS", "EXPERIMENTS"];
  const active =
    topics ??
    (data?.topics && data.topics !== "ALL" ? data.topics.split(",") : all);
  return (
    <article>
      <h2>Webhook settings</h2>
      <p>
        Local mode verifies signed events inside FeatureFlow. HTTPS requires a
        server-configured destination for this environment.
      </p>
      {data && (
        <>
          <p>Current mode · {data.mode}</p>
          {data.editable && (
            <div className="row">
              <select
                aria-label="Delivery mode"
                value={mode || data.mode}
                onChange={(e) => choose(e.target.value)}
              >
                <option>OFF</option>
                <option>LOCAL</option>
                {data.configured && <option>HTTPS</option>}
              </select>
              <button
                disabled={
                  active.length === 0 ||
                  (!topics && (!mode || mode === data.mode))
                }
                onClick={async () => {
                  await run(
                    path,
                    {
                      mode: mode || data.mode,
                      topics: active.length === all.length ? null : active,
                    },
                    () => {
                      choose("");
                      selectTopics(undefined);
                    },
                  );
                  await load();
                }}
              >
                Apply settings
              </button>
            </div>
          )}
          {data.editable && (
            <fieldset>
              <legend>Event categories</legend>
              {all.map((t) => (
                <label key={t}>
                  <input
                    type="checkbox"
                    checked={active.includes(t)}
                    onChange={(e) =>
                      selectTopics(
                        e.target.checked
                          ? [...active, t]
                          : active.filter((a) => a !== t),
                      )
                    }
                  />
                  {t}
                </label>
              ))}
              {!active.length && (
                <p role="alert">
                  Select at least one category or use OFF with a saved
                  selection.
                </p>
              )}
            </fieldset>
          )}
          <h3>Delivery history</h3>
          {data.deliveries.length === 0 && <p>No deliveries yet.</p>}
          {data.deliveries.map((d) => (
            <p key={d.event_id}>
              #{d.event_id} · {d.event} · {d.mode} · {d.status} · {d.attempts}{" "}
              attempts
            </p>
          ))}
        </>
      )}
      <button onClick={load}>Reload deliveries</button>
    </article>
  );
}

export function Console({
  env,
  run,
  access,
  context,
  production,
}: {
  env: string;
  run: Run;
  access: string;
  context: string;
  production: boolean;
}) {
  const [data, save] = useState<Overview>();
  const [page, setPage] = useState<Page>("Overview");
  const [query, search] = useState("");
  const [filter, select] = useState("All");
  const [selection, pick] = useState<{ key: string; item?: Snapshot }>();
  const [loading, load] = useState(false);
  const editor = useRef<HTMLDivElement>(null);
  const root = "environments/" + env;
  async function refresh() {
    load(true);
    try {
      await run(root + "/overview", undefined, save);
    } finally {
      load(false);
    }
  }
  useEffect(() => {
    void refresh();
  }, [env]);
  function visit(p: Page) {
    setPage(p);
    search("");
    if (
      !sections[p] &&
      p !== "Feature flags" &&
      p !== "Simulator" &&
      p !== "Webhooks"
    )
      void refresh();
    requestAnimationFrame(() => {
      const panel = editor.current;
      if (panel && !panel.hidden) {
        const target = [...panel.querySelectorAll("details")].find(
          (el) =>
            sections[p] &&
            el.querySelector("summary")?.textContent?.includes(sections[p]!),
        );
        if (target) target.open = true;
        if (p === "Approvals") {
          const plans =
            panel.querySelector<HTMLDetailsElement>("details.releases");
          if (plans) plans.open = true;
        }
        const anchor =
          target ??
          (p === "Simulator" ? panel.querySelector(".simulate") : panel);
        anchor?.scrollIntoView({ block: "start" });
      }
    });
  }
  function open(k: string) {
    pick({ key: k, item: data?.flags[k] });
    visit("Feature flags");
  }
  const flags = Object.entries(data?.flags ?? {});
  const find = (text: string) =>
    text.toLowerCase().includes(query.trim().toLowerCase());
  const filtered = flags.filter(
    ([k, s]) =>
      find(
        [
          k,
          s.config.name,
          s.config.type,
          ...(s.config.metadata?.tags ?? []),
        ].join(" "),
      ) &&
      (filter === "All" || status(s) === filter),
  );
  const edit =
    !!sections[page] || page === "Feature flags" || page === "Simulator";
  const incidents =
    data?.windows.filter((w) =>
      ["PAUSE", "ROLLBACK", "ALERT", "BREACH"].includes(w.result),
    ) ?? [];
  return (
    <div className="console">
      <nav aria-label="Environment navigation">
        {nav.map(([p, Icon]) => (
          <button
            key={p}
            aria-current={page === p ? "page" : undefined}
            onClick={() => visit(p)}
          >
            <Icon size={17} />
            {p}
          </button>
        ))}
      </nav>
      <div className="canvas">
        <div className="row toolbar">
          <div>
            <small>{context}</small>
            <h1>{page}</h1>
          </div>
          <label className="search">
            <Search size={16} />
            <input
              type="search"
              aria-label="Search workspace"
              value={query}
              onChange={(e) => search(e.target.value)}
              placeholder="Find flags or pages"
            />
          </label>
          <button
            className="reload"
            aria-label="Refresh overview data"
            onClick={refresh}
          >
            <RefreshCcw size={17} />
          </button>
        </div>
        {query && (
          <article className="matches">
            {nav
              .filter(([p]) => find(p))
              .map(([p]) => (
                <button key={p} onClick={() => visit(p)}>
                  {p} ↗
                </button>
              ))}
            {flags
              .filter(([k, s]) => find(k + " " + s.config.name))
              .map(([k]) => (
                <button key={k} onClick={() => open(k)}>
                  {k}
                </button>
              ))}
            {!nav.some(([p]) => find(p)) &&
              !flags.some(([k, s]) => find(k + " " + s.config.name)) && (
                <p>No matching pages or flags.</p>
              )}
          </article>
        )}
        {loading && !data && (
          <div className="skeleton" aria-label="Loading overview" />
        )}
        {page === "Overview" && data && (
          <>
            <div className="metrics">
              {(
                [
                  [
                    "Enabled flags",
                    flags.filter(([, s]) => status(s) === "Enabled").length,
                    Flag,
                    "Feature flags",
                  ],
                  [
                    "Active rollouts",
                    data.summary.active,
                    GitBranch,
                    "Rollouts",
                  ],
                  [
                    "Running studies",
                    data.summary.studies,
                    FlaskConical,
                    "Studies",
                  ],
                  [
                    "Pending reviews",
                    data.summary.pending,
                    ShieldCheck,
                    "Approvals",
                  ],
                ] as const
              ).map(([title, value, Icon, p]) => (
                <button key={title} onClick={() => visit(p)}>
                  <Icon size={19} />
                  <strong>{value}</strong>
                  {title}
                </button>
              ))}
            </div>
            <div className="split">
              <Chart hours={data.hours} />
              <article>
                <h2>
                  <HeartPulse /> Release health
                </h2>
                <strong className="big">
                  {data.windows.length ? incidents.length : "—"}
                </strong>
                <p>
                  {data.windows.length
                    ? "Breach windows among the latest " + data.windows.length
                    : "No completed windows. Health is unknown."}
                </p>
                {data.windows[0] && (
                  <p>
                    Latest · {data.windows[0].result}{" "}
                    {data.windows[0].synthetic ? "(synthetic)" : ""}
                  </p>
                )}
                <button className="link" onClick={() => visit("Safety")}>
                  Inspect guardrails <ArrowUpRight size={15} />
                </button>
              </article>
            </div>
            <article>
              <div className="row">
                <h2>Flag inventory</h2>
                <select
                  value={filter}
                  aria-label="Filter by status"
                  onChange={(e) => select(e.target.value)}
                >
                  {["All", "Enabled", "Disabled", "Archived", "Override"].map(
                    (s) => (
                      <option key={s}>{s}</option>
                    ),
                  )}
                </select>
                <button onClick={() => open("")}>+ New flag</button>
              </div>
              {!filtered.length && (
                <p>
                  {flags.length
                    ? "No flags match this filter."
                    : "No flags in this environment. Create one to start evaluating."}
                </p>
              )}
              {filtered.map(([k, s]) => (
                <button className="inventory" key={k} onClick={() => open(k)}>
                  <span>
                    <strong>{s.config.name}</strong>
                    <small>{k}</small>
                  </span>
                  <span>{s.config.type}</span>
                  <span>{status(s)}</span>
                  <span>v{s.version}</span>
                  <ChevronRight size={16} />
                </button>
              ))}
            </article>
          </>
        )}
        {data && page === "Dependencies" && (
          <Graph flags={data.flags} open={open} />
        )}
        {data && (page === "Rollouts" || page === "Safety") && (
          <>
            <article>
              <div className="row">
                <h2>Release plans</h2>
                <button onClick={() => visit("Feature flags")}>
                  Configure a flag
                </button>
              </div>
              {!data.releases.length && (
                <p>Open a saved flag to launch its first stage.</p>
              )}
              {data.releases.map((r) => (
                <div key={r.id} className="plan">
                  <div className="row">
                    <button className="link" onClick={() => open(r.flag_key)}>
                      {r.flag_key} ↗
                    </button>
                    <span>
                      {r.state} · v{r.version}
                    </span>
                  </div>
                  <Limits plan={r.plan} />
                  <div className="timeline">
                    {JSON.parse(r.plan).stages.map((n: number, i: number) => (
                      <span key={n} className={i <= r.stage ? "reached" : ""}>
                        {n / 100}%
                      </span>
                    ))}
                  </div>
                  {[
                    "DRAFT",
                    "PENDING",
                    "APPROVED",
                    "REJECTED",
                    "SCHEDULED",
                  ].includes(r.state) && (
                    <p>
                      Start · {when(r.due)}{" "}
                      <button
                        onClick={() => {
                          pick({
                            key: r.flag_key,
                            item: data.flags[r.flag_key],
                          });
                          visit("Approvals");
                        }}
                      >
                        Open plan for {r.flag_key}
                      </button>
                    </p>
                  )}
                  {r.state === "ACTIVE" && <p>Next check · {when(r.due)}</p>}
                  {r.state === "ACTIVE" && !production && (
                    <button
                      onClick={async () => {
                        if (
                          confirm(
                            "Inject labelled synthetic failures? This can pause or roll back this nonproduction rollout.",
                          )
                        ) {
                          await run(
                            root + "/releases/" + r.id + "/demo-failures",
                            {},
                            () => {},
                          );
                          await refresh();
                        }
                      }}
                    >
                      Generate synthetic failures
                    </button>
                  )}
                </div>
              ))}
            </article>
            <article>
              <h2>Observation windows</h2>
              {!data.windows.length && <p>No health observations yet.</p>}
              {data.windows.map((w) => (
                <p key={w.observed_at + w.flag_key}>
                  {when(w.observed_at)} · {w.flag_key} · {w.result}{" "}
                  {w.synthetic ? "· SYNTHETIC" : ""} · {w.samples} requests{" "}
                  {w.error_rate !== null &&
                    " · " +
                      (w.error_rate * 100).toFixed(1) +
                      "% errors · p95 " +
                      w.p95 +
                      " ms"}
                </p>
              ))}
            </article>
          </>
        )}
        {data && page === "Activity" && <Audit events={data.activity} />}
        {data && ["Overview", "Notifications"].includes(page) && (
          <article>
            <h2>
              <Activity /> Recent activity
            </h2>
            {!data.activity.length && (
              <p>Changes to flags and releases will appear here.</p>
            )}
            {data.activity.slice(0, page === "Overview" ? 5 : 100).map((a) => (
              <div className="event" key={a.id}>
                <span>{a.event.replaceAll("_", " ").toLowerCase()}</span>
                <strong>{a.subject}</strong>
                <small>{when(a.at_time)}</small>
                {page === "Activity" && <small>Account · {a.actor}</small>}
              </div>
            ))}
            {page !== "Overview" && (
              <p>
                Outbox · {data.summary.queued} queued · {data.summary.dead} dead
                letters
              </p>
            )}
          </article>
        )}
        {page === "Activity" && data && (
          <article>
            <h2>Evaluation reasons</h2>
            {!data.traffic.length && <p>No evaluations recorded.</p>}
            {data.traffic.map((t) => (
              <p key={t.flag_key + t.reason + t.source}>
                {t.flag_key} · {t.source} · {t.reason} · {t.total} · last{" "}
                {when(t.last_seen)}
              </p>
            ))}
          </article>
        )}
        {page === "Webhooks" && <Hooks run={run} env={env} />}
        {page === "SDK guide" && (
          <article>
            <h2>
              <Zap /> Integrate the SDK
            </h2>
            <p>
              Issue a key for this environment in Credentials. Use only PUBLIC
              keys in a browser. Keep server keys in process memory.
            </p>
            <h3>JavaScript · server</h3>
            <pre>
              {
                'import { FeatureFlow } from "./sdk/javascript/client.mjs"\nconst client = new FeatureFlow("http://127.0.0.1:8080", process.env.FEATUREFLOW_SDK_KEY)\nconst enabled = await client.get("quick-checkout", {id:"shopper",attributes:{}}, false)\nclient.close()'
              }
            </pre>
            <h3>Java 21</h3>
            <pre>
              {
                'try (var client = new featureflow.FeatureFlow(URI.create("http://127.0.0.1:8080"), System.getenv("FEATUREFLOW_SDK_KEY"))) {\n  var subject = new featureflow.FeatureFlow.Subject("shopper", Map.of());\n  boolean enabled = client.getBoolean("quick-checkout", subject, false);\n}'
              }
            </pre>
          </article>
        )}
        <div ref={editor} hidden={!edit}>
          <FlagPanel
            env={env}
            run={run}
            selection={selection}
            snapshots={data?.flags}
            production={production}
          />
        </div>
        <div hidden={page !== "Notifications"}>
          <Updates env={env} access={access} />
        </div>
      </div>
    </div>
  );
}
