import { range, periods, analyze, download } from "./report";
import { useState, useEffect, useRef, type FormEvent } from "react";
import { createRoot } from "react-dom/client";
import { HashRouter, NavLink, useLocation } from "react-router-dom";
import {
  QueryClient,
  QueryClientProvider,
  useQuery,
} from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { z } from "zod";
import {
  LayoutDashboard,
  Receipt,
  Users,
  ArrowLeftRight,
  ChartColumn,
  Wallet,
  ArrowUpRight,
  ArrowDownLeft,
  Scale,
  Bell,
  LogOut,
  Layers,
  Plus,
} from "lucide-react";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  Tooltip,
  PieChart,
  Pie,
  Cell,
  BarChart,
  Bar,
} from "recharts";
import { money as inr, cents, today, type Member, type Plan } from "./format";
import { Graph } from "./Graph";
import "./style.css";

type Session = { id: string; token: string };
type Team = {
  currency: string;
  icon: string;
  description: string;
  name: string;
  id: string;
  role: string;
  archived: boolean;
};
type Home = {
  teams: Team[];
  profile: { name: string; email: string; notifications: boolean };
  unread: number;
  alerts: { id: string; message: string; seen: boolean }[];
};
type Expense = {
  mode: string;
  weights: Record<string, number>;
  title: string;
  amount: number;
  category: string;
  date: string;
  payer: string;
  receiver: string;
  notes: string;
};
type Activity = {
  id: string;
  kind: string;
  actor: string;
  created: string;
  outcome: string;
  receipt: boolean;
  body: Expense & {
    entry: Expense;
    shares: Record<string, number>;
    source: string;
  };
};
type Data = {
  members: Member[];
  events: Activity[];
  balances: Record<string, number>;
  plan: Plan;
};
const client = new QueryClient({
  defaultOptions: { queries: { retry: false, refetchOnWindowFocus: false } },
});
let session: Session | undefined, refreshing: Promise<Session> | undefined;
async function call(path: string, body?: unknown, key?: string): Promise<any> {
  const auth = path.startsWith("/auth/");
  const response = await fetch("/api" + path, {
    method: body ? "POST" : "GET",
    headers: {
      "Content-Type": "application/json",
      "X-Smart": "1",
      ...(!auth && session ? { Authorization: "Bearer " + session.token } : {}),
      ...(key ? { "Idempotency-Key": key } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (response.status === 401 && !auth) {
    refreshing ??= call("/auth/refresh", {}).finally(
      () => (refreshing = undefined),
    );
    try {
      session = await refreshing;
    } catch {
      location.reload();
      return;
    }
    return call(path, body, key);
  }
  if (!response.ok)
    throw Error(
      response.status === 429
        ? "Too many requests. Please wait."
        : auth
          ? "Check your credentials and try again."
          : "Could not complete this action. Check your permissions, amounts and outstanding requests.",
    );
  const text = await response.text();
  return text ? JSON.parse(text) : undefined;
}
function Brand() {
  return (
    <h1>
      <Layers />
      SplitSmart
    </h1>
  );
}
export function App() {
  const [me, set] = useState<string>(),
    [register, change] = useState(false),
    [error, fail] = useState("");
  const recovery = useQuery({
    queryKey: ["recovery"],
    queryFn: () => call("/auth/recovery"),
  });
  const form = useForm<Record<string, string>>();
  useEffect(() => {
    call("/auth/refresh", {})
      .then((s) => {
        session = s;
        set(s.id);
      })
      .catch(() => set(""));
  }, []);
  if (me === undefined) return <p>Opening your workspace…</p>;
  if (me) return <Workspace me={me} />;
  return (
    <main className="login">
      <form
        className="panel"
        onSubmit={form.handleSubmit(async (data) => {
          try {
            z.email().parse(data.email);
            if (register && data.password !== data.confirm)
              throw Error("Passwords must match.");
            session = await call(
              "/auth/" + (register ? "register" : "login"),
              data,
            );
            set(session!.id);
          } catch (e) {
            fail(
              e instanceof z.ZodError
                ? "Enter a valid email."
                : (e as Error).message,
            );
          }
        })}
      >
        <Brand />
        <p>Share expenses. Simplify debts. Settle smarter.</p>
        <h2>{register ? "Create account" : "Welcome back"}</h2>
        {register && (
          <label>
            Full name
            <input required {...form.register("name")} />
          </label>
        )}
        <label>
          Email
          <input type="email" required {...form.register("email")} />
        </label>
        <label>
          Password
          <input
            type="password"
            required
            minLength={10}
            {...form.register("password")}
          />
        </label>
        {register && (
          <>
            <small>
              10–72 characters with uppercase, lowercase and a digit.
            </small>
            <label>
              Confirm password
              <input type="password" required {...form.register("confirm")} />
            </label>
          </>
        )}
        <p role="alert">{error}</p>
        <button className="primary" disabled={form.formState.isSubmitting}>
          {register ? "Register" : "Sign in"}
        </button>
        <button
          type="button"
          onClick={() => {
            change(!register);
            fail("");
          }}
        >
          {register ? "Sign in" : "Create account"}
        </button>
      </form>
      {recovery.data && (
        <details className="panel">
          <summary>Forgot password?</summary>
          <form
            onSubmit={async (e) => {
              e.preventDefault();
              const f = new FormData(e.currentTarget);
              try {
                await call("/auth/forgot", { email: f.get("email") });
                fail("If registered, check your email for a code.");
              } catch {
                fail("Could not request reset.");
              }
            }}
          >
            <label>
              Email for recovery
              <input required type="email" name="email" />
            </label>
            <button>Request code</button>
          </form>
          <form
            onSubmit={async (e) => {
              e.preventDefault();
              const f = new FormData(e.currentTarget);
              try {
                await call("/auth/reset", {
                  password: f.get("password"),
                  token: f.get("token"),
                });
                location.reload();
              } catch {
                fail("Check your code and new password.");
              }
            }}
          >
            <label>
              Reset code
              <input required name="token" />
            </label>
            <label>
              New password
              <input type="password" required minLength={10} name="password" />
            </label>
            <button>Reset password</button>
          </form>
        </details>
      )}
    </main>
  );
}
const nav = [
  ["Dashboard", LayoutDashboard],
  ["Groups", Users],
  ["Expenses", Receipt],
  ["Settlement", ArrowLeftRight],
  ["Analytics", ChartColumn],
  ["Personal", Wallet],
  ["Notifications", Bell],
  ["Settings", Scale],
] as const;
const colors = ["#5954da", "#0f9f87", "#f3ae4e", "#ec7797", "#63a9ea"];
const categories = [
  "Food and dining",
  "Groceries",
  "Travel",
  "Transportation",
  "Rent",
  "Utilities",
  "Entertainment",
  "Shopping",
  "Health",
  "Education",
  "Other",
];
function Workspace({ me }: { me: string }) {
  const page = useLocation().pathname.slice(1) || "Dashboard";
  const [selected, choose] = useState(""),
    [exact, solve] = useState(false),
    [error, fail] = useState(""),
    [busy, wait] = useState(false);
  const [start, since] = useState(""),
    [end, until] = useState(""),
    [cat, filter] = useState(""),
    [mode, split] = useState("EQUAL");
  const [modal, show] = useState(""),
    [target, pay] = useState(""),
    [amount, price] = useState("");
  const dialog = useRef<HTMLDialogElement>(null),
    keys = useRef(new Map<string, string>());
  const home = useQuery<Home>({
    queryKey: ["home"],
    queryFn: () => call("/groups?compact=true"),
  });
  const teams = home.data?.teams || [],
    active = teams.filter((t) => t.role !== "INVITED");
  const team = active.find((t) => t.id === selected) || active[0],
    base = "/groups/" + team?.id;
  const [term, search] = useState(""),
    [state, status] = useState(""),
    [privateTerm, findPrivate] = useState(""),
    [privateMonth, pickMonth] = useState(today().slice(0, 7));
  const currency = team?.currency || "INR";
  const money = (v: number) => inr(v, currency);
  const group = useQuery<Data>({
    queryKey: [base, exact],
    enabled: !!team,
    queryFn: async () => {
      const data = await call(base + "?exact=" + exact);
      for (const event of data.events) event.body = JSON.parse(event.body);
      return data;
    },
  });
  const personal = useQuery<
    {
      id: string;
      title: string;
      amount: number;
      category: string;
      day: string;
      kind: string;
    }[]
  >({ queryKey: ["personal"], queryFn: () => call("/personal") });
  const report = useQuery<
    { id: string; name: string; total: number; currency: string }[]
  >({
    queryKey: ["spending"],
    queryFn: () => call("/spending"),
  });
  const [sort, order] = useState("Newest"),
    [pageNumber, setPageNumber] = useState(0),
    [privateFilter, filterPrivate] = useState("");
  const custom = useQuery<{ id: string; name: string; archived: boolean }[]>({
    queryKey: ["categories"],
    queryFn: () => call("/categories"),
  });
  const personalOptions = [
    ...new Set([
      ...categories,
      ...(custom.data || []).filter((c) => !c.archived).map((c) => c.name),
    ]),
  ];
  const section =
    page === "Notifications"
      ? "alerts"
      : page === "Personal"
        ? "private"
        : page === "Groups"
          ? "activity"
          : "expenses";
  const params = new URLSearchParams({ page: String(pageNumber), size: "15" });
  if (section === "expenses") {
    params.set("sort", sort);
    params.set("category", cat);
    if (start) params.set("start", start);
    if (end) params.set("end", end);
    if (page === "Expenses") params.set("q", term);
  }
  if (section === "private") {
    params.set("q", privateTerm);
    params.set("category", privateFilter);
    params.set("start", privateMonth + "-01");
    const [year, month] = privateMonth.split("-").map(Number);
    params.set(
      "end",
      new Date(Date.UTC(year, month, 0)).toISOString().slice(0, 10),
    );
  }
  if (team && (section === "expenses" || section === "activity"))
    params.set("team", team.id);
  useEffect(
    () => setPageNumber(0),
    [
      page,
      sort,
      start,
      end,
      cat,
      term,
      privateTerm,
      privateFilter,
      privateMonth,
      base,
    ],
  );
  const paged = useQuery<{
    total: number;
    rows: (Activity & {
      title: string;
      amount: number;
      day: string;
      seen: boolean;
    })[];
  }>({
    queryKey: ["history", section, params.toString()],
    enabled:
      section === "private" ||
      section === "alerts" ||
      (!!team && ["Groups", "Dashboard", "Expenses"].includes(page)),
    queryFn: async () => {
      const result = await call("/history/" + section + "?" + params);
      for (const r of result.rows) if (r.body) r.body = JSON.parse(r.body);
      return result;
    },
  });
  const pageRows = paged.data?.rows || [];
  const pager = paged.isError ? (
    <button onClick={() => paged.refetch()}>Retry history</button>
  ) : paged.isLoading ? (
    <p role="status">Loading history…</p>
  ) : pageNumber > 0 || (paged.data?.total || 0) > 15 ? (
    <div className="row">
      <button
        disabled={!pageNumber}
        onClick={() => setPageNumber(pageNumber - 1)}
      >
        Previous
      </button>
      <span>
        Page {pageNumber + 1} of{" "}
        {Math.max(1, Math.ceil((paged.data?.total || 0) / 15))}
      </span>
      <button
        disabled={(pageNumber + 1) * 15 >= (paged.data?.total || 0)}
        onClick={() => setPageNumber(pageNumber + 1)}
      >
        Next
      </button>
    </div>
  ) : null;
  const [preview, setPreview] = useState<Record<string, number>>({});
  async function showSplit(element: HTMLFormElement) {
    const form = new FormData(element),
      v = (k: string) => String(form.get(k) || "");
    try {
      const weights = Object.fromEntries(
        form
          .getAll("member")
          .map((id) => [
            id,
            mode === "EQUAL"
              ? 1
              : mode === "SHARES"
                ? Number(v(String(id)))
                : cents(v(String(id))),
          ]),
      );

      const shares = await call(base + "/preview", {
        weights,
        mode,
        amount: cents(v("amount")),
      });
      setPreview(shares);
      fail("");
    } catch {
      fail("Select participants and check the amount and split totals.");
    }
  }
  const [revision, edit] = useState<{ id: string; entry: Expense }>();
  const old = revision?.entry;
  const open = (title: string) => {
    setPreview({});
    show(title);
    fail("");
    dialog.current?.showModal();
  };
  async function run(fn: () => Promise<unknown>) {
    if (busy) return;
    wait(true);
    fail("");
    try {
      await fn();
      dialog.current?.close();
      await client.invalidateQueries();
    } catch (e) {
      fail((e as Error).message);
    } finally {
      wait(false);
    }
  }
  async function post(entry: unknown) {
    const tag = base + JSON.stringify(entry);
    if (!keys.current.has(tag)) keys.current.set(tag, crypto.randomUUID());
    await call(base + "/entries", entry, keys.current.get(tag));
    keys.current.delete(tag);
  }
  const data = group.data,
    members = data?.members || [],
    events = data?.events || [],
    plan = data?.plan;
  const name = (id: string) =>
    members.find((m) => m.id === id)?.name || "Former member";
  const balance = data?.balances[me] || 0;
  const expenses = events.filter((e) => e.kind === "EXPENSE" && !e.outcome);
  const visible = expenses.filter(
    ({ body: { entry: e } }) =>
      (!start || e.date >= start) &&
      (!end || e.date <= end) &&
      (!cat || e.category === cat) &&
      (page !== "Expenses" ||
        e.title.toLowerCase().includes(term.toLowerCase())),
  );
  const total = visible.reduce((s, e) => s + e.body.entry.amount, 0);
  const aggregate = (key: (entry: Expense) => string) => {
    const sums = new Map<string, number>();
    visible.forEach(({ body: { entry: e } }) =>
      sums.set(key(e), (sums.get(key(e)) || 0) + e.amount),
    );
    return [...sums]
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([name, value]) => ({ name, value: value / 100 }));
  };
  const series = aggregate((e) => e.date.slice(0, 7)),
    pie = aggregate((e) => e.category);
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget),
      v = (k: string) => String(form.get(k) || "");
    run(async () => {
      if (modal === "Rename group")
        return call(
          base + "/rename?value=" + encodeURIComponent(v("name")),
          {},
        );
      if (modal === "Create group") {
        choose(
          await call("/groups", {
            name: v("name"),
            currency: v("currency"),
            icon: v("icon"),
            description: v("description"),
          }),
        );
        return;
      }
      if (modal === "Invite member")
        return call(
          base + "/invite?value=" + encodeURIComponent(v("email")),
          {},
        );
      if (modal === "Record payment")
        return post({
          kind: "REQUEST",
          payer: me,
          receiver: target,
          amount: cents(v("amount")),
          title: v("method"),
          notes: v("notes"),
        });
      const item = {
        title: v("title"),
        category: v("category"),
        amount: cents(v("amount")),
        date: v("date"),
      };
      if (modal !== "Add expense")
        return call(
          "/personal",
          {
            ...item,
            categoryId: custom.data?.find(
              (c) => c.name === item.category && !c.archived,
            )?.id,
            kind: modal === "Set budget" ? "BUDGET" : "SPEND",
          },
          crypto.randomUUID(),
        );
      const weights = Object.fromEntries(
        form
          .getAll("member")
          .map((id) => [
            id,
            mode === "EQUAL"
              ? 1
              : mode === "SHARES"
                ? Number(v(String(id)))
                : cents(v(String(id))),
          ]),
      );
      return post({
        ...item,
        kind: "EXPENSE",
        source: revision?.id,
        payer: v("payer"),
        mode,
        weights,
        notes: v("notes"),
      });
    });
  }
  if (home.isError)
    return (
      <button onClick={() => home.refetch()}>Retry loading workspace</button>
    );
  if (!home.data)
    return (
      <p>
        <span className="skeleton" role="status">
          Loading accounts…
        </span>
      </p>
    );
  const personalRows = personal.data || [],
    month = privateMonth;
  const currentRange =
    start && end && start <= end ? [start, end] : range("Current month");
  const previousEnd = new Date(Date.parse(currentRange[0]) - 86400000)
    .toISOString()
    .slice(0, 10);
  const previousStart = new Date(
    Date.parse(previousEnd) -
      (Date.parse(currentRange[1]) - Date.parse(currentRange[0])),
  )
    .toISOString()
    .slice(0, 10);
  const periodTotal = (from: string, to: string) =>
    expenses
      .filter(
        ({ body: { entry: e } }) =>
          e.date >= from && e.date <= to && (!cat || e.category === cat),
      )
      .reduce((n, e) => n + e.body.entry.amount, 0);
  const prior = periodTotal(previousStart, previousEnd);
  const delta = periodTotal(currentRange[0], currentRange[1]) - prior;
  const metrics = analyze(
    visible.map(({ body: { entry: e, shares } }) => ({
      ...e,
      paid: e.payer === me ? e.amount : 0,
      share: shares[me] || 0,
    })),
    start,
    end,
  );
  const outcome = (e: Activity) => events.find((x) => x.id === e.outcome);
  const requests = events.filter((e) => e.kind === "REQUEST");
  const history = requests
    .map((e) => ({
      e,
      date: (outcome(e)?.created || e.created).slice(0, 10),
      status: outcome(e)?.kind || "Pending",
    }))
    .filter((r) => (!start || r.date >= start) && (!end || r.date <= end));
  const confirmed = new Map<string, number>();
  for (const row of history)
    if (row.status === "CONFIRM") {
      const m = row.date.slice(0, 7);
      confirmed.set(m, (confirmed.get(m) || 0) + row.e.body.amount);
    }
  const privateSpend = personalRows
    .filter(
      (r) =>
        r.kind === "SPEND" &&
        (!start || r.day >= start) &&
        (!end || r.day <= end) &&
        (!cat || r.category === cat),
    )
    .reduce((s, r) => s + r.amount, 0);
  const monthly = new Map(metrics.months);
  const periodsShown = [
    ...new Set([...monthly.keys(), ...confirmed.keys()]),
  ].sort();
  const comparison = (m: string) => {
    const prev = range("Previous month", m + "-01")[0].slice(0, 7);
    const base = monthly.get(prev);
    return base
      ? (((monthly.get(m) || 0) / base) * 100 - 100).toFixed(1) + "%"
      : "—";
  };
  const spent = personalRows
    .filter((r) => r.kind === "SPEND" && r.day.startsWith(month))
    .reduce((s, r) => s + r.amount, 0);
  const budget = personalRows.find(
    (r) => r.kind === "BUDGET" && r.day.startsWith(month),
  );
  return (
    <div className="shell">
      <aside>
        <Brand />
        <nav>
          {nav.map(([title, Icon]) => (
            <NavLink
              key={title}
              className={page === title ? "current" : ""}
              to={"/" + title}
            >
              <Icon />
              {title}
            </NavLink>
          ))}
        </nav>
        <button
          onClick={() =>
            run(async () => {
              await call("/auth/logout", {});
              location.reload();
            })
          }
        >
          <LogOut />
          Sign out
        </button>
      </aside>
      <main>
        <header>
          <strong>{page}</strong>
          <select
            aria-label="Current group"
            value={team?.id || ""}
            onChange={(e) => choose(e.target.value)}
          >
            {active.map((t) => (
              <option key={t.id} value={t.id}>
                {t.name}
                {t.archived ? " · archived" : ""}
              </option>
            ))}
          </select>
          <NavLink to="/Notifications">
            <Bell aria-label="Notifications" />
            <small>{home.data.unread} unread</small>
          </NavLink>
          <span className="avatar">{home.data.profile.name[0]}</span>
        </header>
        <div className="row hero">
          <div>
            <h2>
              {page === "Dashboard"
                ? "Hello, " + home.data.profile.name.split(" ")[0]
                : page}
            </h2>
            <p>
              {today()} ·{" "}
              {team?.name || "Create a group to share your first expense"}
            </p>
          </div>
          {!["Personal", "Settings", "Notifications"].includes(page) && (
            <button onClick={() => open("Create group")}>Create group</button>
          )}
          {team &&
            !team.archived &&
            !["Personal", "Settings", "Notifications"].includes(page) && (
              <button className="primary" onClick={() => open("Add expense")}>
                <Plus />
                Add expense
              </button>
            )}
        </div>
        {error && <p role="alert">{error}</p>}
        {teams
          .filter((t) => t.role === "INVITED")
          .map((t) => (
            <div className="item panel" key={t.id}>
              Join {t.name}?
              {["accept", "decline"].map((a) => (
                <button
                  key={a}
                  onClick={() =>
                    run(() => call("/groups/" + t.id + "/" + a, {}))
                  }
                >
                  {a}
                </button>
              ))}
            </div>
          ))}
        {group.isError && (
          <button onClick={() => group.refetch()}>Retry group</button>
        )}
        {group.isFetching && (
          <p role="status" className="skeleton">
            Updating ledger…
          </p>
        )}
        {["Dashboard", "Analytics", "Expenses"].includes(page) && data && (
          <>
            <div className="row filters">
              <label>
                Currency
                <select
                  aria-label="Currency"
                  value={currency}
                  onChange={(e) =>
                    choose(
                      active.find((t) => t.currency === e.target.value)!.id,
                    )
                  }
                >
                  {[...new Set(active.map((t) => t.currency))].map((c) => (
                    <option key={c}>{c}</option>
                  ))}
                </select>
              </label>
              <label>
                Period
                <select
                  value={
                    periods.find(
                      (p) => range(p)[0] === start && range(p)[1] === end,
                    ) || "Custom"
                  }
                  onChange={(e) => {
                    const [a, b] = range(e.target.value);
                    since(a);
                    until(b);
                  }}
                >
                  <option disabled>Custom</option>
                  {periods.map((p) => (
                    <option key={p}>{p}</option>
                  ))}
                </select>
              </label>
              {page === "Expenses" && (
                <label>
                  Search
                  <input
                    type="search"
                    value={term}
                    onChange={(e) => search(e.target.value)}
                  />
                </label>
              )}
              <label>
                From
                <input
                  type="date"
                  max={end}
                  value={start}
                  onChange={(e) => since(e.target.value)}
                />
              </label>
              <label>
                Through
                <input
                  type="date"
                  min={start}
                  value={end}
                  onChange={(e) => until(e.target.value)}
                />
              </label>
              <label>
                Category
                <select
                  aria-label="Category"
                  value={cat}
                  onChange={(e) => filter(e.target.value)}
                >
                  <option value="">All categories</option>
                  {categories.map((c) => (
                    <option key={c}>{c}</option>
                  ))}
                </select>
              </label>
            </div>
            <div className="cards">
              {(
                [
                  [
                    "Total expenses",
                    total,
                    Wallet,
                    visible.length + " group expenses",
                  ],
                  [
                    "You are owed",
                    Math.max(balance, 0),
                    ArrowDownLeft,
                    "Outstanding today",
                  ],
                  [
                    "You owe",
                    Math.max(-balance, 0),
                    ArrowUpRight,
                    "Outstanding today",
                  ],
                  ["Net balance", balance, Scale, "All dates · this group"],
                ] as const
              ).map(([title, value, Icon, note]) => (
                <section key={title} className="panel">
                  <Icon />
                  {title}
                  <h3>{money(value)}</h3>
                  <small>{note}</small>
                </section>
              ))}
            </div>
            {page !== "Expenses" && (
              <section className="panel">
                <h2>Spending comparison</h2>
                <p>
                  {currentRange.join(" – ")} compared with {previousStart} –{" "}
                  {previousEnd} · {cat || "All categories"}
                </p>
                <strong>
                  {money(delta)} change{" "}
                  {prior
                    ? "(" + ((delta / prior) * 100).toFixed(1) + "%)"
                    : "· no prior spending"}
                </strong>
              </section>
            )}
            {page !== "Expenses" && visible.length > 0 && (
              <div className="grid2">
                <section className="panel">
                  <h2>Monthly spending</h2>
                  <ResponsiveContainer width="100%" height={215}>
                    <AreaChart data={series}>
                      <XAxis dataKey="name" />
                      <Tooltip />
                      <Area
                        name={currency}
                        isAnimationActive={false}
                        type="monotone"
                        dataKey="value"
                        stroke="#5954da"
                        fill="#e6e5ff"
                        strokeWidth={3}
                        dot
                      />
                    </AreaChart>
                  </ResponsiveContainer>
                </section>
                <section className="panel">
                  <h2>By category</h2>
                  <ResponsiveContainer width="100%" height={155}>
                    <PieChart>
                      <Pie
                        isAnimationActive={false}
                        data={pie}
                        dataKey="value"
                        innerRadius={48}
                      >
                        {pie.map((d, i) => (
                          <Cell key={d.name} fill={colors[i % 5]} />
                        ))}
                      </Pie>
                      <Tooltip />
                    </PieChart>
                  </ResponsiveContainer>
                  {pie.map((d, i) => (
                    <small
                      key={d.name}
                      style={{ borderLeft: "4px solid " + colors[i % 5] }}
                    >
                      {" "}
                      {d.name} · {money(Math.round(d.value * 100))}{" "}
                    </small>
                  ))}
                </section>
              </div>
            )}
            {page === "Analytics" && (
              <section className="panel">
                <h2>Paid by member · {currency}</h2>
                <ResponsiveContainer width="100%" height={210}>
                  <BarChart data={aggregate((e) => name(e.payer))}>
                    <XAxis dataKey="name" />
                    <Tooltip />
                    <Bar
                      isAnimationActive={false}
                      dataKey="value"
                      fill="#0f9f87"
                    />
                  </BarChart>
                </ResponsiveContainer>
              </section>
            )}
          </>
        )}
        {plan && ["Dashboard", "Settlement"].includes(page) && (
          <>
            <section className="insight panel">
              <h2>Smart settlement</h2>
              <p>
                Transfer volume before matching ·{" "}
                {money(plan.before.reduce((sum, e) => sum + e.amount, 0))}
              </p>
              <h3>
                {plan.before.length} → {plan.after.length} transfers
              </h3>
              <p>
                {plan.before.length - plan.after.length} net transfers removed ·{" "}
                {plan.before.length
                  ? Math.round(
                      100 * (1 - plan.after.length / plan.before.length),
                    )
                  : 0}
                % reduction ·{" "}
                {money(plan.after.reduce((s, e) => s + e.amount, 0))} to settle
              </p>
              <NavLink to="/Settlement">View optimization →</NavLink>
            </section>
            {page === "Settlement" && (
              <>
                <button onClick={() => solve(!exact)}>
                  {exact ? "Use fast mode" : "Try exact search"}
                </button>
                <p>
                  Each recommendation matches outstanding debt to credit.
                  SplitSmart records external payments only.
                </p>
                <Graph
                  key={base}
                  currency={currency}
                  plan={plan}
                  members={members}
                  me={me}
                  request={(id, value) => {
                    pay(id);
                    price((value / 100).toFixed(2));
                    open("Record payment");
                  }}
                />
              </>
            )}
            <section className="panel">
              <div className="row">
                <h2>Payment requests</h2>
                <select
                  aria-label="Settlement status"
                  value={state}
                  onChange={(e) => status(e.target.value)}
                >
                  <option value="">All statuses</option>
                  {["Pending", "CONFIRM", "CANCEL", "REJECT"].map((s) => (
                    <option key={s}>{s}</option>
                  ))}
                </select>
              </div>
              {!events.some((e) => e.kind === "REQUEST") && (
                <p>No payment requests yet.</p>
              )}
              {events
                .filter(
                  (e) =>
                    e.kind === "REQUEST" &&
                    (!state || state === (outcome(e)?.kind || "Pending")),
                )
                .map((e) => (
                  <div className="item" key={e.id}>
                    {name(e.actor)} → {name(e.body.receiver)} ·{" "}
                    {money(e.body.amount)} · {e.body.title} {e.body.notes}
                    {e.outcome
                      ? events.find((x) => x.id === e.outcome)?.kind
                      : "Pending"}
                    {!e.outcome &&
                      (me === e.actor
                        ? ["CANCEL"]
                        : me === e.body.receiver
                          ? ["CONFIRM", "REJECT"]
                          : []
                      ).map((kind) => (
                        <button
                          key={kind}
                          onClick={() =>
                            run(() => post({ kind, source: e.id }))
                          }
                        >
                          {kind}
                        </button>
                      ))}
                  </div>
                ))}
            </section>
          </>
        )}
        {data && page === "Analytics" && (
          <section className="panel financial">
            <div className="row">
              <h2>Financial summary · {currency}</h2>
              <button onClick={() => window.print()}>Print summary</button>
            </div>
            <p>
              {start || "First record"} – {end || "Latest record"} ·{" "}
              {cat || "All categories"}
            </p>
            <div className="item">
              Your payments for purchases<strong>{money(metrics.paid)}</strong>
            </div>
            <div className="item">
              Your allocated share<strong>{money(metrics.share)}</strong>
            </div>
            {currency === "INR" && (
              <>
                <div className="item">
                  Private expenses<strong>{inr(privateSpend)}</strong>
                </div>
                <div className="item">
                  Personal budget · {month}
                  <strong>
                    {budget
                      ? Math.round((100 * spent) / budget.amount) + "%"
                      : "No budget"}
                  </strong>
                </div>
              </>
            )}
            <div className="item">
              Daily group average<strong>{money(metrics.daily)}</strong>
            </div>
            <div className="item">
              Top category<strong>{metrics.top}</strong>
            </div>
            <p>
              Confirmed transfers follow the date filter only. Balances include
              all dates.
            </p>
            <div
              className="scroll"
              tabIndex={0}
              role="region"
              aria-label="Monthly expenses"
            >
              <table>
                <thead>
                  <tr>
                    <th>Month</th>
                    <th>Expenses</th>
                    <th>Change</th>
                    <th>Confirmed</th>
                  </tr>
                </thead>
                <tbody>
                  {periodsShown.map((m) => (
                    <tr key={m}>
                      <td>{m}</td>
                      <td>{money(monthly.get(m) || 0)}</td>
                      <td>{comparison(m)}</td>
                      <td>{money(confirmed.get(m) || 0)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="row">
              <button
                onClick={() =>
                  download("monthly", [
                    [
                      "Month",
                      "Currency",
                      "Expense minor units",
                      "Confirmed minor units",
                    ],
                    ...periodsShown.map((m) => [
                      m,
                      currency,
                      monthly.get(m) || 0,
                      confirmed.get(m) || 0,
                    ]),
                  ])
                }
              >
                Monthly CSV
              </button>
              <button
                onClick={() =>
                  download("settlements", [
                    [
                      "Date",
                      "Payer",
                      "Receiver",
                      "Status",
                      "Currency",
                      "Minor units",
                    ],
                    ...history.map(({ date, e, status }) => [
                      date,
                      name(e.actor),
                      name(e.body.receiver),
                      status,
                      currency,
                      e.body.amount,
                    ]),
                  ])
                }
              >
                Settlements CSV
              </button>
              <button
                onClick={() =>
                  download("balances", [
                    ["Member", "Currency", "Minor units"],
                    ...members.map((m) => [
                      m.name,
                      currency,
                      data.balances[m.id] || 0,
                    ]),
                  ])
                }
              >
                Balances CSV
              </button>
            </div>
          </section>
        )}
        {data && ["Expenses", "Dashboard"].includes(page) && (
          <section className="panel">
            <div className="row">
              <h2>Expenses</h2>
              <select
                aria-label="Sort expenses"
                value={sort}
                onChange={(e) => order(e.target.value)}
              >
                <option>Newest</option>
                <option>Oldest</option>
                <option>Largest</option>
              </select>
              <button
                onClick={() => {
                  download("expenses", [
                    ["Date", "Title", "Category", "Currency", "Minor units"],
                    ...visible.map(({ body: { entry: e } }) => [
                      e.date,
                      e.title,
                      e.category,
                      currency,
                      e.amount,
                    ]),
                  ]);
                }}
              >
                Export CSV
              </button>
            </div>
            {!visible.length && <p>No expenses in this view.</p>}
            {pager}
            {pageRows.map(
              ({ id, actor, receipt, body: { entry: e, shares } }) => (
                <details key={id}>
                  <summary>
                    {e.title} · {e.date} · {money(e.amount)}
                  </summary>
                  <p>
                    {name(e.payer)} paid · {e.category} · {e.notes}
                  </p>
                  {receipt ? (
                    <button
                      onClick={() =>
                        run(async () => {
                          const response = await fetch(
                            "/api" + base + "/receipts/" + id,
                            {
                              headers: {
                                Authorization: "Bearer " + session?.token,
                              },
                            },
                          );
                          if (!response.ok)
                            throw Error("Refresh to view this receipt.");
                          const url = URL.createObjectURL(
                            await response.blob(),
                          );
                          const link = document.createElement("a");
                          link.href = url;
                          link.target = "_blank";
                          link.rel = "noopener";
                          link.click();
                          setTimeout(() => URL.revokeObjectURL(url), 60000);
                        })
                      }
                    >
                      View receipt
                    </button>
                  ) : (
                    actor === me &&
                    !team.archived && (
                      <label>
                        Attach JPEG receipt · 1 MB max
                        <input
                          type="file"
                          accept="image/jpeg"
                          onChange={(e) => {
                            const file = e.target.files?.[0];
                            if (!file) return;
                            run(async () => {
                              const form = new FormData();
                              form.set("file", file);
                              const r = await fetch(
                                "/api" + base + "/receipts/" + id,
                                {
                                  method: "POST",
                                  headers: {
                                    Authorization: "Bearer " + session?.token,
                                  },
                                  body: form,
                                },
                              );
                              if (!r.ok)
                                throw Error(
                                  "Unable to attach. Check JPEG size, dimensions and session.",
                                );
                            });
                          }}
                        />
                      </label>
                    )
                  )}
                  {!team.archived &&
                    (actor === me || team.role !== "MEMBER") && (
                      <button
                        onClick={() => {
                          edit({ id, entry: e });
                          split(e.mode);
                          open("Add expense");
                        }}
                      >
                        Edit expense
                      </button>
                    )}
                  {Object.entries(shares).map(([id, value]) => (
                    <div key={id}>
                      {name(id)} · {money(value)}
                    </div>
                  ))}
                  {!team.archived &&
                    (actor === me || team.role !== "MEMBER") && (
                      <button
                        onClick={() =>
                          confirm("Reverse this expense?") &&
                          run(() => post({ kind: "VOID", source: id }))
                        }
                      >
                        Reverse expense
                      </button>
                    )}
                </details>
              ),
            )}
          </section>
        )}
        {page === "Groups" && data && (
          <section className="panel">
            <h2>{team.name}</h2>
            <p>
              {team.icon} · {currency} · {team.description}
            </p>
            {team.role === "OWNER" && !team.archived && (
              <button onClick={() => open("Rename group")}>Rename group</button>
            )}
            {team.role !== "MEMBER" && !team.archived && (
              <button onClick={() => open("Invite member")}>
                Invite member
              </button>
            )}
            {members.map((m) => (
              <div className="item" key={m.id}>
                {m.name} · {m.role}
                <strong>{money(data.balances[m.id] || 0)}</strong>
                {!team.archived &&
                  team.role === "OWNER" &&
                  m.role === "MEMBER" &&
                  ["promote", "remove"].map((a) => (
                    <button
                      key={a}
                      onClick={() =>
                        confirm(a + " " + m.name + "?") &&
                        run(() => call(base + "/" + a + "?value=" + m.id, {}))
                      }
                    >
                      {a}
                    </button>
                  ))}
              </div>
            ))}
            {!team.archived && (
              <button
                onClick={() =>
                  confirm("Proceed? All balances must be settled.") &&
                  run(() =>
                    call(
                      base + (team.role === "OWNER" ? "/archive" : "/leave"),
                      {},
                    ),
                  )
                }
              >
                {team.role === "OWNER" ? "Archive" : "Leave"}
              </button>
            )}
            <h2>Activity</h2>
            {pager}
            {pageRows.map((e) => (
              <div className="item" key={e.id}>
                {name(e.actor)} · {e.title}{" "}
                {e.body.entry && (
                  <span>
                    {e.body.entry.title} · {money(e.body.entry.amount)}{" "}
                    {e.outcome ? "(superseded)" : ""}
                  </span>
                )}{" "}
                · {new Date(e.created).toLocaleString()}
              </div>
            ))}
          </section>
        )}
        {page === "Settings" && (
          <section className="panel">
            <h2>{home.data.profile.email}</h2>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const f = new FormData(e.currentTarget);
                run(() =>
                  call("/profile", {
                    name: f.get("name"),
                    notifications: f.has("notify"),
                  }),
                );
              }}
            >
              <label>
                Display name
                <input
                  required
                  name="name"
                  defaultValue={home.data.profile.name}
                />
              </label>
              <label>
                <input
                  type="checkbox"
                  name="notify"
                  defaultChecked={home.data.profile.notifications}
                />
                Group notifications
              </label>
              <button>Update profile</button>
            </form>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const f = new FormData(e.currentTarget);
                run(async () => {
                  await call("/password", {
                    current: f.get("current"),
                    password: f.get("password"),
                  });
                  location.reload();
                });
              }}
            >
              <label>
                Current password
                <input type="password" required name="current" />
              </label>
              <label>
                New password · 10–72 characters including uppercase, lowercase
                and digit
                <input
                  type="password"
                  required
                  minLength={10}
                  name="password"
                />
              </label>
              <button>Change password and sign out</button>
            </form>
            <button
              onClick={() =>
                run(async () => {
                  await call("/revoke", {});
                  location.reload();
                })
              }
            >
              Sign out everywhere
            </button>
          </section>
        )}
        {["Analytics", "Dashboard"].includes(page) && !!report.data?.length && (
          <section className="panel">
            <h2>Group spending · all dates · {currency}</h2>
            <ResponsiveContainer width="100%" height={160}>
              <BarChart
                data={report.data
                  .filter((r) => r.currency === currency)
                  .map((r) => ({ ...r, value: r.total / 100 }))}
              >
                <XAxis dataKey="name" />
                <Tooltip />
                <Bar
                  isAnimationActive={false}
                  dataKey="value"
                  fill="#5954da"
                  maxBarSize={64}
                />
              </BarChart>
            </ResponsiveContainer>
          </section>
        )}
        {page === "Notifications" && (
          <section className="panel">
            <button onClick={() => run(() => call("/alerts/read", {}))}>
              Mark all read
            </button>
            {paged.data?.total === 0 && <p>Your inbox is empty.</p>}
            {pager}
            {pageRows.map((a) => (
              <div className="item" key={a.id}>
                {a.seen ? "" : "● "}
                {a.title}{" "}
                {!a.seen && (
                  <button
                    onClick={() =>
                      run(() => call("/alerts/" + a.id + "/read", {}))
                    }
                  >
                    Mark read
                  </button>
                )}
              </div>
            ))}
          </section>
        )}
        {page === "Personal" && (
          <section className="panel">
            <h2>Private spending · {month}</h2>
            <label>
              Month
              <input
                type="month"
                value={month}
                onChange={(e) =>
                  pickMonth(e.target.value || today().slice(0, 7))
                }
              />
            </label>
            <h3>{inr(spent)}</h3>
            <label>
              Search private records
              <input
                type="search"
                value={privateTerm}
                onChange={(e) => findPrivate(e.target.value)}
              />
            </label>
            <label>
              Filter private category
              <select
                value={privateFilter}
                onChange={(e) => filterPrivate(e.target.value)}
              >
                <option value="">All categories</option>
                {[
                  ...new Set([
                    ...personalOptions,
                    ...personalRows.map((r) => r.category),
                  ]),
                ].map((c) => (
                  <option key={c}>{c}</option>
                ))}
              </select>
            </label>
            <details>
              <summary>Manage private categories</summary>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  const form = e.currentTarget;
                  const name = String(new FormData(form).get("label")).trim();
                  run(async () => {
                    await call("/categories", { name, archived: false });
                    form.reset();
                  });
                }}
              >
                <label>
                  New category
                  <input required name="label" maxLength={50} />
                </label>
                <button disabled={busy}>Add category</button>
              </form>
              {custom.isError && (
                <button onClick={() => custom.refetch()}>
                  Retry categories
                </button>
              )}
              {custom.data?.map((c) => (
                <form
                  key={c.id + c.name}
                  className="item"
                  onSubmit={(e) => {
                    e.preventDefault();
                    const name = String(
                      new FormData(e.currentTarget).get("label"),
                    ).trim();
                    run(() =>
                      call("/categories/" + c.id, {
                        name,
                        archived: c.archived,
                      }),
                    );
                  }}
                >
                  <label>
                    Category name
                    <input
                      required
                      name="label"
                      defaultValue={c.name}
                      maxLength={50}
                    />
                  </label>
                  <button>Rename</button>
                  <button
                    type="button"
                    onClick={() =>
                      run(() =>
                        call("/categories/" + c.id, {
                          name: c.name,
                          archived: !c.archived,
                        }),
                      )
                    }
                  >
                    {c.archived ? "Restore" : "Archive"}
                  </button>
                </form>
              ))}
            </details>
            {[
              ...new Set([
                ...personalOptions,
                ...personalRows.map((r) => r.category),
              ]),
            ].map((c) => {
              const sum = personalRows
                .filter(
                  (r) =>
                    r.kind === "SPEND" &&
                    r.day.startsWith(month) &&
                    r.category === c,
                )
                .reduce((s, r) => s + r.amount, 0);
              return (
                sum > 0 && (
                  <p key={c}>
                    {c} · {inr(sum)}
                  </p>
                )
              );
            })}
            {budget && (
              <>
                <progress
                  aria-label="Monthly budget used"
                  max={budget.amount}
                  value={spent}
                />
                <p>
                  {Math.round((spent * 100) / budget.amount)}% used{" "}
                  {spent >= budget.amount
                    ? "· Budget reached"
                    : spent >= budget.amount * 0.8
                      ? "· Near budget limit"
                      : ""}
                </p>
              </>
            )}
            <p>
              {budget
                ? inr(budget.amount - spent) + " remaining"
                : "No budget for this month"}
            </p>
            {["Personal expense", "Set budget"].map((t) => (
              <button key={t} onClick={() => open(t)}>
                {t}
              </button>
            ))}
            {personal.isError && (
              <button onClick={() => personal.refetch()}>Retry spending</button>
            )}
            {pager}
            {pageRows.map((r) => (
              <div className="item" key={r.id}>
                {String(r.day).slice(0, 10)} · {r.kind} · {r.title}{" "}
                <strong>{inr(r.amount)}</strong>
              </div>
            ))}
          </section>
        )}
      </main>
      <dialog
        aria-labelledby="editor-heading"
        ref={dialog}
        onClose={() => {
          show("");
          edit(undefined);
        }}
      >
        <form key={modal} onSubmit={submit} onChange={() => setPreview({})}>
          <h2 id="editor-heading">{revision ? "Edit expense" : modal}</h2>
          {["Create group", "Rename group"].includes(modal) ? (
            <>
              <label>
                Group name
                <input required name="name" maxLength={80} />
              </label>
              {modal === "Create group" && (
                <>
                  <label>
                    Currency
                    <select name="currency">
                      <option>INR</option>
                      <option>USD</option>
                      <option>EUR</option>
                    </select>
                  </label>
                  <label>
                    Group type
                    <select name="icon">
                      <option>Users</option>
                      <option>Trip</option>
                      <option>Home</option>
                      <option>Work</option>
                    </select>
                  </label>
                  <label>
                    Description
                    <input name="description" maxLength={300} />
                  </label>
                </>
              )}
            </>
          ) : modal === "Invite member" ? (
            <label>
              Registered email
              <input required type="email" name="email" />
            </label>
          ) : (
            <>
              {modal === "Record payment" ? (
                <>
                  <p>
                    Only record money already sent to {name(target)} outside
                    SplitSmart.
                  </p>
                  <label>
                    Method
                    <select name="method">
                      {["Cash", "UPI", "Bank transfer", "Other"].map((c) => (
                        <option key={c}>{c}</option>
                      ))}
                    </select>
                  </label>
                </>
              ) : (
                <>
                  <label>
                    Title
                    <input
                      name="title"
                      defaultValue={old?.title}
                      required
                      maxLength={100}
                    />
                  </label>
                  <label>
                    Date
                    <input
                      type="date"
                      name="date"
                      defaultValue={old?.date || today()}
                      required
                    />
                  </label>
                  <label>
                    Category
                    <select name="category" defaultValue={old?.category}>
                      {(modal === "Add expense"
                        ? categories
                        : personalOptions
                      ).map((c) => (
                        <option key={c}>{c}</option>
                      ))}
                    </select>
                  </label>
                </>
              )}
              <label>
                Amount (
                {["Personal expense", "Set budget"].includes(modal) ||
                currency === "INR"
                  ? "₹"
                  : currency}
                )
                <input
                  name="amount"
                  required
                  type="number"
                  min=".01"
                  step=".01"
                  defaultValue={
                    old
                      ? old.amount / 100
                      : modal === "Record payment"
                        ? amount
                        : ""
                  }
                />
              </label>
              {modal === "Add expense" && (
                <>
                  <label>
                    Paid by
                    <select name="payer" defaultValue={old?.payer || me}>
                      {members
                        .filter((m) => m.role !== "LEFT")
                        .map((m) => (
                          <option key={m.id} value={m.id}>
                            {m.name}
                          </option>
                        ))}
                    </select>
                  </label>
                  <label>
                    Split method
                    <select
                      value={mode}
                      onChange={(e) => split(e.target.value)}
                    >
                      {["EQUAL", "EXACT", "PERCENT", "SHARES"].map((s) => (
                        <option key={s}>{s}</option>
                      ))}
                    </select>
                  </label>
                  {members
                    .filter((m) => m.role !== "LEFT")
                    .map((m) => (
                      <div className="row" key={m.id}>
                        <label>
                          <input
                            type="checkbox"
                            name="member"
                            value={m.id}
                            defaultChecked={old ? m.id in old.weights : true}
                          />
                          {m.name}
                        </label>
                        {mode !== "EQUAL" && (
                          <input
                            aria-label={m.name + " portion"}
                            name={m.id}
                            key={mode}
                            defaultValue={
                              old && old.mode === mode && m.id in old.weights
                                ? old.weights[m.id] /
                                  (mode === "SHARES" ? 1 : 100)
                                : ""
                            }
                            type="number"
                            min="0"
                            step={mode === "SHARES" ? 1 : ".01"}
                          />
                        )}
                      </div>
                    ))}
                </>
              )}
              {["Add expense", "Record payment"].includes(modal) && (
                <label>
                  Notes or reference
                  <input
                    name="notes"
                    defaultValue={old?.notes}
                    maxLength={500}
                  />
                </label>
              )}
            </>
          )}
          <p role="alert">{error}</p>
          {modal === "Add expense" && (
            <>
              <button
                type="button"
                onClick={(e) => showSplit(e.currentTarget.form!)}
              >
                Preview split
              </button>
              <div aria-live="polite">
                {Object.entries(preview).map(([id, amount]) => (
                  <div className="item" key={id}>
                    {name(id)}
                    <strong>{money(amount)}</strong>
                  </div>
                ))}
              </div>
            </>
          )}
          <button className="primary" disabled={busy}>
            Save
          </button>
          <button type="button" onClick={() => dialog.current?.close()}>
            Cancel
          </button>
        </form>
      </dialog>
    </div>
  );
}
const root = document.getElementById("root");
if (root)
  createRoot(root).render(
    <QueryClientProvider client={client}>
      <HashRouter>
        <App />
      </HashRouter>
    </QueryClientProvider>,
  );
