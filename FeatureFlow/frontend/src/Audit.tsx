import { useState } from "react";
type Event = {
  id: number;
  actor: string;
  subject: string;
  event: string;
  at_time: string;
};

export function csvField(value: unknown) {
  const text = String(value ?? "").replace(/[\r\n]+/g, " ");
  return (
    '"' +
    (/^[\s\u0000-\u001f]*[=+@-]/.test(text) ? "'" : "") +
    text.replaceAll('"', '""') +
    '"'
  );
}
export function Audit({ events }: { events: Event[] }) {
  const [term, find] = useState("");
  const [date, choose] = useState("");
  const [action, set] = useState("");
  const [page, to] = useState(0);
  const filtered = events.filter(
    (e) =>
      (e.actor + " " + e.subject).toLowerCase().includes(term.toLowerCase()) &&
      (!date || new Date(e.at_time).toISOString().startsWith(date)) &&
      (!action || e.event === action),
  );
  const index = Math.min(
    page,
    Math.max(0, Math.ceil(filtered.length / 10) - 1),
  );
  function download() {
    const csv = [
      ["ID", "UTC", "Actor", "Action", "Resource"],
      ...filtered.map((e) => [
        e.id,
        new Date(e.at_time).toISOString(),
        e.actor,
        e.event,
        e.subject,
      ]),
    ]
      .map((row) => row.map(csvField).join(","))
      .join("\r\n");
    const link = document.createElement("a");
    link.href = URL.createObjectURL(
      new Blob([csv], { type: "text/csv;charset=utf-8" }),
    );
    link.download = "featureflow-activity.csv";
    link.click();
    setTimeout(() => URL.revokeObjectURL(link.href), 500);
  }
  return (
    <article>
      <h2>Audit records</h2>
      <p>
        Filters and CSV cover the latest 100 activity records for this
        environment.
      </p>
      <div className="row">
        <label>
          Actor or resource
          <input
            value={term}
            onChange={(e) => {
              find(e.target.value);
              to(0);
            }}
          />
        </label>
        <label>
          UTC date
          <input
            type="date"
            value={date}
            onChange={(e) => {
              choose(e.target.value);
              to(0);
            }}
          />
        </label>
        <label>
          Action
          <select
            value={action}
            onChange={(e) => {
              set(e.target.value);
              to(0);
            }}
          >
            <option value="">All actions</option>
            {[...new Set(events.map((e) => e.event))].map((a) => (
              <option key={a}>{a}</option>
            ))}
          </select>
        </label>
      </div>
      {filtered.length === 0 && <p>No matching activity.</p>}
      {filtered.slice(index * 10, index * 10 + 10).map((e) => (
        <div className="event" key={e.id}>
          <span>{e.event.replaceAll("_", " ")}</span>
          <strong>{e.subject}</strong>
          <small>{new Date(e.at_time).toLocaleString()}</small>
          <small>Account · {e.actor}</small>
        </div>
      ))}
      <div className="row">
        <button disabled={!index} onClick={() => to(index - 1)}>
          Previous
        </button>
        <span>
          {filtered.length} records · page {index + 1}
        </span>
        <button
          disabled={(index + 1) * 10 >= filtered.length}
          onClick={() => to(index + 1)}
        >
          Next
        </button>
        <button disabled={!filtered.length} onClick={download}>
          Export CSV
        </button>
      </div>
    </article>
  );
}

export function Limits({ plan }: { plan: string }) {
  const g = JSON.parse(plan);
  return (
    <p>
      Every {g.seconds} seconds · at least {g.minimum} requests · error limit{" "}
      {(g.errorLimit * 100).toFixed(1)}% · p95 limit {g.latencyLimit} ms ·{" "}
      {g.action} after {g.consecutive} consecutive breaches
    </p>
  );
}
